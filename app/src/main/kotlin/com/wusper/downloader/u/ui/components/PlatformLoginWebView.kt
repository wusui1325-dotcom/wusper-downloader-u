package com.wusper.downloader.u.ui.components

import android.annotation.SuppressLint
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.wusper.downloader.u.model.LoginPlatform
import com.wusper.downloader.u.ui.theme.GaiRadii
import com.wusper.downloader.u.ui.theme.GaiTheme
import com.wusper.downloader.u.ui.theme.WusperCreativeProgressBar
import kotlinx.coroutines.delay

/**
 * Embedded in-app WebView opened directly at the chosen platform's login page.
 * Automatically monitors WebView cookies and URLs to detect login completion,
 * exports cookies locally for yt-dlp, and closes seamlessly.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PlatformLoginWebView(
    platform: LoginPlatform,
    alreadyLoggedIn: Boolean,
    onLoginDetected: (LoginPlatform) -> Unit,
    onSignOut: (LoginPlatform) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = GaiTheme.colors
    val typography = GaiTheme.typography

    var currentUrl by remember(platform) { mutableStateOf(platform.loginUrl) }
    var loadProgress by remember(platform) { mutableFloatStateOf(0.1f) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var loginTriggered by remember(platform) { mutableStateOf(false) }

    fun hasAuthCookiesNow(): Boolean {
        val cm = CookieManager.getInstance()
        for (domain in platform.cookieDomains) {
            val raw = cm.getCookie(domain) ?: continue
            val keys = raw.split(";").mapNotNull { part ->
                val idx = part.indexOf('=')
                if (idx > 0) part.substring(0, idx).trim() else null
            }
            if (platform.authCookieKeys.any { expected -> keys.any { it.equals(expected, ignoreCase = true) } }) {
                return true
            }
        }
        return false
    }

    // Only auto-detect new login completion when not opening an already-logged-in session
    LaunchedEffect(platform, alreadyLoggedIn) {
        if (alreadyLoggedIn) return@LaunchedEffect
        val initialHadCookies = hasAuthCookiesNow()
        while (!loginTriggered) {
            delay(1200L)
            val nowHasCookies = hasAuthCookiesNow()
            val awayFromLoginPage = !currentUrl.contains("login", ignoreCase = true) &&
                !currentUrl.contains("ServiceLogin", ignoreCase = true) &&
                !currentUrl.contains("passport", ignoreCase = true)
            if (nowHasCookies && (!initialHadCookies || awayFromLoginPage)) {
                loginTriggered = true
                onLoginDetected(platform)
                break
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgApp)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.bgPanel)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(GaiRadii.PillShape)
                    .background(colors.bgSurface)
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "關閉瀏覽器",
                    tint = colors.inkPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }

            PlatformBrandLogo(platform = platform, size = 26.dp)

            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = "登入 ${platform.displayName}",
                    style = typography.button.copy(color = colors.inkPrimary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                BasicText(
                    text = "自動偵測登入狀態 · 僅儲存於本機",
                    style = typography.statCaption.copy(color = colors.inkSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Refresh button
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(GaiRadii.PillShape)
                    .background(colors.bgSurface)
                    .clickable { webViewRef?.reload() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "重新整理",
                    tint = colors.inkPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }

            if (alreadyLoggedIn) {
                Row(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(GaiRadii.PillShape)
                        .background(colors.errorBg)
                        .clickable {
                            onSignOut(platform)
                            onDismiss()
                        }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Logout,
                        contentDescription = "登出",
                        tint = colors.error,
                        modifier = Modifier.size(16.dp),
                    )
                    BasicText(
                        text = "登出",
                        style = typography.chip.copy(color = colors.error),
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(GaiRadii.PillShape)
                        .background(colors.accentBlue)
                        .clickable {
                            if (!loginTriggered) {
                                loginTriggered = true
                                onLoginDetected(platform)
                            }
                        }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "完成登入",
                        tint = colors.inkOnAccent,
                        modifier = Modifier.size(16.dp),
                    )
                    BasicText(
                        text = "完成",
                        style = typography.chip.copy(color = colors.inkOnAccent),
                    )
                }
            }
        }

        if (loadProgress < 0.99f) {
            WusperCreativeProgressBar(
                progress = loadProgress,
                height = 4.dp,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.lineWhisper)
            )
        }

        // Embedded WebView
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            factory = { ctx ->
                WebView(ctx).apply {
                    val cm = CookieManager.getInstance()
                    cm.setAcceptCookie(true)
                    cm.setAcceptThirdPartyCookies(this, true)

                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.databaseEnabled = true
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = true
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                    // Modern mobile browser UA so Google / Bilibili / X login pages work cleanly
                    settings.userAgentString =
                        "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val url = request?.url?.toString() ?: return false
                            if (url.startsWith("http://") || url.startsWith("https://")) {
                                currentUrl = url
                                return false
                            }
                            // Ignore custom app-scheme deep links (bilibili://, youtube://) so user stays in-app
                            return true
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            if (!url.isNullOrBlank()) currentUrl = url
                            CookieManager.getInstance().flush()
                        }
                    }

                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            loadProgress = (newProgress / 100f).coerceIn(0.05f, 1f)
                        }
                    }

                    loadUrl(platform.loginUrl)
                    webViewRef = this
                }
            },
            onRelease = { view ->
                runCatching {
                    view.stopLoading()
                    view.destroy()
                }
            }
        )
    }
}
