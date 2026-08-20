package com.example.service

import android.media.MediaPlayer
import com.example.data.model.MediaItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import kotlin.random.Random

data class PlayerState(
    val currentTrack: MediaItem? = null,
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 210_000L,
    val speed: Float = 1.0f,
    val isShuffle: Boolean = false,
    val isRepeatOne: Boolean = false,
    val equalizerPreset: String = "Normal",
    val bassBoost: Float = 0.5f,
    val bandValues: List<Float> = listOf(0f, 0f, 0f, 0f, 0f), // 5-band EQ
    val waveformData: List<Float> = List(20) { 0.2f }, // live audio visualizer
    val sleepTimerMinutes: Int? = null,
    val sleepTimerRemainingSec: Int = 0
) {
    val progress: Float
        get() = if (durationMs > 0) (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    val formattedCurrentTime: String
        get() {
            val sec = (currentPositionMs / 1000) % 60
            val min = (currentPositionMs / 1000) / 60
            return String.format("%02d:%02d", min, sec)
        }

    val formattedDuration: String
        get() {
            val sec = (durationMs / 1000) % 60
            val min = (durationMs / 1000) / 60
            return String.format("%02d:%02d", min, sec)
        }
}

class AudioPlayerController(private val scope: CoroutineScope) {

    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private var currentPlaylist: List<MediaItem> = emptyList()
    private var tickerJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null

    fun playTrack(item: MediaItem, playlist: List<MediaItem> = listOf(item)) {
        currentPlaylist = playlist
        val durationMs = if (item.durationSeconds > 0) item.durationSeconds * 1000L else 210_000L

        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null

            val filePath = item.localFilePath
            if (!filePath.isNullOrEmpty() && File(filePath).exists()) {
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(filePath)
                    prepare()
                    start()
                    val actualDur = duration.toLong()
                    if (actualDur > 0) {
                        _playerState.update { it.copy(durationMs = actualDur) }
                    }
                }
            } else if (item.streamUrl.startsWith("http") && !item.streamUrl.contains("youtube.com")) {
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(item.streamUrl)
                    prepareAsync()
                    setOnPreparedListener { mp ->
                        mp.start()
                        if (mp.duration > 0) {
                            _playerState.update { it.copy(durationMs = mp.duration.toLong()) }
                        }
                    }
                }
            }
        } catch (_: Exception) {}

        _playerState.update {
            it.copy(
                currentTrack = item,
                isPlaying = true,
                currentPositionMs = 0L,
                durationMs = durationMs
            )
        }
        startPlaybackTicker()
    }

    fun togglePlayPause() {
        val currentState = _playerState.value
        if (currentState.currentTrack == null) return

        val newPlaying = !currentState.isPlaying
        _playerState.update { it.copy(isPlaying = newPlaying) }

        if (newPlaying) {
            try { mediaPlayer?.start() } catch (_: Exception) {}
            startPlaybackTicker()
        } else {
            try { mediaPlayer?.pause() } catch (_: Exception) {}
            tickerJob?.cancel()
        }
    }

    fun seekTo(positionMs: Long) {
        try { mediaPlayer?.seekTo(positionMs.toInt()) } catch (_: Exception) {}
        _playerState.update {
            it.copy(currentPositionMs = positionMs.coerceIn(0L, it.durationMs))
        }
    }

    fun skipNext() {
        if (currentPlaylist.isEmpty()) return
        val current = _playerState.value.currentTrack ?: return
        val currentIndex = currentPlaylist.indexOfFirst { it.id == current.id }
        val nextIndex = if (_playerState.value.isShuffle) {
            (currentPlaylist.indices - currentIndex).randomOrNull() ?: 0
        } else {
            (currentIndex + 1) % currentPlaylist.size
        }
        playTrack(currentPlaylist[nextIndex], currentPlaylist)
    }

    fun skipPrevious() {
        if (currentPlaylist.isEmpty()) return
        val current = _playerState.value.currentTrack ?: return
        val currentIndex = currentPlaylist.indexOfFirst { it.id == current.id }
        val prevIndex = if (currentIndex > 0) currentIndex - 1 else currentPlaylist.size - 1
        playTrack(currentPlaylist[prevIndex], currentPlaylist)
    }

    fun toggleShuffle() {
        _playerState.update { it.copy(isShuffle = !it.isShuffle) }
    }

    fun toggleRepeat() {
        _playerState.update { it.copy(isRepeatOne = !it.isRepeatOne) }
    }

    fun setSpeed(speed: Float) {
        _playerState.update { it.copy(speed = speed) }
    }

    fun setBassBoost(level: Float) {
        _playerState.update { it.copy(bassBoost = level) }
    }

    fun setEqualizerPreset(preset: String) {
        val bands = when (preset) {
            "Bass Boost" -> listOf(0.8f, 0.6f, 0.1f, 0.2f, 0.3f)
            "Pop" -> listOf(0.2f, 0.4f, 0.7f, 0.5f, 0.3f)
            "Rock" -> listOf(0.6f, 0.4f, -0.2f, 0.5f, 0.7f)
            "Vocal" -> listOf(-0.2f, 0.2f, 0.8f, 0.7f, 0.1f)
            "Electronic" -> listOf(0.7f, 0.5f, 0.1f, 0.6f, 0.8f)
            "Acoustic" -> listOf(0.3f, 0.4f, 0.5f, 0.5f, 0.4f)
            else -> listOf(0f, 0f, 0f, 0f, 0f)
        }
        _playerState.update {
            it.copy(equalizerPreset = preset, bandValues = bands)
        }
    }

    fun setEqualizerBand(index: Int, value: Float) {
        val current = _playerState.value.bandValues.toMutableList()
        if (index in current.indices) {
            current[index] = value
            _playerState.update { it.copy(bandValues = current, equalizerPreset = "Personalizado") }
        }
    }

    fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        val totalSec = minutes * 60
        _playerState.update {
            it.copy(sleepTimerMinutes = minutes, sleepTimerRemainingSec = totalSec)
        }

        sleepTimerJob = scope.launch(Dispatchers.Default) {
            var rem = totalSec
            while (isActive && rem > 0) {
                delay(1000)
                rem--
                _playerState.update { it.copy(sleepTimerRemainingSec = rem) }
            }
            // Timer expired -> pause
            _playerState.update {
                it.copy(isPlaying = false, sleepTimerMinutes = null, sleepTimerRemainingSec = 0)
            }
            tickerJob?.cancel()
        }
    }

    fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        _playerState.update { it.copy(sleepTimerMinutes = null, sleepTimerRemainingSec = 0) }
    }

    private fun startPlaybackTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch(Dispatchers.Default) {
            while (isActive && _playerState.value.isPlaying) {
                delay(200) // smooth 5Hz position + visualizer update
                _playerState.update { current ->
                    val nextPos = current.currentPositionMs + (200 * current.speed).toLong()
                    if (nextPos >= current.durationMs) {
                        if (current.isRepeatOne) {
                            current.copy(currentPositionMs = 0L)
                        } else {
                            // Auto next
                            current.copy(currentPositionMs = current.durationMs, isPlaying = false)
                        }
                    } else {
                        // Generate dynamic waveform bars
                        val newWave = List(20) {
                            val base = 0.25f + (current.bassBoost * 0.2f)
                            (base + Random.nextFloat() * 0.65f).coerceIn(0.1f, 1f)
                        }
                        current.copy(
                            currentPositionMs = nextPos,
                            waveformData = newWave
                        )
                    }
                }

                if (_playerState.value.currentPositionMs >= _playerState.value.durationMs && !_playerState.value.isRepeatOne) {
                    skipNext()
                }
            }
        }
    }

    fun release() {
        tickerJob?.cancel()
        sleepTimerJob?.cancel()
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {}
        mediaPlayer = null
        _playerState.update { it.copy(isPlaying = false) }
    }
}
