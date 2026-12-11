package com.wusper.downloader.u.model

import kotlinx.serialization.Serializable

@Serializable
enum class LoginPlatform(
    val id: String,
    val displayName: String,
    val loginUrl: String,
    val refreshUrl: String,
    val cookieDomains: List<String>,
    val authCookieKeys: List<String>,
    val urlKeywords: List<String>,
    val preferDesktopWeb: Boolean = false,
) {
    YOUTUBE(
        id = "youtube",
        displayName = "YouTube",
        loginUrl = "https://accounts.google.com/ServiceLogin?service=youtube&continue=https%3A%2F%2Fm.youtube.com%2F",
        refreshUrl = "https://www.youtube.com/",
        cookieDomains = listOf("https://youtube.com", "https://www.youtube.com", "https://m.youtube.com", "https://accounts.google.com"),
        authCookieKeys = listOf("SAPISID", "__Secure-3PAPISID", "LOGIN_INFO", "SID"),
        urlKeywords = listOf("youtube.com", "youtu.be", "music.youtube.com"),
        preferDesktopWeb = false,
    ),
    BILIBILI(
        id = "bilibili",
        displayName = "Bilibili (B站)",
        loginUrl = "https://passport.bilibili.com/login",
        refreshUrl = "https://api.bilibili.com/x/web-interface/nav",
        cookieDomains = listOf("https://bilibili.com", "https://www.bilibili.com", "https://passport.bilibili.com", "https://api.bilibili.com"),
        authCookieKeys = listOf("SESSDATA", "bili_jct", "DedeUserID"),
        urlKeywords = listOf("bilibili.com", "b23.tv"),
        preferDesktopWeb = true,
    ),
    X_TWITTER(
        id = "x",
        displayName = "X (Twitter)",
        loginUrl = "https://x.com/i/flow/login",
        refreshUrl = "https://x.com/home",
        cookieDomains = listOf("https://x.com", "https://twitter.com", "https://mobile.x.com"),
        authCookieKeys = listOf("auth_token"),
        urlKeywords = listOf("x.com", "twitter.com", "t.co"),
        preferDesktopWeb = false,
    ),
    TIKTOK(
        id = "tiktok",
        displayName = "TikTok",
        loginUrl = "https://www.tiktok.com/login",
        refreshUrl = "https://www.tiktok.com/",
        cookieDomains = listOf("https://www.tiktok.com", "https://m.tiktok.com"),
        authCookieKeys = listOf("sessionid", "sessionid_ss", "sid_tt"),
        urlKeywords = listOf("tiktok.com", "vt.tiktok.com", "vm.tiktok.com"),
        preferDesktopWeb = false,
    ),
    INSTAGRAM(
        id = "instagram",
        displayName = "Instagram",
        loginUrl = "https://www.instagram.com/accounts/login/",
        refreshUrl = "https://www.instagram.com/",
        cookieDomains = listOf("https://www.instagram.com", "https://i.instagram.com"),
        authCookieKeys = listOf("sessionid", "ds_user_id"),
        urlKeywords = listOf("instagram.com", "instagr.am"),
        preferDesktopWeb = false,
    ),
    TWITCH(
        id = "twitch",
        displayName = "Twitch",
        loginUrl = "https://www.twitch.tv/login",
        refreshUrl = "https://www.twitch.tv/",
        cookieDomains = listOf("https://www.twitch.tv", "https://m.twitch.tv", "https://passport.twitch.tv"),
        authCookieKeys = listOf("auth-token", "twilight-user"),
        urlKeywords = listOf("twitch.tv", "clips.twitch.tv"),
        preferDesktopWeb = true,
    );

    companion object {
        fun matchForUrl(url: String): LoginPlatform? {
            val lower = url.lowercase()
            return entries.firstOrNull { platform ->
                platform.urlKeywords.any { kw -> lower.contains(kw) }
            }
        }
    }
}

@Serializable
data class PlatformLoginState(
    val loggedIn: Boolean = false,
    val updatedAtMs: Long = 0L,
)

@Serializable
enum class ThemePreference(val labelZh: String) {
    LIGHT("明亮"),
    DARK("黑暗"),
    SYSTEM("跟隨系統"),
}

@Serializable
enum class UiDesignStyle(val labelZh: String, val descZh: String) {
    ORIGINAL("原設計", "經典流光膠囊與側邊抽屜介面"),
    LIQUID_GLASS("新設計", "Liquid Glass 光學折射玻璃與物理彈簧介面"),
}

@Serializable
data class CustomThemeColors(
    val bgApp: Long? = null,
    val bgSidebar: Long? = null,
    val bgSurface: Long? = null,
    val bgInput: Long? = null,
    val bgPanel: Long? = null,
    val accentBlue: Long? = null,
    val inkPrimary: Long? = null,
    val inkSecondary: Long? = null,
    val haloPrimary: Long? = null,
) {
    fun hasAnyCustom(): Boolean =
        bgApp != null || bgSidebar != null || bgSurface != null ||
            bgInput != null || bgPanel != null || accentBlue != null ||
            inkPrimary != null || inkSecondary != null || haloPrimary != null
}

@Serializable
enum class YtDlpChannelPref(val labelZh: String) {
    STABLE("穩定版 (Stable)"),
    NIGHTLY("每日版 (Nightly)"),
}

@Serializable
enum class VideoCodecPref(val labelZh: String, val ytDlpSortToken: String?) {
    AUTO("自動", null),
    H264("H.264 (AVC)", "vcodec:h264"),
    H265("H.265 (HEVC)", "vcodec:h265"),
    VP9("VP9", "vcodec:vp9"),
    AV1("AV1", "vcodec:av01"),
}

@Serializable
enum class AudioCodecPref(val labelZh: String, val ytDlpSortToken: String?) {
    AUTO("自動", null),
    AAC("AAC", "acodec:m4a"),
    OPUS("Opus", "acodec:opus"),
    FLAC("FLAC", "acodec:flac"),
}

@Serializable
enum class DanmakuFps(val labelZh: String, val fpsValue: Int?) {
    FPS_30("30 fps", 30),
    FPS_60("60 fps", 60),
    FOLLOW_VIDEO("跟隨影片幀數", null),
}

@Serializable
enum class DanmakuEncoding(val labelZh: String, val descZh: String) {
    SOFT_ASS("軟字幕封裝 (ASS)", "不重編碼，快速封裝或輸出 ASS 彈幕軌"),
    BURN_H264("硬壓燒錄 (H.264)", "透過 FFmpeg 將彈幕燒錄進畫面（相容性最佳）"),
    BURN_H265("硬壓燒錄 (H.265)", "透過 FFmpeg 以 HEVC 燒錄彈幕（檔案更小）"),
    KEEP_FILES("保留獨立 XML + ASS", "不修改影片，於儲存資料夾同時保留彈幕檔"),
}

@Serializable
data class AppSettings(
    // 1. 登入狀態
    val platformLogins: Map<String, PlatformLoginState> = emptyMap(),

    // 2. 內核更新
    val autoUpdateYtDlp: Boolean = true,
    val ytDlpChannel: YtDlpChannelPref = YtDlpChannelPref.STABLE,
    val ytDlpVersion: String = "",
    val lastYtDlpCheckMs: Long = 0L,

    // 3. 主題與自定義配色
    val uiDesignStyle: UiDesignStyle = UiDesignStyle.ORIGINAL,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val customLightColors: CustomThemeColors = CustomThemeColors(),
    val customDarkColors: CustomThemeColors = CustomThemeColors(),

    // 4. 預設儲存位置
    val customSaveTreeUri: String = "",
    val customSaveDisplayPath: String = "Downloads/WusperDownloaderU",

    // 5. 下載設定
    val preferredVideoCodec: VideoCodecPref = VideoCodecPref.AUTO,
    val preferredAudioCodec: AudioCodecPref = AudioCodecPref.AUTO,
    val maxConcurrentConnections: Int = 4,
    val downloadSubtitles: Boolean = false,
    val saveThumbnail: Boolean = false,
    val embedMetadata: Boolean = true,
    val bilibiliDanmakuEnabled: Boolean = false,
    val danmakuFps: DanmakuFps = DanmakuFps.FPS_60,
    val danmakuEncoding: DanmakuEncoding = DanmakuEncoding.SOFT_ASS,
)
