package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Downloading
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DownloadStatus
import com.example.data.model.DownloadTask
import com.example.data.model.MediaItem
import com.example.ui.components.DownloadItemRow
import com.example.ui.theme.CardSurfaceDark
import com.example.ui.theme.CardSurfaceHighlight
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.TextMutedDark
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.VioletSecondary

@Composable
fun DownloadsScreen(
    downloadTasks: List<DownloadTask>,
    turboMode: Boolean,
    onToggleTurboMode: (Boolean) -> Unit,
    onPauseTask: (String) -> Unit,
    onResumeTask: (String) -> Unit,
    onCancelTask: (String) -> Unit,
    onClearCompleted: () -> Unit,
    onOpenMedia: (MediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTasks = remember(downloadTasks) {
        downloadTasks.filter { it.status == DownloadStatus.DOWNLOADING || it.status == DownloadStatus.PAUSED || it.status == DownloadStatus.QUEUED }
    }

    val completedTasks = remember(downloadTasks) {
        downloadTasks.filter { it.status == DownloadStatus.COMPLETED }
    }

    val totalSpeedBytes = remember(downloadTasks) {
        downloadTasks.filter { it.status == DownloadStatus.DOWNLOADING }.sumOf { it.speedBytesPerSec }
    }

    val formattedTotalSpeed = remember(totalSpeedBytes) {
        val mb = totalSpeedBytes / (1024.0 * 1024.0)
        if (mb >= 1.0) String.format("%.1f MB/s", mb)
        else String.format("%.0f KB/s", totalSpeedBytes / 1024.0)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Gestor de Descargas",
                        color = TextPrimaryDark,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Motor multi-hilo ultra rápido optimizado",
                        color = TextSecondaryDark,
                        fontSize = 12.sp
                    )
                }

                if (completedTasks.isNotEmpty()) {
                    IconButton(
                        onClick = onClearCompleted,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CardSurfaceDark)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Limpiar completadas",
                            tint = TextMutedDark,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Turbo Speed Banner & Toggle
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFF36343B),
                                Color(0xFF25232A)
                            )
                        )
                    )
                    .border(1.dp, if (turboMode) CyanPrimary.copy(alpha = 0.5f) else GlassBorder, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(if (turboMode) CyanPrimary else CardSurfaceHighlight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FlashOn,
                                contentDescription = null,
                                tint = if (turboMode) Color.Black else TextMutedDark,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Modo Turbo Multi-Hilo",
                                    color = TextPrimaryDark,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (turboMode) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(EmeraldSuccess.copy(alpha = 0.2f))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text("ACTIVO", color = EmeraldSuccess, fontSize = 9.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                            Text(
                                text = if (activeTasks.isNotEmpty()) "Velocidad Global: $formattedTotalSpeed" else "Acelera las descargas de música y video hasta 5x",
                                color = if (activeTasks.isNotEmpty() && totalSpeedBytes > 0) EmeraldSuccess else TextSecondaryDark,
                                fontSize = 12.sp,
                                fontWeight = if (activeTasks.isNotEmpty()) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }

                    Switch(
                        checked = turboMode,
                        onCheckedChange = onToggleTurboMode,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = CyanPrimary,
                            uncheckedThumbColor = TextMutedDark,
                            uncheckedTrackColor = CardSurfaceHighlight
                        ),
                        modifier = Modifier.testTag("turbo_mode_switch")
                    )
                }
            }
        }

        // Device Storage Path & Notification Indicator
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardSurfaceDark)
                    .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(CardSurfaceHighlight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DownloadDone,
                            contentDescription = null,
                            tint = CyanPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Carpeta de destino: /Download",
                            color = TextPrimaryDark,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tus archivos MP3/MP4 se guardan en el almacenamiento y emiten notificación como Chrome",
                            color = TextSecondaryDark,
                            fontSize = 10.5.sp
                        )
                    }
                }
            }
        }

        // Active Tasks Section
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.Downloading, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(18.dp))
                Text(
                    text = "En Progreso (${activeTasks.size})",
                    color = TextPrimaryDark,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (activeTasks.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardSurfaceDark)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.CloudDownload,
                            contentDescription = null,
                            tint = TextMutedDark,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No hay descargas activas en este momento",
                            color = TextMutedDark,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            items(activeTasks, key = { it.taskId }) { task ->
                DownloadItemRow(
                    task = task,
                    onPause = { onPauseTask(task.taskId) },
                    onResume = { onResumeTask(task.taskId) },
                    onCancel = { onCancelTask(task.taskId) },
                    onOpenMedia = { onOpenMedia(task.mediaItem) }
                )
            }
        }

        // Completed Tasks Section
        if (completedTasks.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.DownloadDone, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Descargas Completadas (${completedTasks.size})",
                        color = TextPrimaryDark,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            items(completedTasks, key = { it.taskId }) { task ->
                DownloadItemRow(
                    task = task,
                    onPause = {},
                    onResume = {},
                    onCancel = { onCancelTask(task.taskId) },
                    onOpenMedia = { onOpenMedia(task.mediaItem) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}
