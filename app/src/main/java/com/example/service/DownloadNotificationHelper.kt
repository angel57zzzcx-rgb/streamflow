package com.example.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.FileProvider
import com.example.MainActivity
import com.example.R
import com.example.data.model.MediaItem
import java.io.File

object DownloadNotificationHelper {

    private const val CHANNEL_ID = "streamflow_downloads_channel"
    private const val CHANNEL_NAME = "Descargas de StreamFlow"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notificaciones de descarga al estilo Chrome"
                setShowBadge(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    private fun getNotificationId(taskId: String): Int {
        return taskId.hashCode()
    }

    fun showProgressNotification(
        context: Context,
        taskId: String,
        item: MediaItem,
        progress: Float,
        speedBytesPerSec: Long,
        extension: String
    ) {
        createNotificationChannel(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return
            }
        }

        val percent = (progress * 100).toInt().coerceIn(0, 100)
        val speedMb = speedBytesPerSec / (1024.0 * 1024.0)
        val speedStr = String.format("%.1f MB/s", speedMb)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            getNotificationId(taskId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle("Descargando ${item.title}")
            .setContentText("$percent% • $speedStr • Guardando en Download/${extension.uppercase()}")
            .setProgress(100, percent, false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)

        try {
            NotificationManagerCompat.from(context).notify(getNotificationId(taskId), builder.build())
        } catch (_: SecurityException) {
            // Ignored if permissions are not granted yet
        }
    }

    fun showCompleteNotification(
        context: Context,
        taskId: String,
        item: MediaItem,
        file: File,
        extension: String
    ) {
        createNotificationChannel(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return
            }
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("EXTRA_PLAY_ITEM_ID", item.id)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            getNotificationId(taskId) + 1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val mimeType = if (extension.equals("mp3", ignoreCase = true)) "audio/mpeg" else "video/mp4"

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle("Descarga finalizada")
            .setContentText("${file.name} guardado en Download")
            .setSubText("Carpeta Download")
            .setAutoCancel(true)
            .setOngoing(false)
            .setProgress(0, 0, false)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_STATUS)

        try {
            val notificationManager = NotificationManagerCompat.from(context)
            // Remove the progress notification
            notificationManager.cancel(getNotificationId(taskId))
            // Post completed notification
            notificationManager.notify(getNotificationId(taskId) + 1000, builder.build())
        } catch (_: SecurityException) {
            // Ignored
        }
    }

    fun cancelNotification(context: Context, taskId: String) {
        try {
            NotificationManagerCompat.from(context).cancel(getNotificationId(taskId))
            NotificationManagerCompat.from(context).cancel(getNotificationId(taskId) + 1000)
        } catch (_: SecurityException) {
            // Ignored
        }
    }
}
