package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaDao {
    @Query("SELECT * FROM downloaded_media ORDER BY downloadDate DESC")
    fun getAllDownloadedMedia(): Flow<List<MediaEntity>>

    @Query("SELECT * FROM downloaded_media WHERE mediaType = 'AUDIO' ORDER BY downloadDate DESC")
    fun getDownloadedAudio(): Flow<List<MediaEntity>>

    @Query("SELECT * FROM downloaded_media WHERE mediaType = 'VIDEO' ORDER BY downloadDate DESC")
    fun getDownloadedVideo(): Flow<List<MediaEntity>>

    @Query("SELECT * FROM downloaded_media WHERE isFavorite = 1 ORDER BY downloadDate DESC")
    fun getFavoriteMedia(): Flow<List<MediaEntity>>

    @Query("SELECT * FROM downloaded_media WHERE id = :id LIMIT 1")
    suspend fun getMediaById(id: String): MediaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownloadedMedia(media: MediaEntity)

    @Update
    suspend fun updateMedia(media: MediaEntity)

    @Query("UPDATE downloaded_media SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: String, isFavorite: Boolean)

    @Query("UPDATE downloaded_media SET title = :title, artist = :artist, album = :album, genre = :genre, year = :year WHERE id = :id")
    suspend fun updateMetadata(id: String, title: String, artist: String, album: String?, genre: String?, year: String?)

    @Query("DELETE FROM downloaded_media WHERE id = :id")
    suspend fun deleteMediaById(id: String)

    @Query("DELETE FROM downloaded_media")
    suspend fun clearAllDownloaded()

    // Search History
    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT 20")
    fun getSearchHistory(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearchQuery(query: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE `query` = :query")
    suspend fun deleteSearchQuery(query: String)

    @Query("DELETE FROM search_history")
    suspend fun clearSearchHistory()

    // Playlists
    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun getPlaylists(): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity)

    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun deletePlaylist(id: String)
}
