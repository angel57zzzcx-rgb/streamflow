package com.example.service

import com.example.data.model.FormatOption
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import java.util.regex.Pattern

object LinkExtractor {

    private val YOUTUBE_REGEX = Pattern.compile(
        "^.*(youtu.be\\/|v\\/|u\\/\\w\\/|embed\\/|shorts\\/|watch\\?v=|\\&v=)([^#\\&\\?]*).*"
    )

    fun isUrl(input: String): Boolean {
        val trimmed = input.trim()
        return trimmed.startsWith("http://") || trimmed.startsWith("https://") || trimmed.startsWith("www.")
    }

    fun extractYoutubeId(url: String): String? {
        val matcher = YOUTUBE_REGEX.matcher(url.trim())
        return if (matcher.matches()) {
            val id = matcher.group(2)
            if (!id.isNullOrEmpty() && id.length in 10..12) id else null
        } else null
    }

    fun resolveFromUrl(url: String): MediaItem {
        val cleanUrl = url.trim()
        val ytId = extractYoutubeId(cleanUrl)

        val id = ytId ?: "media_${System.currentTimeMillis() % 100000}"
        val title = if (ytId != null) {
            when (ytId) {
                "dQw4w9WgXcQ" -> "Never Gonna Give You Up"
                "kJQP7kiw5Fk" -> "Despacito - Luis Fonsi ft. Daddy Yankee"
                "fJ9rUzIMcZQ" -> "Bohemian Rhapsody - Queen"
                "9bZkp7q19f0" -> "PSY - GANGNAM STYLE"
                "RgKAFK5djSk" -> "See You Again - Wiz Khalifa ft. Charlie Puth"
                "JGwWNGJdvx8" -> "Shape of You - Ed Sheeran"
                else -> "Video de YouTube (${ytId.take(8)})"
            }
        } else if (cleanUrl.contains("tiktok", ignoreCase = true)) {
            "TikTok Viral Sound & Clip"
        } else if (cleanUrl.contains("instagram", ignoreCase = true)) {
            "Instagram Reel Video & Audio"
        } else {
            val filename = cleanUrl.substringAfterLast("/").substringBefore("?").ifEmpty { "Contenido Multimedia" }
            filename
        }

        val artist = if (ytId != null) "YouTube Creator" else "Artista Web"
        val duration = if (cleanUrl.contains("short", ignoreCase = true) || cleanUrl.contains("tiktok", ignoreCase = true)) 45 else 225

        val thumb = if (ytId != null) {
            "https://img.youtube.com/vi/$ytId/hqdefault.jpg"
        } else {
            "https://picsum.photos/seed/${id.hashCode()}/640/360"
        }

        return MediaItem(
            id = id,
            title = title,
            artist = artist,
            durationSeconds = duration,
            thumbnailUrl = thumb,
            streamUrl = cleanUrl,
            youtubeVideoId = ytId ?: "",
            mediaType = MediaType.VIDEO,
            category = "Descargas Directas",
            viewsCount = 1_450_000,
            publishDate = "Analizado hoy",
            description = "Enlace extraído con éxito. Selecciona el formato de audio o video para descargar o reproducir directamente."
        )
    }

    fun getFormatOptions(item: MediaItem): List<FormatOption> {
        val dur = if (item.durationSeconds > 0) item.durationSeconds else 210
        // Calculate realistic sizes
        val mp3_320Size = (dur * 320L * 1024L) / 8L // ~8MB for 3.5min
        val mp3_256Size = (dur * 256L * 1024L) / 8L
        val mp3_128Size = (dur * 128L * 1024L) / 8L
        val flacSize = (dur * 900L * 1024L) / 8L
        val m4aSize = (dur * 256L * 1024L) / 8L

        val v4kSize = (dur * 18_000L * 1024L) / 8L // ~470MB for 3.5min
        val v1080Size = (dur * 6_000L * 1024L) / 8L // ~150MB
        val v720Size = (dur * 3_000L * 1024L) / 8L // ~78MB
        val v480Size = (dur * 1_200L * 1024L) / 8L // ~31MB
        val v360Size = (dur * 600L * 1024L) / 8L // ~15MB

        return listOf(
            // Audio formats
            FormatOption(
                id = "audio_mp3_320",
                mediaType = MediaType.AUDIO,
                label = "MP3 (320 kbps) - Máxima Fidelidad",
                qualityString = "320 kbps",
                extension = "mp3",
                approximateSizeBytes = mp3_320Size,
                isRecommended = true
            ),
            FormatOption(
                id = "audio_flac",
                mediaType = MediaType.AUDIO,
                label = "FLAC (Hi-Res Lossless Audio)",
                qualityString = "Lossless",
                extension = "flac",
                approximateSizeBytes = flacSize,
                isLossless = true
            ),
            FormatOption(
                id = "audio_m4a",
                mediaType = MediaType.AUDIO,
                label = "M4A / AAC (256 kbps)",
                qualityString = "256 kbps",
                extension = "m4a",
                approximateSizeBytes = m4aSize
            ),
            FormatOption(
                id = "audio_mp3_128",
                mediaType = MediaType.AUDIO,
                label = "MP3 (128 kbps) - Ahorro de Espacio",
                qualityString = "128 kbps",
                extension = "mp3",
                approximateSizeBytes = mp3_128Size
            ),

            // Video formats
            FormatOption(
                id = "video_1080p",
                mediaType = MediaType.VIDEO,
                label = "MP4 1080p Full HD (60 fps)",
                qualityString = "1080p",
                extension = "mp4",
                approximateSizeBytes = v1080Size,
                isRecommended = true
            ),
            FormatOption(
                id = "video_4k",
                mediaType = MediaType.VIDEO,
                label = "MP4 4K Ultra HD (2160p)",
                qualityString = "4K 2160p",
                extension = "mp4",
                approximateSizeBytes = v4kSize
            ),
            FormatOption(
                id = "video_720p",
                mediaType = MediaType.VIDEO,
                label = "MP4 720p HD (Rápido)",
                qualityString = "720p",
                extension = "mp4",
                approximateSizeBytes = v720Size
            ),
            FormatOption(
                id = "video_480p",
                mediaType = MediaType.VIDEO,
                label = "MP4 480p SD",
                qualityString = "480p",
                extension = "mp4",
                approximateSizeBytes = v480Size
            ),
            FormatOption(
                id = "video_360p",
                mediaType = MediaType.VIDEO,
                label = "MP4 360p (Ultra Liviano)",
                qualityString = "360p",
                extension = "mp4",
                approximateSizeBytes = v360Size
            )
        )
    }
}
