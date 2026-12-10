package com.wusper.downloader.u.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.wusper.downloader.u.storage.AppSettingsStore
import com.wusper.downloader.u.storage.CookieRefreshManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Periodic background worker that refreshes all logged-in platform cookies every 1 hour
 * so yt-dlp always has fresh, non-expired local cookies.
 */
class CookieRefreshWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        return@withContext try {
            val store = AppSettingsStore(applicationContext)
            val summary = CookieRefreshManager.refreshAllLoggedIn(
                context = applicationContext,
                settingsStore = store,
                onlyIfStaleMs = 0L,
            )
            Log.i("CookieRefreshWorker", summary.message)
            Result.success()
        } catch (t: Throwable) {
            Log.w("CookieRefreshWorker", "Background cookie refresh failed", t)
            Result.retry()
        }
    }
}
