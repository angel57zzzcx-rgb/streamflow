package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.MediaItem
import com.example.data.model.MediaType

@Entity(tableName = "downloaded_media")
data class MediaEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val durationSeconds: Int,
    val thumbnailUrl: String,
    val streamUrl: String,
    val youtubeVideoId: String,
    val mediaType: String, // "AUDIO" or "VIDEO"
    val category: String,
    val viewsCount: Long,
    val isFavorite: Boolean,
    val localFilePath: String?,
    val downloadedFormat: String?,
    val fileSizeBytes: Long,
    val downloadDate: Long,
    val album: String? = null,
    val genre: String? = null,
    val year: String? = null
) {
    fun toMediaItem(): MediaItem {
        return MediaItem(
            id = id,
            title = title,
            artist = artist,
            durationSeconds = durationSeconds,
            thumbnailUrl = thumbnailUrl,
            streamUrl = streamUrl,
            youtubeVideoId = youtubeVideoId,
            mediaType = if (mediaType == "AUDIO") MediaType.AUDIO else MediaType.VIDEO,
            category = category,
            viewsCount = viewsCount,
            isFavorite = isFavorite,
            isDownloaded = true,
            localFilePath = localFilePath,
            downloadedFormat = downloadedFormat,
            fileSizeBytes = fileSizeBytes,
            downloadDate = downloadDate
        )
    }

    companion object {
        fun fromMediaItem(item: MediaItem, filePath: String?, format: String?, sizeBytes: Long): MediaEntity {
            return MediaEntity(
                id = item.id,
                title = item.title,
                artist = item.artist,
                durationSeconds = item.durationSeconds,
                thumbnailUrl = item.thumbnailUrl,
                streamUrl = item.streamUrl,
                youtubeVideoId = item.youtubeVideoId,
                mediaType = item.mediaType.name,
                category = item.category,
                viewsCount = item.viewsCount,
                isFavorite = item.isFavorite,
                localFilePath = filePath ?: item.localFilePath,
                downloadedFormat = format ?: item.downloadedFormat,
                fileSizeBytes = if (sizeBytes > 0) sizeBytes else item.fileSizeBytes,
                downloadDate = if (item.downloadDate > 0) item.downloadDate else System.currentTimeMillis()
            )
        }
    }
}

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String = "",
    val coverUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
