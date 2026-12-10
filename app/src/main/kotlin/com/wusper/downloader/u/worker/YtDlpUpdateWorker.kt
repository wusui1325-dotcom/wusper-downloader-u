package com.wusper.downloader.u.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.wusper.downloader.u.WusperApp
import com.wusper.downloader.u.model.YtDlpChannelPref
import com.wusper.downloader.u.storage.AppSettingsStore
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class YtDlpUpdateWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val store = AppSettingsStore(applicationContext)
        val settings = store.load()
        if (!settings.autoUpdateYtDlp) {
            return@withContext Result.success()
        }

        val ready = WusperApp.engineReady.await()
        if (!ready) {
            return@withContext Result.retry()
        }

        return@withContext try {
            val channel = when (settings.ytDlpChannel) {
                YtDlpChannelPref.NIGHTLY -> YoutubeDL.UpdateChannel.NIGHTLY
                YtDlpChannelPref.STABLE -> YoutubeDL.UpdateChannel.STABLE
            }
            YoutubeDL.getInstance().updateYoutubeDL(applicationContext, channel)
            val newVer = runCatching { YoutubeDL.getInstance().version(applicationContext) }
                .getOrNull()
                .orEmpty()
            val latest = store.load()
            store.save(
                latest.copy(
                    ytDlpVersion = newVer.ifBlank { latest.ytDlpVersion },
                    lastYtDlpCheckMs = System.currentTimeMillis()
                )
            )
            Result.success()
        } catch (t: Throwable) {
            Log.w("YtDlpUpdateWorker", "Hourly yt-dlp update check failed", t)
            Result.retry()
        }
    }
}
