package com.wusper.downloader.u.storage

import android.content.Context
import android.util.Log
import android.webkit.CookieManager
import com.wusper.downloader.u.model.LoginPlatform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

data class CookieRefreshSummary(
    val refreshedCount: Int,
    val totalLoggedIn: Int,
    val message: String,
)

/**
 * Keeps platform cookies fresh automatically by performing lightweight authenticated
 * HTTP heartbeat requests bridged directly to Android's CookieManager, then re-exporting
 * fresh Netscape cookie files for local yt-dlp execution.
 */
object CookieRefreshManager {

    private const val TAG = "CookieRefreshManager"
    const val DEFAULT_STALE_MS = 15L * 60L * 1000L // 15 minutes

    private val webViewCookieJar = object : CookieJar {
        override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
            val cm = runCatching { CookieManager.getInstance() }.getOrNull() ?: return
            val urlStr = url.toString()
            for (cookie in cookies) {
                cm.setCookie(urlStr, cookie.toString())
            }
            cm.flush()
        }

        override fun loadForRequest(url: HttpUrl): List<Cookie> {
            val cm = runCatching { CookieManager.getInstance() }.getOrNull() ?: return emptyList()
            val raw = cm.getCookie(url.toString()) ?: return emptyList()
            return raw.split(";").mapNotNull { part ->
                Cookie.parse(url, part.trim())
            }
        }
    }

    private val client = OkHttpClient.Builder()
        .cookieJar(webViewCookieJar)
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    suspend fun refreshPlatform(
        context: Context,
        settingsStore: AppSettingsStore,
        platform: LoginPlatform,
    ): Boolean = withContext(Dispatchers.IO) {
        val state = settingsStore.load().platformLogins[platform.id]
        if (state?.loggedIn != true) return@withContext false

        try {
            val ua = if (platform.preferDesktopWeb) {
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
            } else {
                "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
            }
            val req = Request.Builder()
                .url(platform.refreshUrl)
                .header("User-Agent", ua)
                .header("Accept", "text/html,application/xhtml+xml,application/json;q=0.9,*/*;q=0.8")
                .header("Accept-Language", "zh-TW,zh;q=0.9,en;q=0.8")
                .get()
                .build()

            client.newCall(req).execute().use { resp ->
                // Response Set-Cookie headers are automatically saved via webViewCookieJar
                resp.body?.close()
            }

            runCatching { CookieManager.getInstance().flush() }
            settingsStore.exportPlatformCookiesFromWebView(platform)
        } catch (t: Throwable) {
            Log.w(TAG, "Cookie refresh skipped for ${platform.id}: ${t.message}")
            // Still re-export from CookieManager in case WebView refreshed them earlier
            runCatching { settingsStore.exportPlatformCookiesFromWebView(platform) }.getOrDefault(false)
        }
    }

    suspend fun refreshIfStaleForUrl(
        context: Context,
        settingsStore: AppSettingsStore,
        url: String,
        maxAgeMs: Long = DEFAULT_STALE_MS,
    ) {
        val platform = LoginPlatform.matchForUrl(url) ?: return
        val state = settingsStore.load().platformLogins[platform.id] ?: return
        if (!state.loggedIn) return
        val age = System.currentTimeMillis() - state.updatedAtMs
        if (age >= maxAgeMs) {
            refreshPlatform(context, settingsStore, platform)
        }
    }

    suspend fun refreshAllLoggedIn(
        context: Context,
        settingsStore: AppSettingsStore,
        onlyIfStaleMs: Long = 0L,
    ): CookieRefreshSummary = withContext(Dispatchers.IO) {
        val settings = settingsStore.load()
        val now = System.currentTimeMillis()
        val loggedInPlatforms = LoginPlatform.entries.filter { p ->
            settings.platformLogins[p.id]?.loggedIn == true
        }
        if (loggedInPlatforms.isEmpty()) {
            return@withContext CookieRefreshSummary(0, 0, "尚未登入任何平台")
        }

        var refreshed = 0
        for (platform in loggedInPlatforms) {
            val lastUpdate = settings.platformLogins[platform.id]?.updatedAtMs ?: 0L
            if (onlyIfStaleMs > 0L && (now - lastUpdate) < onlyIfStaleMs) {
                continue
            }
            if (refreshPlatform(context, settingsStore, platform)) {
                refreshed++
            }
        }
        CookieRefreshSummary(
            refreshedCount = refreshed,
            totalLoggedIn = loggedInPlatforms.size,
            message = "已自動刷新 $refreshed / ${loggedInPlatforms.size} 個平台 Cookie",
        )
    }
}
