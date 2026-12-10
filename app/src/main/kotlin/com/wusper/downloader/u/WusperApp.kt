package com.wusper.downloader.u

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.wusper.downloader.u.storage.AppSettingsStore
import com.wusper.downloader.u.worker.YtDlpUpdateWorker
import com.yausername.aria2c.Aria2c
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class WusperApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        initEngineAsync(applicationContext)
        val settings = AppSettingsStore(applicationContext).load()
        syncHourlyYtDlpUpdateSchedule(applicationContext, settings.autoUpdateYtDlp)
    }

    private fun initEngineAsync(context: Context) {
        appScope.launch {
            val ok = try {
                YoutubeDL.getInstance().init(context)
                runCatching { FFmpeg.getInstance().init(context) }
                runCatching { Aria2c.getInstance().init(context) }
                val ver = runCatching { YoutubeDL.getInstance().version(context) }.getOrNull().orEmpty()
                if (ver.isNotBlank()) {
                    val store = AppSettingsStore(context)
                    val cur = store.load()
                    if (cur.ytDlpVersion != ver) {
                        store.save(cur.copy(ytDlpVersion = ver))
                    }
                }
                true
            } catch (t: Throwable) {
                Log.e("WusperApp", "Failed to initialize local yt-dlp engine", t)
                false
            }
            if (!engineReady.isCompleted) {
                engineReady.complete(ok)
            }
        }
    }

    companion object {
        private const val UNIQUE_UPDATE_WORK = "wusper_u_ytdlp_hourly_update"
        val engineReady = CompletableDeferred<Boolean>()

        fun syncHourlyYtDlpUpdateSchedule(context: Context, enabled: Boolean) {
            val wm = WorkManager.getInstance(context)
            if (!enabled) {
                wm.cancelUniqueWork(UNIQUE_UPDATE_WORK)
                return
            }
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<YtDlpUpdateWorker>(
                1L, TimeUnit.HOURS
            )
                .setConstraints(constraints)
                .build()
            wm.enqueueUniquePeriodicWork(
                UNIQUE_UPDATE_WORK,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
