package com.example.data.repository

import com.example.data.local.MediaDao
import com.example.data.local.MediaEntity
import com.example.data.local.PlaylistEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.model.FormatOption
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.data.model.Playlist
import com.example.service.LinkExtractor
import com.example.service.YouTubeSearchService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class MediaRepository(private val mediaDao: MediaDao) {

    val downloadedMediaFlow: Flow<List<MediaItem>> = mediaDao.getAllDownloadedMedia().map { entities ->
        entities.map { it.toMediaItem() }
    }

    val downloadedAudioFlow: Flow<List<MediaItem>> = mediaDao.getDownloadedAudio().map { entities ->
        entities.map { it.toMediaItem() }
    }

    val downloadedVideoFlow: Flow<List<MediaItem>> = mediaDao.getDownloadedVideo().map { entities ->
        entities.map { it.toMediaItem() }
    }

    val favoriteMediaFlow: Flow<List<MediaItem>> = mediaDao.getFavoriteMedia().map { entities ->
        entities.map { it.toMediaItem() }
    }

    val searchHistoryFlow: Flow<List<String>> = mediaDao.getSearchHistory().map { list ->
        list.map { it.query }
    }

    val playlistsFlow: Flow<List<Playlist>> = mediaDao.getPlaylists().map { entities ->
        entities.map {
            Playlist(
                id = it.id,
                name = it.name,
                description = it.description,
                coverUrl = it.coverUrl,
                createdAt = it.createdAt
            )
        }
    }

    suspend fun saveDownloadedMedia(item: MediaItem, filePath: String?, format: String?, sizeBytes: Long) {
        withContext(Dispatchers.IO) {
            val entity = MediaEntity.fromMediaItem(item, filePath, format, sizeBytes)
            mediaDao.insertDownloadedMedia(entity)
        }
    }

    suspend fun toggleFavorite(id: String, isFavorite: Boolean) {
        withContext(Dispatchers.IO) {
            mediaDao.setFavorite(id, isFavorite)
        }
    }

    suspend fun deleteDownloaded(id: String) {
        withContext(Dispatchers.IO) {
            mediaDao.deleteMediaById(id)
        }
    }

    suspend fun updateMetadata(id: String, title: String, artist: String, album: String?, genre: String?, year: String?) {
        withContext(Dispatchers.IO) {
            mediaDao.updateMetadata(id, title, artist, album, genre, year)
        }
    }

    suspend fun addSearchQuery(query: String) {
        withContext(Dispatchers.IO) {
            if (query.isNotBlank()) {
                mediaDao.insertSearchQuery(SearchHistoryEntity(query.trim()))
            }
        }
    }

    suspend fun removeSearchQuery(query: String) {
        withContext(Dispatchers.IO) {
            mediaDao.deleteSearchQuery(query)
        }
    }

    suspend fun createPlaylist(name: String, description: String = "") {
        withContext(Dispatchers.IO) {
            val p = PlaylistEntity(
                id = "pl_${System.currentTimeMillis()}",
                name = name,
                description = description,
                coverUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=500&q=80"
            )
            mediaDao.insertPlaylist(p)
        }
    }

    // Curated trending catalog with real YouTube streaming video IDs & HQ thumbnails
    fun getTrendingMedia(): List<MediaItem> = YouTubeSearchService.getComprehensiveYouTubeCatalog("Todos")

    suspend fun getTrendingMediaAsync(category: String = "Tendencias"): List<MediaItem> {
        return YouTubeSearchService.getYouTubeTrending(category)
    }

    suspend fun searchMediaAsync(query: String): List<MediaItem> {
        val q = query.trim()
        if (q.isEmpty()) return getTrendingMedia()
        
        // Online live search across all YouTube
        return YouTubeSearchService.searchYouTube(q)
    }

    fun searchMedia(query: String): List<MediaItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return getTrendingMedia()

        // Check if query is a direct URL (YouTube, TikTok, etc.)
        if (LinkExtractor.isUrl(query)) {
            return listOf(LinkExtractor.resolveFromUrl(query))
        }

        val all = getTrendingMedia()
        val filtered = all.filter {
            it.title.lowercase().contains(q) ||
            it.artist.lowercase().contains(q) ||
            it.category.lowercase().contains(q) ||
            it.description.lowercase().contains(q)
        }

        if (filtered.isNotEmpty()) return filtered
        return YouTubeSearchService.getComprehensiveYouTubeCatalog("Todos").take(6)
    }

    fun getCategories(): List<String> = listOf(
        "Todas",
        "Tendencias",
        "Música",
        "Gaming",
        "Shorts",
        "Rock & Clásicos",
        "Lo-Fi",
        "Podcasts"
    )
}
