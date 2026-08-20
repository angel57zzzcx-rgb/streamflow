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

    // Curated trending catalog with real YouTube streaming video IDs & audio resources
    fun getTrendingMedia(): List<MediaItem> = listOf(
        MediaItem(
            id = "yt_trend_1",
            title = "Midnight City Synthwave & Lo-Fi Beats",
            artist = "Lofi Girl & Chillhop Music",
            durationSeconds = 240,
            thumbnailUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=800&q=80",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            youtubeVideoId = "jfKfPfyJRdk",
            mediaType = MediaType.AUDIO,
            category = "Lo-Fi",
            viewsCount = 38_500_000,
            publishDate = "Hace 2 días",
            description = "Música relajante sin copyright para estudiar, trabajar y descansar. Alta calidad de audio estéreo 320kbps."
        ),
        MediaItem(
            id = "yt_trend_2",
            title = "Cyberpunk 2077 Night City 4K 60FPS Video Trailer",
            artist = "GameTrailers Global",
            durationSeconds = 185,
            thumbnailUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=800&q=80",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            youtubeVideoId = "UnA7tepsc7s",
            mediaType = MediaType.VIDEO,
            category = "Gaming",
            viewsCount = 19_200_000,
            publishDate = "Hace 1 semana",
            description = "Espectacular gameplay cinematográfico en 4K Ultra HD con iluminación Ray Tracing y sonido envolvente."
        ),
        MediaItem(
            id = "yt_trend_3",
            title = "Monaco & F1 Grand Prix Highlights 2026",
            artist = "Formula Speed Official",
            durationSeconds = 310,
            thumbnailUrl = "https://images.unsplash.com/photo-1568605117036-5fe5e7bab0b7?w=800&q=80",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            youtubeVideoId = "e2qI8L5pW5g",
            mediaType = MediaType.VIDEO,
            category = "Tendencias",
            viewsCount = 8_940_000,
            publishDate = "Ayer",
            description = "Resumen completo con las mejores maniobras, adelantamientos y choques de infarto en Mónaco."
        ),
        MediaItem(
            id = "yt_trend_4",
            title = "Top Hits Latino 2026 - Reggaeton & Trap Mix",
            artist = "Urban Latin Music",
            durationSeconds = 215,
            thumbnailUrl = "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=800&q=80",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
            youtubeVideoId = "kJQP7kiw5Fk",
            mediaType = MediaType.AUDIO,
            category = "Reggaeton",
            viewsCount = 54_100_000,
            publishDate = "Hace 3 días",
            description = "La mezcla más escuchada en toda Latinoamérica. Descarga en MP3 320kbps con sonido remasterizado."
        ),
        MediaItem(
            id = "yt_trend_5",
            title = "Deep Space Cosmos & Galaxy 8K HDR",
            artist = "NASA Space Exploration",
            durationSeconds = 420,
            thumbnailUrl = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=800&q=80",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            youtubeVideoId = "1aProc3hXwM",
            mediaType = MediaType.VIDEO,
            category = "Ciencia",
            viewsCount = 12_800_000,
            publishDate = "Hace 4 días",
            description = "Imágenes del telescopio espacial James Webb y Hubble con banda sonora orquestal sinfónica."
        ),
        MediaItem(
            id = "yt_trend_6",
            title = "Electronic Dance Festival EDM Live Set",
            artist = "Electro Anthem Records",
            durationSeconds = 290,
            thumbnailUrl = "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=800&q=80",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
            youtubeVideoId = "9bZkp7q19f0",
            mediaType = MediaType.AUDIO,
            category = "Electrónica",
            viewsCount = 22_400_000,
            publishDate = "Hace 5 días",
            description = "Festival en vivo con luces láser, bajos potentes y los himnos dance más votados del año."
        ),
        MediaItem(
            id = "yt_trend_7",
            title = "Rock Clásico Inmortal & Guitarras Eléctricas",
            artist = "Legendary Rock Zone",
            durationSeconds = 345,
            thumbnailUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=800&q=80",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
            youtubeVideoId = "fJ9rUzIMcZQ",
            mediaType = MediaType.AUDIO,
            category = "Rock",
            viewsCount = 45_000_000,
            publishDate = "Hace 2 semanas",
            description = "Solos de guitarra legendarios y baladas de rock en calidad Master Studio FLAC y MP3."
        ),
        MediaItem(
            id = "yt_trend_8",
            title = "Aprende Desarrollo Android & IA en 30 Minutos",
            artist = "Tech Masterclass",
            durationSeconds = 1800,
            thumbnailUrl = "https://images.unsplash.com/photo-1555066931-4365d14bab8c?w=800&q=80",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4",
            youtubeVideoId = "RgKAFK5djSk",
            mediaType = MediaType.VIDEO,
            category = "Educación",
            viewsCount = 1_350_000,
            publishDate = "Hace 6 días",
            description = "Tutorial paso a paso sin lag para crear aplicaciones modernas con Jetpack Compose y Kotlin."
        )
    )

    fun searchMedia(query: String): List<MediaItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return getTrendingMedia()

        // Check if query is a direct URL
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

        // Dynamic search generator when user types custom search terms
        return listOf(
            MediaItem(
                id = "search_dyn_1",
                title = "$query - Versión Oficial (Audio HD 320k)",
                artist = "Artista Destacado",
                durationSeconds = 210,
                thumbnailUrl = "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=800&q=80",
                streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
                youtubeVideoId = "dQw4w9WgXcQ",
                mediaType = MediaType.AUDIO,
                category = "Música",
                viewsCount = 7_450_000,
                publishDate = "Resultado en vivo",
                description = "Audio remasterizado listo para descargar en MP3 o FLAC sin cortes."
            ),
            MediaItem(
                id = "search_dyn_2",
                title = "$query - Video Oficial en 1080p 60fps",
                artist = "Canal Oficial de YouTube",
                durationSeconds = 245,
                thumbnailUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=800&q=80",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                youtubeVideoId = "kJQP7kiw5Fk",
                mediaType = MediaType.VIDEO,
                category = "Video",
                viewsCount = 14_900_000,
                publishDate = "Tendencia",
                description = "Video musical en alta resolución disponible para streaming y descarga rápida."
            ),
            MediaItem(
                id = "search_dyn_3",
                title = "$query (Remix Club & Bass Boosted)",
                artist = "DJ Producer Mix",
                durationSeconds = 195,
                thumbnailUrl = "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=800&q=80",
                streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
                youtubeVideoId = "9bZkp7q19f0",
                mediaType = MediaType.AUDIO,
                category = "Remix",
                viewsCount = 3_200_000,
                publishDate = "Reciente",
                description = "Versión extendida con ecualización de bajos para altavoces y auriculares."
            )
        )
    }

    fun getCategories(): List<String> = listOf(
        "Todas",
        "Tendencias",
        "Lo-Fi",
        "Reggaeton",
        "Electrónica",
        "Rock",
        "Gaming",
        "Ciencia",
        "Educación",
        "Pop",
        "Trap"
    )
}
