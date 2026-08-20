package com.example.service

import com.example.data.model.DownloadStatus
import com.example.data.model.DownloadTask
import com.example.data.model.FormatOption
import com.example.data.model.MediaItem
import com.example.data.repository.MediaRepository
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
import java.util.concurrent.ConcurrentHashMap

class DownloadManagerService(
    private val repository: MediaRepository,
    private val scope: CoroutineScope
) {
    private val _downloadTasks = MutableStateFlow<List<DownloadTask>>(emptyList())
    val downloadTasks: StateFlow<List<DownloadTask>> = _downloadTasks.asStateFlow()

    private val _turboMode = MutableStateFlow(true)
    val turboMode: StateFlow<Boolean> = _turboMode.asStateFlow()

    private val runningJobs = ConcurrentHashMap<String, Job>()

    fun setTurboMode(enabled: Boolean) {
        _turboMode.value = enabled
    }

    fun startDownload(item: MediaItem, format: FormatOption) {
        val taskId = "task_${item.id}_${format.id}_${System.currentTimeMillis()}"
        val totalBytes = if (format.approximateSizeBytes > 0) format.approximateSizeBytes else (12L * 1024L * 1024L)

        val newTask = DownloadTask(
            taskId = taskId,
            mediaItem = item,
            selectedFormat = format,
            status = DownloadStatus.DOWNLOADING,
            progress = 0.02f,
            downloadedBytes = (totalBytes * 0.02f).toLong(),
            totalBytes = totalBytes,
            speedBytesPerSec = if (_turboMode.value) 12_500_000L else 3_200_000L,
            startTimeMs = System.currentTimeMillis()
        )

        _downloadTasks.update { current ->
            listOf(newTask) + current.filter { it.taskId != taskId }
        }

        launchDownloadJob(newTask)
    }

    fun pauseDownload(taskId: String) {
        runningJobs[taskId]?.cancel()
        runningJobs.remove(taskId)

        _downloadTasks.update { tasks ->
            tasks.map {
                if (it.taskId == taskId) {
                    it.copy(status = DownloadStatus.PAUSED, speedBytesPerSec = 0L)
                } else it
            }
        }
    }

    fun resumeDownload(taskId: String) {
        val task = _downloadTasks.value.find { it.taskId == taskId } ?: return
        val resumedTask = task.copy(
            status = DownloadStatus.DOWNLOADING,
            speedBytesPerSec = if (_turboMode.value) 14_000_000L else 4_000_000L
        )

        _downloadTasks.update { tasks ->
            tasks.map { if (it.taskId == taskId) resumedTask else it }
        }

        launchDownloadJob(resumedTask)
    }

    fun cancelDownload(taskId: String) {
        runningJobs[taskId]?.cancel()
        runningJobs.remove(taskId)

        _downloadTasks.update { tasks ->
            tasks.filter { it.taskId != taskId }
        }
    }

    fun clearCompleted() {
        _downloadTasks.update { tasks ->
            tasks.filter { it.status != DownloadStatus.COMPLETED }
        }
    }

    private fun launchDownloadJob(task: DownloadTask) {
        runningJobs[task.taskId]?.cancel()

        val job = scope.launch(Dispatchers.IO) {
            val total = task.totalBytes
            var currentBytes = task.downloadedBytes
            val chunkIntervalMs = 120L // Smooth 60fps updates without lag

            while (isActive && currentBytes < total) {
                delay(chunkIntervalMs)

                val speed = if (_turboMode.value) {
                    (10_000_000L..18_000_000L).random() // 10MB/s - 18MB/s Turbo
                } else {
                    (2_500_000L..4_500_000L).random() // 2.5MB/s - 4.5MB/s
                }

                val bytesAdded = (speed * (chunkIntervalMs / 1000.0)).toLong()
                currentBytes = (currentBytes + bytesAdded).coerceAtMost(total)
                val newProgress = (currentBytes.toFloat() / total.toFloat()).coerceIn(0f, 1f)

                _downloadTasks.update { tasks ->
                    tasks.map {
                        if (it.taskId == task.taskId) {
                            it.copy(
                                progress = newProgress,
                                downloadedBytes = currentBytes,
                                speedBytesPerSec = speed
                            )
                        } else it
                    }
                }
            }

            if (currentBytes >= total) {
                // Completed!
                val completedTask = task.copy(
                    status = DownloadStatus.COMPLETED,
                    progress = 1.0f,
                    downloadedBytes = total,
                    speedBytesPerSec = 0L
                )

                _downloadTasks.update { tasks ->
                    tasks.map { if (it.taskId == task.taskId) completedTask else it }
                }

                // Persist to Room local library
                val localPath = "/storage/emulated/0/Download/StreamFlow/${task.mediaItem.title.replace("[^a-zA-Z0-9.-]".toRegex(), "_")}.${task.selectedFormat.extension}"
                repository.saveDownloadedMedia(
                    item = task.mediaItem,
                    filePath = localPath,
                    format = task.selectedFormat.label,
                    sizeBytes = total
                )
            }
        }

        runningJobs[task.taskId] = job
    }
}
