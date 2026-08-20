package com.example.data.model

enum class MediaType {
    AUDIO,
    VIDEO
}

enum class DownloadStatus {
    IDLE,
    QUEUED,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    FAILED
}

data class FormatOption(
    val id: String,
    val mediaType: MediaType,
    val label: String, // e.g. "MP3 320 kbps (Alta Calidad)", "1080p Full HD"
    val qualityString: String, // "320kbps", "1080p", "FLAC", "720p"
    val extension: String, // "mp3", "mp4", "flac", "m4a"
    val approximateSizeBytes: Long,
    val isRecommended: Boolean = false,
    val isLossless: Boolean = false
) {
    val formattedSize: String
        get() {
            val mb = approximateSizeBytes / (1024.0 * 1024.0)
            return if (mb >= 1024) {
                String.format("%.2f GB", mb / 1024.0)
            } else {
                String.format("%.1f MB", mb)
            }
        }
}

data class MediaItem(
    val id: String,
    val title: String,
    val artist: String,
    val durationSeconds: Int,
    val thumbnailUrl: String,
    val streamUrl: String = "",
    val youtubeVideoId: String = "",
    val mediaType: MediaType = MediaType.VIDEO,
    val category: String = "Tendencias",
    val viewsCount: Long = 0,
    val publishDate: String = "Reciente",
    val description: String = "",
    val isFavorite: Boolean = false,
    val isDownloaded: Boolean = false,
    val localFilePath: String? = null,
    val downloadedFormat: String? = null,
    val fileSizeBytes: Long = 0L,
    val downloadDate: Long = 0L
) {
    val formattedDuration: String
        get() {
            val minutes = durationSeconds / 60
            val seconds = durationSeconds % 60
            return String.format("%02d:%02d", minutes, seconds)
        }

    val formattedViews: String
        get() {
            return when {
                viewsCount >= 1_000_000 -> String.format("%.1fM vistas", viewsCount / 1_000_000.0)
                viewsCount >= 1_000 -> String.format("%.1fK vistas", viewsCount / 1_000.0)
                viewsCount > 0 -> "$viewsCount vistas"
                else -> ""
            }
        }
}

data class DownloadTask(
    val taskId: String,
    val mediaItem: MediaItem,
    val selectedFormat: FormatOption,
    val status: DownloadStatus = DownloadStatus.QUEUED,
    val progress: Float = 0f, // 0.0 to 1.0
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val speedBytesPerSec: Long = 0L,
    val startTimeMs: Long = System.currentTimeMillis(),
    val errorMessage: String? = null
) {
    val formattedSpeed: String
        get() {
            val kb = speedBytesPerSec / 1024.0
            return if (kb >= 1024) {
                String.format("%.1f MB/s", kb / 1024.0)
            } else {
                String.format("%.0f KB/s", kb)
            }
        }

    val formattedProgressPercentage: String
        get() = "${(progress * 100).toInt()}%"

    val formattedEta: String
        get() {
            if (speedBytesPerSec <= 0 || progress >= 1f) return "--:--"
            val remainingBytes = totalBytes - downloadedBytes
            val remainingSec = remainingBytes / speedBytesPerSec
            val min = remainingSec / 60
            val sec = remainingSec % 60
            return String.format("%02d:%02d", min, sec)
        }

    val formattedDownloadedSize: String
        get() {
            val currentMb = downloadedBytes / (1024.0 * 1024.0)
            val totalMb = totalBytes / (1024.0 * 1024.0)
            return String.format("%.1f / %.1f MB", currentMb, totalMb)
        }
}

data class Playlist(
    val id: String,
    val name: String,
    val description: String = "",
    val coverUrl: String = "",
    val itemsCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
