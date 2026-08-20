package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DownloadStatus
import com.example.data.model.MediaType
import com.example.ui.components.AudioCutterDialog
import com.example.ui.components.DownloadOptionsBottomSheet
import com.example.ui.components.FullAudioPlayerDialog
import com.example.ui.components.MiniPlayer
import com.example.ui.components.TagEditorDialog
import com.example.ui.components.VideoPlayerSheet
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.YouTubeBrowserScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CardSurfaceDark
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.DeepDarkBackground
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.TextMutedDark
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.VioletSecondary

data class NavTabItem(
    val title: String,
    val icon: ImageVector,
    val tag: String
)

@Composable
fun MainScreen(viewModel: MainViewModel) {
    var currentTab by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }

    // State bindings
    val trendingList by viewModel.trendingList.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()
    val liveSuggestions by viewModel.liveSuggestions.collectAsStateWithLifecycle()

    val downloadedMedia by viewModel.downloadedMedia.collectAsStateWithLifecycle()
    val downloadedAudio by viewModel.downloadedAudio.collectAsStateWithLifecycle()
    val downloadedVideo by viewModel.downloadedVideo.collectAsStateWithLifecycle()
    val favoriteMedia by viewModel.favoriteMedia.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()

    val activeDownloads by viewModel.activeDownloads.collectAsStateWithLifecycle()
    val turboMode by viewModel.turboMode.collectAsStateWithLifecycle()

    val audioState by viewModel.audioPlayerState.collectAsStateWithLifecycle()
    val selectedForDownload by viewModel.selectedItemForDownload.collectAsStateWithLifecycle()
    val activeVideoPlayer by viewModel.activeVideoPlayerItem.collectAsStateWithLifecycle()
    val showFullAudioPlayer by viewModel.showFullAudioPlayer.collectAsStateWithLifecycle()
    val itemForTagEditing by viewModel.itemForTagEditing.collectAsStateWithLifecycle()
    val itemForAudioCutter by viewModel.itemForAudioCutter.collectAsStateWithLifecycle()
    val notification by viewModel.uiNotification.collectAsStateWithLifecycle()

    // Notification toast snackbar trigger
    LaunchedEffect(notification) {
        notification?.let {
            snackbarHostState.showSnackbar(it.message)
            viewModel.clearNotification()
        }
    }

    val activeDownloadCount = remember(activeDownloads) {
        activeDownloads.count { it.status == DownloadStatus.DOWNLOADING || it.status == DownloadStatus.QUEUED }
    }

    val navItems = listOf(
        NavTabItem("YouTube", Icons.Default.SmartDisplay, "nav_youtube"),
        NavTabItem("Explorar", Icons.Default.Home, "nav_explore"),
        NavTabItem("Buscar", Icons.Default.Search, "nav_search"),
        NavTabItem("Descargas", Icons.Default.Download, "nav_downloads"),
        NavTabItem("Biblioteca", Icons.Default.Folder, "nav_library")
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DeepDarkBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DeepDarkBackground)
            ) {
                // Persistent MiniPlayer (when track is active)
                if (audioState.currentTrack != null) {
                    MiniPlayer(
                        state = audioState,
                        onTogglePlayPause = { viewModel.audioController.togglePlayPause() },
                        onSkipNext = { viewModel.audioController.skipNext() },
                        onClickExpand = { viewModel.toggleFullAudioPlayer(true) }
                    )
                }

                // Bottom Navigation Bar
                NavigationBar(
                    containerColor = CardSurfaceDark,
                    contentColor = TextPrimaryDark,
                    tonalElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GlassBorder)
                ) {
                    navItems.forEachIndexed { index, item ->
                        val isSelected = currentTab == index
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { currentTab = index },
                            icon = {
                                if (index == 3 && activeDownloadCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = CyanPrimary,
                                                contentColor = Color.Black
                                            ) {
                                                Text(activeDownloadCount.toString(), fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.title,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = item.title,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.Black,
                                unselectedIconColor = TextMutedDark,
                                selectedTextColor = CyanPrimary,
                                unselectedTextColor = TextSecondaryDark,
                                indicatorColor = CyanPrimary
                            ),
                            modifier = Modifier.testTag(item.tag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                0 -> YouTubeBrowserScreen(
                    onDownloadItem = { viewModel.openDownloadDialog(it) },
                    onDownloadMp3 = { viewModel.quickDownloadMp3(it) },
                    onDownloadVideo = { viewModel.quickDownloadVideo(it) }
                )

                1 -> HomeScreen(
                    trendingItems = trendingList,
                    categories = viewModel.repository.getCategories(),
                    selectedCategory = selectedCategory,
                    onSelectCategory = { viewModel.selectCategory(it) },
                    onPlayItem = { item ->
                        if (item.mediaType == MediaType.VIDEO) viewModel.openVideoPlayer(item)
                        else viewModel.openAudioPlayer(item, trendingList)
                    },
                    onDownloadItem = { viewModel.openDownloadDialog(it) },
                    onDownloadMp3 = { viewModel.quickDownloadMp3(it) },
                    onDownloadVideo = { viewModel.quickDownloadVideo(it) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onPasteLink = { viewModel.handlePastedLink(it) },
                    onSearchClick = { currentTab = 2 },
                    onOpenYouTubeTab = { currentTab = 0 }
                )

                2 -> SearchScreen(
                    query = searchQuery,
                    onQueryChange = { viewModel.onSearchQueryChanged(it) },
                    onSearch = { viewModel.performSearch(it) },
                    onPasteLink = { viewModel.handlePastedLink(it) },
                    searchResults = searchResults,
                    searchHistory = searchHistory,
                    liveSuggestions = liveSuggestions,
                    isSearching = isSearching,
                    onPlayItem = { item ->
                        if (item.mediaType == MediaType.VIDEO) viewModel.openVideoPlayer(item)
                        else viewModel.openAudioPlayer(item, searchResults.ifEmpty { trendingList })
                    },
                    onDownloadItem = { viewModel.openDownloadDialog(it) },
                    onDownloadMp3 = { viewModel.quickDownloadMp3(it) },
                    onDownloadVideo = { viewModel.quickDownloadVideo(it) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) }
                )

                3 -> DownloadsScreen(
                    downloadTasks = activeDownloads,
                    turboMode = turboMode,
                    onToggleTurboMode = { viewModel.downloadManager.setTurboMode(it) },
                    onPauseTask = { viewModel.downloadManager.pauseDownload(it) },
                    onResumeTask = { viewModel.downloadManager.resumeDownload(it) },
                    onCancelTask = { viewModel.downloadManager.cancelDownload(it) },
                    onClearCompleted = { viewModel.downloadManager.clearCompleted() },
                    onOpenMedia = { item ->
                        if (item.mediaType == MediaType.VIDEO) viewModel.openVideoPlayer(item)
                        else viewModel.openAudioPlayer(item)
                    }
                )

                4 -> LibraryScreen(
                    downloadedMedia = downloadedMedia,
                    downloadedAudio = downloadedAudio,
                    downloadedVideo = downloadedVideo,
                    favoriteMedia = favoriteMedia,
                    playlists = playlists,
                    onPlayItem = { item ->
                        if (item.mediaType == MediaType.VIDEO) viewModel.openVideoPlayer(item)
                        else viewModel.openAudioPlayer(item, downloadedMedia)
                    },
                    onDownloadItem = { viewModel.openDownloadDialog(it) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onEditMetadata = { viewModel.openTagEditor(it) },
                    onTrimAudio = { viewModel.openAudioCutter(it) },
                    onConvertToAudio = { viewModel.convertVideoToAudio(it) },
                    onDeleteDownloaded = { viewModel.deleteDownloadedItem(it) },
                    onCreatePlaylist = { viewModel.createPlaylist(it) },
                    onGoToExplore = { currentTab = 0 }
                )
            }
        }
    }

    // Modal Bottom Sheet for Download Quality/Format selection
    selectedForDownload?.let { item ->
        DownloadOptionsBottomSheet(
            item = item,
            onDismiss = { viewModel.closeDownloadDialog() },
            onConfirmDownload = { format ->
                viewModel.startDownload(item, format)
            }
        )
    }

    // Video Player Sheet
    activeVideoPlayer?.let { item ->
        VideoPlayerSheet(
            item = item,
            onDismiss = { viewModel.closeVideoPlayer() },
            onDownloadClick = {
                viewModel.closeVideoPlayer()
                viewModel.openDownloadDialog(item)
            },
            onToggleFavorite = { viewModel.toggleFavorite(item) },
            onExtractAudio = {
                viewModel.convertVideoToAudio(item)
            }
        )
    }

    // Full Screen Audio Player Dialog
    if (showFullAudioPlayer && audioState.currentTrack != null) {
        FullAudioPlayerDialog(
            state = audioState,
            controller = viewModel.audioController,
            onDismiss = { viewModel.toggleFullAudioPlayer(false) }
        )
    }

    // Tag Editor Dialog
    itemForTagEditing?.let { item ->
        TagEditorDialog(
            item = item,
            onDismiss = { viewModel.closeTagEditor() },
            onSave = { title, artist, album, genre, year ->
                viewModel.saveEditedTags(item.id, title, artist, album, genre, year)
            }
        )
    }

    // Audio Cutter / Ringtone Maker Dialog
    itemForAudioCutter?.let { item ->
        AudioCutterDialog(
            item = item,
            onDismiss = { viewModel.closeAudioCutter() },
            onSaveCut = { startSec, endSec, ringtoneName ->
                viewModel.saveAudioCut(item, startSec, endSec, ringtoneName)
            }
        )
    }
}
