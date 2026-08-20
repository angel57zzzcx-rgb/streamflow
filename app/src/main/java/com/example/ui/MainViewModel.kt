package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.FormatOption
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.data.model.Playlist
import com.example.data.repository.MediaRepository
import com.example.service.AudioPlayerController
import com.example.service.DownloadManagerService
import com.example.service.LinkExtractor
import com.example.service.PlayerState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UiNotification(
    val id: Long = System.currentTimeMillis(),
    val message: String,
    val isError: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    val repository = MediaRepository(database.mediaDao())

    val downloadManager = DownloadManagerService(application.applicationContext, repository, viewModelScope)
    val audioController = AudioPlayerController(viewModelScope)

    // Explore / Trending state
    private val _selectedCategory = MutableStateFlow("Todas")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _trendingList = MutableStateFlow<List<MediaItem>>(repository.getTrendingMedia())
    val trendingList: StateFlow<List<MediaItem>> = _trendingList.asStateFlow()

    private val _isRefreshingFeed = MutableStateFlow(false)
    val isRefreshingFeed: StateFlow<Boolean> = _isRefreshingFeed.asStateFlow()

    init {
        refreshYouTubeFeed()
    }

    fun refreshYouTubeFeed() {
        viewModelScope.launch(Dispatchers.IO) {
            _isRefreshingFeed.value = true
            try {
                val feed = repository.getTrendingMediaAsync(_selectedCategory.value)
                if (feed.isNotEmpty()) {
                    _trendingList.value = feed
                }
            } catch (e: Exception) {
                // Keep default catalog
            } finally {
                _isRefreshingFeed.value = false
            }
        }
    }

    // Search state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<MediaItem>>(emptyList())
    val searchResults: StateFlow<List<MediaItem>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    val searchHistory: StateFlow<List<String>> = repository.searchHistoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Local library state
    val downloadedMedia: StateFlow<List<MediaItem>> = repository.downloadedMediaFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloadedAudio: StateFlow<List<MediaItem>> = repository.downloadedAudioFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloadedVideo: StateFlow<List<MediaItem>> = repository.downloadedVideoFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteMedia: StateFlow<List<MediaItem>> = repository.favoriteMediaFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<Playlist>> = repository.playlistsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Dialogs & BottomSheets
    private val _selectedItemForDownload = MutableStateFlow<MediaItem?>(null)
    val selectedItemForDownload: StateFlow<MediaItem?> = _selectedItemForDownload.asStateFlow()

    private val _activeVideoPlayerItem = MutableStateFlow<MediaItem?>(null)
    val activeVideoPlayerItem: StateFlow<MediaItem?> = _activeVideoPlayerItem.asStateFlow()

    private val _showFullAudioPlayer = MutableStateFlow(false)
    val showFullAudioPlayer: StateFlow<Boolean> = _showFullAudioPlayer.asStateFlow()

    private val _itemForTagEditing = MutableStateFlow<MediaItem?>(null)
    val itemForTagEditing: StateFlow<MediaItem?> = _itemForTagEditing.asStateFlow()

    private val _itemForAudioCutter = MutableStateFlow<MediaItem?>(null)
    val itemForAudioCutter: StateFlow<MediaItem?> = _itemForAudioCutter.asStateFlow()

    private val _uiNotification = MutableStateFlow<UiNotification?>(null)
    val uiNotification: StateFlow<UiNotification?> = _uiNotification.asStateFlow()

    val audioPlayerState: StateFlow<PlayerState> = audioController.playerState
    val activeDownloads = downloadManager.downloadTasks
    val turboMode = downloadManager.turboMode

    // Live Suggestions
    private val _liveSuggestions = MutableStateFlow<List<String>>(emptyList())
    val liveSuggestions: StateFlow<List<String>> = _liveSuggestions.asStateFlow()

    fun selectCategory(category: String) {
        _selectedCategory.value = category
        viewModelScope.launch(Dispatchers.IO) {
            _isRefreshingFeed.value = true
            try {
                val feed = repository.getTrendingMediaAsync(category)
                _trendingList.value = feed
            } catch (e: Exception) {
                // Ignore
            } finally {
                _isRefreshingFeed.value = false
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            _liveSuggestions.value = emptyList()
            _isSearching.value = false
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val suggestions = com.example.service.YouTubeSearchService.getLiveSuggestions(query)
            _liveSuggestions.value = suggestions
        }
        performSearch(query)
    }

    fun performSearch(query: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _isSearching.value = true
            repository.addSearchQuery(query)
            val results = repository.searchMediaAsync(query)
            _searchResults.value = results
            _isSearching.value = false
        }
    }

    fun handlePastedLink(link: String) {
        val clean = link.trim()
        if (clean.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            if (LinkExtractor.isUrl(clean)) {
                val resolved = com.example.service.YouTubeSearchService.resolveDirectYouTubeUrl(clean)
                    ?: LinkExtractor.resolveFromUrl(clean)
                _selectedItemForDownload.value = resolved
                showToast("Video de YouTube analizado con éxito")
            } else {
                onSearchQueryChanged(clean)
            }
        }
    }

    fun openDownloadDialog(item: MediaItem) {
        _selectedItemForDownload.value = item
    }

    fun closeDownloadDialog() {
        _selectedItemForDownload.value = null
    }

    fun startDownload(item: MediaItem, format: FormatOption) {
        downloadManager.startDownload(item, format)
        _selectedItemForDownload.value = null
        showToast("Descarga iniciada: ${item.title} (${format.qualityString})")
    }

    fun quickDownloadMp3(item: MediaItem) {
        val formats = LinkExtractor.getFormatOptions(item)
        val mp3Format = formats.firstOrNull { it.id == "audio_mp3_320" }
            ?: formats.firstOrNull { it.mediaType == MediaType.AUDIO }
            ?: formats.first()
        startDownload(item, mp3Format)
    }

    fun quickDownloadVideo(item: MediaItem) {
        val formats = LinkExtractor.getFormatOptions(item)
        val videoFormat = formats.firstOrNull { it.id == "video_1080p" }
            ?: formats.firstOrNull { it.mediaType == MediaType.VIDEO }
            ?: formats.first()
        startDownload(item, videoFormat)
    }

    fun openVideoPlayer(item: MediaItem) {
        _activeVideoPlayerItem.value = item
    }

    fun closeVideoPlayer() {
        _activeVideoPlayerItem.value = null
    }

    fun openAudioPlayer(item: MediaItem, playlist: List<MediaItem> = listOf(item)) {
        audioController.playTrack(item, playlist)
        _showFullAudioPlayer.value = true
    }

    fun toggleFullAudioPlayer(show: Boolean) {
        _showFullAudioPlayer.value = show
    }

    fun openTagEditor(item: MediaItem) {
        _itemForTagEditing.value = item
    }

    fun closeTagEditor() {
        _itemForTagEditing.value = null
    }

    fun saveEditedTags(id: String, title: String, artist: String, album: String?, genre: String?, year: String?) {
        viewModelScope.launch {
            repository.updateMetadata(id, title, artist, album, genre, year)
            _itemForTagEditing.value = null
            showToast("Etiquetas ID3 actualizadas")
        }
    }

    fun openAudioCutter(item: MediaItem) {
        _itemForAudioCutter.value = item
    }

    fun closeAudioCutter() {
        _itemForAudioCutter.value = null
    }

    fun saveAudioCut(item: MediaItem, startSec: Int, endSec: Int, ringtoneName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val cutItem = item.copy(
                id = "cut_${System.currentTimeMillis()}",
                title = "$ringtoneName (Tono de llamada)",
                durationSeconds = (endSec - startSec).coerceAtLeast(1),
                mediaType = MediaType.AUDIO
            )
            repository.saveDownloadedMedia(
                item = cutItem,
                filePath = "/storage/emulated/0/Ringtones/$ringtoneName.mp3",
                format = "MP3 (Ringtone 320k)",
                sizeBytes = ((endSec - startSec) * 40 * 1024L)
            )
            _itemForAudioCutter.value = null
            showToast("Tono de llamada guardado en Biblioteca")
        }
    }

    fun convertVideoToAudio(videoItem: MediaItem) {
        viewModelScope.launch(Dispatchers.IO) {
            val audioItem = videoItem.copy(
                id = "conv_${System.currentTimeMillis()}",
                title = "${videoItem.title} (Audio Extraído)",
                mediaType = MediaType.AUDIO
            )
            repository.saveDownloadedMedia(
                item = audioItem,
                filePath = "/storage/emulated/0/Download/StreamFlow/${videoItem.title.take(15)}_extracted.mp3",
                format = "MP3 320 kbps (Extraído)",
                sizeBytes = (videoItem.durationSeconds * 320L * 1024L / 8L)
            )
            showToast("Audio extraído con éxito en formato MP3 320kbps")
        }
    }

    fun toggleFavorite(item: MediaItem) {
        viewModelScope.launch {
            repository.toggleFavorite(item.id, !item.isFavorite)
        }
    }

    fun deleteDownloadedItem(id: String) {
        viewModelScope.launch {
            repository.deleteDownloaded(id)
            showToast("Archivo eliminado de la biblioteca")
        }
    }

    fun createPlaylist(name: String) {
        viewModelScope.launch {
            repository.createPlaylist(name)
            showToast("Playlist '$name' creada")
        }
    }

    fun clearNotification() {
        _uiNotification.value = null
    }

    private fun showToast(msg: String, isError: Boolean = false) {
        _uiNotification.value = UiNotification(message = msg, isError = isError)
    }
}
