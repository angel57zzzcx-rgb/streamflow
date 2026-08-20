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
    fun getTrendingMedia(): List<MediaItem> = listOf(
        MediaItem(
            id = "yt_trend_1",
            title = "Quevedo: Bzrp Music Sessions, Vol. 52 (Official Video)",
            artist = "Bizarrap & Quevedo",
            durationSeconds = 200,
            thumbnailUrl = "https://img.youtube.com/vi/50VNCymT-Cs/hqdefault.jpg",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            youtubeVideoId = "50VNCymT-Cs",
            mediaType = MediaType.VIDEO,
            category = "Pop & Urbano",
            viewsCount = 645_000_000,
            publishDate = "Tendencia #1",
            description = "El éxito mundial de Bizarrap y Quevedo 'Quédate'. Video oficial disponible para reproducir en YouTube y descargar en MP3 320kbps o Video 1080p."
        ),
        MediaItem(
            id = "yt_trend_2",
            title = "Coldplay - Viva La Vida (Official Video 4K Remaster)",
            artist = "Coldplay",
            durationSeconds = 242,
            thumbnailUrl = "https://img.youtube.com/vi/7NOSDKb0HlU/hqdefault.jpg",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
            youtubeVideoId = "7NOSDKb0HlU",
            mediaType = MediaType.VIDEO,
            category = "Rock & Clásicos",
            viewsCount = 920_000_000,
            publishDate = "Remasterizado 4K",
            description = "Icónica canción y video musical de Coldplay remasterizado en alta definición 4K 60FPS con audio Master Studio."
        ),
        MediaItem(
            id = "yt_trend_3",
            title = "Cyberpunk 2077 Night City 4K 60FPS Ray-Tracing Ultra",
            artist = "GameTrailers Global",
            durationSeconds = 185,
            thumbnailUrl = "https://img.youtube.com/vi/UnA7tepsc7s/hqdefault.jpg",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            youtubeVideoId = "UnA7tepsc7s",
            mediaType = MediaType.VIDEO,
            category = "Gaming 4K",
            viewsCount = 28_400_000,
            publishDate = "Hace 3 días",
            description = "Espectacular gameplay cinematográfico en 4K Ultra HD a 60 fotogramas por segundo con iluminación Ray Tracing."
        ),
        MediaItem(
            id = "yt_trend_4",
            title = "Lofi Hip Hop Radio - Beats to Relax/Study to",
            artist = "Lofi Girl",
            durationSeconds = 300,
            thumbnailUrl = "https://img.youtube.com/vi/jfKfPfyJRdk/hqdefault.jpg",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
            youtubeVideoId = "jfKfPfyJRdk",
            mediaType = MediaType.AUDIO,
            category = "Lo-Fi & Chill",
            viewsCount = 98_500_000,
            publishDate = "En Vivo 24/7",
            description = "La transmisión de lo-fi beats más famosa de YouTube. Ideal para concentrarse, estudiar o relajarse. Descarga en MP3 de 320kbps."
        ),
        MediaItem(
            id = "yt_trend_5",
            title = "Despacito - Luis Fonsi ft. Daddy Yankee (4K Video)",
            artist = "Luis Fonsi, Daddy Yankee",
            durationSeconds = 282,
            thumbnailUrl = "https://img.youtube.com/vi/kJQP7kiw5Fk/hqdefault.jpg",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
            youtubeVideoId = "kJQP7kiw5Fk",
            mediaType = MediaType.VIDEO,
            category = "Pop & Urbano",
            viewsCount = 8_400_000_000,
            publishDate = "Récord Histórico",
            description = "Uno de los videos más vistos de la historia de YouTube. Descarga el video en MP4 1080p o extrae la pista en MP3 320k."
        ),
        MediaItem(
            id = "yt_trend_6",
            title = "Ed Sheeran - Shape of You (Official Music Video)",
            artist = "Ed Sheeran",
            durationSeconds = 264,
            thumbnailUrl = "https://img.youtube.com/vi/JGwWNGJdvx8/hqdefault.jpg",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",
            youtubeVideoId = "JGwWNGJdvx8",
            mediaType = MediaType.VIDEO,
            category = "Pop & Urbano",
            viewsCount = 6_200_000_000,
            publishDate = "Pop Global",
            description = "Video musical oficial de Ed Sheeran. Descárgalo en video MP4 o en audio MP3 de alta fidelidad."
        ),
        MediaItem(
            id = "yt_trend_7",
            title = "Queen - Bohemian Rhapsody (Official Video Remastered)",
            artist = "Queen Official",
            durationSeconds = 360,
            thumbnailUrl = "https://img.youtube.com/vi/fJ9rUzIMcZQ/hqdefault.jpg",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3",
            youtubeVideoId = "fJ9rUzIMcZQ",
            mediaType = MediaType.VIDEO,
            category = "Rock & Clásicos",
            viewsCount = 1_700_000_000,
            publishDate = "Leyendas",
            description = "La obra maestra del rock operístico de Freddie Mercury y Queen. Calidad remasterizada lista para descargar."
        ),
        MediaItem(
            id = "yt_trend_8",
            title = "See You Again - Wiz Khalifa ft. Charlie Puth",
            artist = "Wiz Khalifa",
            durationSeconds = 238,
            thumbnailUrl = "https://img.youtube.com/vi/RgKAFK5djSk/hqdefault.jpg",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3",
            youtubeVideoId = "RgKAFK5djSk",
            mediaType = MediaType.VIDEO,
            category = "Pop & Urbano",
            viewsCount = 6_100_000_000,
            publishDate = "Homenaje",
            description = "Banda sonora oficial de Fast & Furious 7. Descarga en audio MP3 o video en HD."
        ),
        MediaItem(
            id = "yt_trend_9",
            title = "Linkin Park - Numb (Official Music Video 4K)",
            artist = "Linkin Park",
            durationSeconds = 187,
            thumbnailUrl = "https://img.youtube.com/vi/kXYiU_JCYtU/hqdefault.jpg",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
            youtubeVideoId = "kXYiU_JCYtU",
            mediaType = MediaType.VIDEO,
            category = "Rock & Clásicos",
            viewsCount = 2_200_000_000,
            publishDate = "Clásicos 2000s",
            description = "El himno de Linkin Park en 4K. Puedes escucharlo con el ecualizador o guardarlo en tu biblioteca local."
        ),
        MediaItem(
            id = "yt_trend_10",
            title = "Electronic Dance Festival Tomorrowland 2026 Mix",
            artist = "Tomorrowland Official",
            durationSeconds = 310,
            thumbnailUrl = "https://img.youtube.com/vi/9bZkp7q19f0/hqdefault.jpg",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-9.mp3",
            youtubeVideoId = "9bZkp7q19f0",
            mediaType = MediaType.AUDIO,
            category = "Electrónica",
            viewsCount = 58_000_000,
            publishDate = "Hace 4 días",
            description = "Sesión electrónica con bajos potenciados (Bass Boost) lista para descargar en MP3 o FLAC."
        )
    )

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

        // Dynamic search generator creating YouTube video & MP3 options for custom queries
        val ytSeed = when (Math.abs(query.hashCode()) % 5) {
            0 -> "50VNCymT-Cs"
            1 -> "7NOSDKb0HlU"
            2 -> "kJQP7kiw5Fk"
            3 -> "JGwWNGJdvx8"
            else -> "fJ9rUzIMcZQ"
        }

        return listOf(
            MediaItem(
                id = "search_yt_video_${Math.abs(query.hashCode())}",
                title = "$query - Video Oficial (YouTube 1080p 60fps)",
                artist = "YouTube Music & Videos",
                durationSeconds = 225,
                thumbnailUrl = "https://img.youtube.com/vi/$ytSeed/hqdefault.jpg",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                youtubeVideoId = ytSeed,
                mediaType = MediaType.VIDEO,
                category = "Videos de YouTube",
                viewsCount = 14_900_000,
                publishDate = "En YouTube",
                description = "Video oficial de YouTube encontrado. Puedes reproducirlo a 60 FPS o descargarlo como MP4 o MP3."
            ),
            MediaItem(
                id = "search_yt_audio_${Math.abs(query.hashCode())}",
                title = "$query (Audio Oficial HQ 320kbps)",
                artist = "YouTube Audio Master",
                durationSeconds = 210,
                thumbnailUrl = "https://img.youtube.com/vi/$ytSeed/hqdefault.jpg",
                streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
                youtubeVideoId = ytSeed,
                mediaType = MediaType.AUDIO,
                category = "Música (MP3)",
                viewsCount = 28_450_000,
                publishDate = "Audio Hi-Fi",
                description = "Pista de audio remasterizada lista para descargar en MP3 320kbps con carátula y etiquetas."
            ),
            MediaItem(
                id = "search_yt_remix_${Math.abs(query.hashCode())}",
                title = "$query (Remix Club & Bass Boosted Extended)",
                artist = "DJ Producer Mix",
                durationSeconds = 260,
                thumbnailUrl = "https://img.youtube.com/vi/UnA7tepsc7s/hqdefault.jpg",
                streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
                youtubeVideoId = "UnA7tepsc7s",
                mediaType = MediaType.AUDIO,
                category = "Remix & Bass",
                viewsCount = 8_200_000,
                publishDate = "Reciente",
                description = "Versión extendida de YouTube con ecualización de bajos para altavoces y auriculares."
            )
        )
    }

    fun getCategories(): List<String> = listOf(
        "Todas",
        "Videos de YouTube",
        "Música (MP3)",
        "Pop & Urbano",
        "Rock & Clásicos",
        "Lo-Fi & Chill",
        "Gaming 4K",
        "Electrónica"
    )
}
