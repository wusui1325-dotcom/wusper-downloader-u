package com.wusper.downloader.u.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.wusper.downloader.u.MainActivity
import com.wusper.downloader.u.R

/**
 * Foreground service + notification manager that keeps active downloads alive
 * in the background and shows real-time progress / completion notifications.
 */
class DownloadForegroundService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ensureChannels(this)
        when (intent?.action) {
            ACTION_STOP -> {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                val title = intent?.getStringExtra(EXTRA_TITLE).orEmpty().ifBlank { "Wusper Downloader" }
                val stage = intent?.getStringExtra(EXTRA_STAGE).orEmpty().ifBlank { "背景下載中..." }
                val progress = intent?.getIntExtra(EXTRA_PROGRESS, -1) ?: -1
                val activeCount = intent?.getIntExtra(EXTRA_ACTIVE_COUNT, 1) ?: 1

                val notification = buildProgressNotification(
                    context = this,
                    title = if (activeCount > 1) "$title（共 $activeCount 項下載中）" else title,
                    stage = stage,
                    progressPercent = progress,
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        FOREGROUND_NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
                    )
                } else {
                    startForeground(FOREGROUND_NOTIFICATION_ID, notification)
                }
            }
        }
        return START_NOT_STICKY
    }

    companion object {
        const val CHANNEL_PROGRESS_ID = "wusper_download_progress"
        const val CHANNEL_COMPLETE_ID = "wusper_download_complete"
        private const val FOREGROUND_NOTIFICATION_ID = 4001
        private const val ACTION_UPDATE = "com.wusper.downloader.action.UPDATE_DOWNLOAD"
        private const val ACTION_STOP = "com.wusper.downloader.action.STOP_DOWNLOAD"
        private const val EXTRA_TITLE = "extra_title"
        private const val EXTRA_STAGE = "extra_stage"
        private const val EXTRA_PROGRESS = "extra_progress"
        private const val EXTRA_ACTIVE_COUNT = "extra_active_count"

        fun ensureChannels(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (nm.getNotificationChannel(CHANNEL_PROGRESS_ID) == null) {
                    val ch = NotificationChannel(
                        CHANNEL_PROGRESS_ID,
                        "背景下載進度",
                        NotificationManager.IMPORTANCE_LOW,
                    ).apply {
                        description = "顯示影片與音訊背景下載進度"
                        setShowBadge(false)
                    }
                    nm.createNotificationChannel(ch)
                }
                if (nm.getNotificationChannel(CHANNEL_COMPLETE_ID) == null) {
                    val ch = NotificationChannel(
                        CHANNEL_COMPLETE_ID,
                        "下載完成通知",
                        NotificationManager.IMPORTANCE_DEFAULT,
                    ).apply {
                        description = "影片下載完成或發生錯誤時通知"
                    }
                    nm.createNotificationChannel(ch)
                }
            }
        }

        fun updateProgress(
            context: Context,
            title: String,
            stage: String,
            progressPercent: Int,
            activeCount: Int,
        ) {
            runCatching {
                val intent = Intent(context, DownloadForegroundService::class.java).apply {
                    action = ACTION_UPDATE
                    putExtra(EXTRA_TITLE, title)
                    putExtra(EXTRA_STAGE, stage)
                    putExtra(EXTRA_PROGRESS, progressPercent)
                    putExtra(EXTRA_ACTIVE_COUNT, activeCount)
                }
                ContextCompat.startForegroundService(context, intent)
            }
        }

        fun stop(context: Context) {
            runCatching {
                val intent = Intent(context, DownloadForegroundService::class.java).apply {
                    action = ACTION_STOP
                }
                context.startService(intent)
            }
        }

        fun notifyCompleted(context: Context, title: String, filename: String) {
            runCatching {
                ensureChannels(context)
                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val pi = PendingIntent.getActivity(
                    context,
                    filename.hashCode(),
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                val notif = NotificationCompat.Builder(context, CHANNEL_COMPLETE_ID)
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle("下載完成：$title")
                    .setContentText("已儲存至 Downloads/WusperDownloader/$filename")
                    .setAutoCancel(true)
                    .setContentIntent(pi)
                    .build()
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.notify((System.currentTimeMillis() and 0x7FFFFFFF).toInt(), notif)
            }
        }

        fun notifyFailed(context: Context, title: String, reason: String) {
            runCatching {
                ensureChannels(context)
                val notif = NotificationCompat.Builder(context, CHANNEL_COMPLETE_ID)
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle("下載失敗：$title")
                    .setContentText(reason)
                    .setAutoCancel(true)
                    .build()
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.notify((System.currentTimeMillis() and 0x7FFFFFFF).toInt(), notif)
            }
        }

        private fun buildProgressNotification(
            context: Context,
            title: String,
            stage: String,
            progressPercent: Int,
        ): Notification {
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context,
                0,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val builder = NotificationCompat.Builder(context, CHANNEL_PROGRESS_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(stage)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(pi)

            if (progressPercent in 0..100) {
                builder.setProgress(100, progressPercent, false)
            } else {
                builder.setProgress(100, 0, true)
            }
            return builder.build()
        }
    }
}
