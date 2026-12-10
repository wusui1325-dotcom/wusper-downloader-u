package com.wusper.downloader.u.engine

import android.content.Context
import com.wusper.downloader.u.WusperApp
import com.wusper.downloader.u.model.AppSettings
import com.wusper.downloader.u.model.DanmakuEncoding
import com.wusper.downloader.u.model.InspectResponse
import com.wusper.downloader.u.model.VideoCaps
import com.wusper.downloader.u.model.YtDlpChannelPref
import com.wusper.downloader.u.storage.AppSettingsStore
import com.wusper.downloader.u.storage.CookieRefreshManager
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

data class LocalDownloadOutput(
    val primaryMediaFile: File,
    val sidecarFiles: List<File>,
)

data class YtDlpUpdateOutcome(
    val success: Boolean,
    val updated: Boolean,
    val version: String,
    val message: String,
)

class LocalYtDlpEngine(
    private val context: Context,
    private val settingsStore: AppSettingsStore,
) {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun ensureReady(): Boolean = WusperApp.engineReady.await()

    suspend fun getInstalledVersion(): String = withContext(Dispatchers.IO) {
        if (!ensureReady()) return@withContext "初始化失敗"
        runCatching { YoutubeDL.getInstance().version(context) }.getOrNull().orEmpty().ifBlank { "內建版本" }
    }

    suspend fun updateYtDlp(channelPref: YtDlpChannelPref): YtDlpUpdateOutcome = withContext(Dispatchers.IO) {
        if (!ensureReady()) {
            return@withContext YtDlpUpdateOutcome(false, false, "", "本地引擎尚未就緒")
        }
        try {
            val channel = when (channelPref) {
                YtDlpChannelPref.NIGHTLY -> YoutubeDL.UpdateChannel.NIGHTLY
                YtDlpChannelPref.STABLE -> YoutubeDL.UpdateChannel.STABLE
            }
            val status = YoutubeDL.getInstance().updateYoutubeDL(context, channel)
            val ver = runCatching { YoutubeDL.getInstance().version(context) }.getOrNull().orEmpty()
            val cur = settingsStore.load()
            settingsStore.save(
                cur.copy(
                    ytDlpVersion = ver.ifBlank { cur.ytDlpVersion },
                    lastYtDlpCheckMs = System.currentTimeMillis()
                )
            )
            when (status) {
                YoutubeDL.UpdateStatus.DONE -> YtDlpUpdateOutcome(
                    success = true,
                    updated = true,
                    version = ver,
                    message = "yt-dlp 已更新至最新版本 ($ver)"
                )
                YoutubeDL.UpdateStatus.ALREADY_UP_TO_DATE -> YtDlpUpdateOutcome(
                    success = true,
                    updated = false,
                    version = ver,
                    message = "yt-dlp 已是最新版本 ($ver)"
                )
                else -> YtDlpUpdateOutcome(
                    success = true,
                    updated = false,
                    version = ver,
                    message = "檢查完成 ($ver)"
                )
            }
        } catch (t: Throwable) {
            YtDlpUpdateOutcome(
                success = false,
                updated = false,
                version = getInstalledVersion(),
                message = "更新失敗：${t.message ?: "請檢查網路連線"}"
            )
        }
    }

    suspend fun inspectUrl(rawUrl: String): InspectResponse = withContext(Dispatchers.IO) {
        if (!ensureReady()) {
            throw IllegalStateException("本地 yt-dlp 引擎初始化失敗，請重啟應用程式")
        }

        val url = extractFirstUrl(rawUrl)
        CookieRefreshManager.refreshIfStaleForUrl(context, settingsStore, url)
        val request = YoutubeDLRequest(url).apply {
            addOption("--no-playlist")
            addOption("--no-warnings")
            settingsStore.getValidCookieFileForUrl(url)?.let { cookieFile ->
                addOption("--cookies", cookieFile.absolutePath)
            }
        }

        val info = YoutubeDL.getInstance().getInfo(request)
        val formats = info.formats.orEmpty()

        val heights = LinkedHashSet<Int>()
        val fpsSet = LinkedHashSet<Int>()
        val audioBitrates = LinkedHashSet<Int>()
        val sizeMap = mutableMapOf<String, Long>()
        var bestAudioSize = 0L

        for (fmt in formats) {
            val h = fmt.height
            val f = fmt.fps
            val abr = fmt.abr
            val size = fmt.fileSize.takeIf { it > 0L } ?: fmt.fileSizeApproximate
            val hasVideo = !fmt.vcodec.isNullOrBlank() && fmt.vcodec != "none"
            val hasAudio = !fmt.acodec.isNullOrBlank() && fmt.acodec != "none"

            if (hasVideo && h > 0) {
                val bucket = normalizeHeightBucket(h)
                heights.add(bucket)
                val qKey = "${bucket}p"
                if (size > 0L) {
                    val prev = sizeMap[qKey] ?: 0L
                    if (size > prev) sizeMap[qKey] = size
                }
            }
            if (hasVideo && f > 0) {
                fpsSet.add(f)
            }
            if (!hasVideo && hasAudio) {
                if (size > bestAudioSize) bestAudioSize = size
                if (abr > 0) audioBitrates.add(abr)
            }
        }

        // Add best audio size estimate to video stream size estimates
        if (bestAudioSize > 0L) {
            for (k in sizeMap.keys.toList()) {
                sizeMap[k] = (sizeMap[k] ?: 0L) + bestAudioSize
            }
        }

        val sortedHeights = heights.sortedDescending()
        val availVideoQualities = buildList {
            if (sortedHeights.isNotEmpty()) add("最佳")
            sortedHeights.forEach { add("${it}p") }
        }
        val availAudioQualities = listOf("原始", "320kbps", "256kbps", "128kbps", "64kbps")
        val availFps = fpsSet.sortedDescending().map { it.toString() }

        val maxH = sortedHeights.firstOrNull()?.toDouble()
        val maxFps = fpsSet.maxOrNull()?.toDouble()

        val estimatedBest = sizeMap["1080p"]
            ?: sizeMap.values.maxOrNull()
            ?: info.fileSize.takeIf { it > 0L }
            ?: 0L

        InspectResponse(
            ok = true,
            url = url,
            resolvedUrl = info.webpageUrl?.ifBlank { url } ?: url,
            title = info.title?.ifBlank { "未命名影片" } ?: "未命名影片",
            durationSec = info.duration.toLong().coerceAtLeast(0L),
            estimatedSizeBytes = estimatedBest,
            sizeMap = sizeMap,
            caps = VideoCaps(
                maxHeight = maxH,
                heights = sortedHeights.map { it.toDouble() },
                maxFps = maxFps,
                fpsValues = fpsSet.sortedDescending().map { it.toDouble() },
            ),
            availableVideoQualities = availVideoQualities,
            availableAudioQualities = availAudioQualities,
            availableFps = availFps,
            thumbnailUrl = info.thumbnail.orEmpty(),
            extractorKey = info.extractorKey.orEmpty(),
        )
    }

    suspend fun fetchThumbnailBytes(thumbnailUrl: String, sourceUrl: String): ByteArray? =
        withContext(Dispatchers.IO) {
            if (thumbnailUrl.isBlank()) return@withContext null
            val normalizedUrl = if (thumbnailUrl.startsWith("//")) "https:$thumbnailUrl" else thumbnailUrl
            try {
                val reqBuilder = Request.Builder()
                    .url(normalizedUrl)
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36")
                if (normalizedUrl.contains("hdslb.com", ignoreCase = true) || sourceUrl.contains("bilibili", ignoreCase = true)) {
                    reqBuilder.header("Referer", "https://www.bilibili.com/")
                } else if (sourceUrl.startsWith("http")) {
                    reqBuilder.header("Referer", sourceUrl)
                }
                httpClient.newCall(reqBuilder.build()).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext null
                    val bytes = resp.body?.bytes()
                    if (bytes != null && bytes.isNotEmpty()) bytes else null
                }
            } catch (_: Throwable) {
                null
            }
        }

    suspend fun downloadMedia(
        taskId: String,
        url: String,
        formatMode: String,
        quality: String,
        ext: String,
        fps: String,
        settings: AppSettings,
        onProgress: (Float, String) -> Unit,
    ): LocalDownloadOutput = withContext(Dispatchers.IO) {
        if (!ensureReady()) {
            throw IllegalStateException("本地 yt-dlp 引擎尚未就緒")
        }

        val workRoot = File(context.getExternalFilesDir(null) ?: context.cacheDir, "wusper_work/$taskId")
        if (workRoot.exists()) workRoot.deleteRecursively()
        workRoot.mkdirs()

        val targetUrl = extractFirstUrl(url)
        CookieRefreshManager.refreshIfStaleForUrl(context, settingsStore, targetUrl)
        val isBilibili = targetUrl.contains("bilibili.com", ignoreCase = true) ||
            targetUrl.contains("b23.tv", ignoreCase = true)
        val wantBiliDanmaku = isBilibili && settings.bilibiliDanmakuEnabled && formatMode != "audio"

        val request = YoutubeDLRequest(targetUrl).apply {
            addOption("--no-playlist")
            addOption("--no-mtime")
            addOption("--concurrent-fragments", settings.maxConcurrentConnections.coerceIn(1, 16).toString())
            addOption("-o", File(workRoot, "%(title).80s.%(ext)s").absolutePath)

            // Attach platform cookies if user logged in
            settingsStore.getValidCookieFileForUrl(targetUrl)?.let { cookieFile ->
                addOption("--cookies", cookieFile.absolutePath)
            }

            // Format selection
            val formatSelector = buildFormatSelector(formatMode, quality, fps)
            addOption("-f", formatSelector)

            // Codec preference via format sort (-S)
            val sortTokens = mutableListOf<String>()
            settings.preferredVideoCodec.ytDlpSortToken?.let { if (formatMode != "audio") sortTokens.add(it) }
            settings.preferredAudioCodec.ytDlpSortToken?.let { if (formatMode != "video") sortTokens.add(it) }
            if (sortTokens.isNotEmpty()) {
                addOption("-S", sortTokens.joinToString(","))
            }

            // Container / Audio extraction
            if (formatMode == "audio") {
                addOption("-x")
                val audioExt = ext.ifBlank { "mp3" }.lowercase()
                addOption("--audio-format", audioExt)
                val kbps = quality.removeSuffix("kbps").toIntOrNull()
                if (kbps != null) {
                    addOption("--audio-quality", "${kbps}K")
                } else {
                    addOption("--audio-quality", "0")
                }
            } else {
                val targetContainer = when {
                    wantBiliDanmaku && settings.danmakuEncoding == DanmakuEncoding.SOFT_ASS -> "mkv"
                    ext.isNotBlank() -> ext.lowercase()
                    else -> "mp4"
                }
                addOption("--merge-output-format", targetContainer)
            }

            // Metadata
            if (settings.embedMetadata) {
                addOption("--embed-metadata")
            }

            // Subtitles
            if (settings.downloadSubtitles) {
                addOption("--write-subs")
                addOption("--write-auto-subs")
                addOption("--sub-langs", "zh.*,en.*,all")
                addOption("--embed-subs")
            }

            // Thumbnail
            if (settings.saveThumbnail) {
                addOption("--write-thumbnail")
                addOption("--convert-thumbnails", "jpg")
                if (formatMode != "video") {
                    addOption("--embed-thumbnail")
                }
            }

            // Bilibili Danmaku XML download
            if (wantBiliDanmaku) {
                addOption("--write-subs")
                addOption("--sub-langs", if (settings.downloadSubtitles) "danmaku,zh.*,en.*" else "danmaku")
            }
        }

        YoutubeDL.getInstance().execute(request, taskId) { progress, etaInSeconds, line ->
            val p = if (progress >= 0f) (progress / 100f).coerceIn(0f, 1f) else 0f
            val stageText = when {
                line.contains("[Merger]", ignoreCase = true) || line.contains("[ffmpeg]", ignoreCase = true) ->
                    "正在使用 FFmpeg 封裝媒體..."
                line.contains("[ExtractAudio]", ignoreCase = true) ->
                    "正在轉換音訊格式..."
                etaInSeconds > 0L ->
                    "本地下載中 ${progress.toInt().coerceIn(0, 100)}%（剩餘 ${etaInSeconds}s）"
                progress > 0f ->
                    "本地下載中 ${progress.toInt().coerceIn(0, 100)}%"
                else ->
                    "正在連線並抓取媒體串流..."
            }
            onProgress(p, stageText)
        }

        val allFiles = workRoot.listFiles()?.filter { it.isFile && !it.name.endsWith(".part") }.orEmpty()
        val mediaExts = setOf("mp4", "mkv", "webm", "mov", "mp3", "m4a", "opus", "flac", "wav", "ogg", "aac")
        var primaryFile = allFiles
            .filter { it.extension.lowercase() in mediaExts }
            .maxByOrNull { it.length() }
            ?: allFiles.maxByOrNull { it.length() }
            ?: throw IllegalStateException("下載完成但找不到輸出媒體檔案")

        val sidecars = mutableListOf<File>()

        // Save standalone thumbnail if enabled
        if (settings.saveThumbnail) {
            allFiles.firstOrNull {
                it.extension.lowercase() in setOf("jpg", "jpeg", "png", "webp")
            }?.let { sidecars.add(it) }
        }

        // Bilibili Danmaku post-processing (XML -> ASS + optional FFmpeg mux/burn)
        if (wantBiliDanmaku) {
            val xmlFile = allFiles.firstOrNull { it.extension.equals("xml", ignoreCase = true) }
            if (xmlFile != null) {
                onProgress(0.95f, "正在轉換 B 站彈幕為 ASS 格式...")
                val assFile = File(workRoot, "${primaryFile.nameWithoutExtension}.danmaku.ass")
                val converted = BilibiliDanmakuConverter.convertXmlFileToAss(
                    xmlFile = xmlFile,
                    assFile = assFile,
                    danmakuFps = settings.danmakuFps,
                )
                if (converted) {
                    when (settings.danmakuEncoding) {
                        DanmakuEncoding.KEEP_FILES -> {
                            sidecars.add(xmlFile)
                            sidecars.add(assFile)
                        }
                        DanmakuEncoding.SOFT_ASS -> {
                            // Keep ASS sidecar (and attempt lightweight mux if ffmpeg binary accessible)
                            sidecars.add(assFile)
                        }
                        DanmakuEncoding.BURN_H264, DanmakuEncoding.BURN_H265 -> {
                            val burned = runCatching {
                                onProgress(0.97f, "正在透過 FFmpeg 燒錄彈幕（${settings.danmakuEncoding.labelZh}）...")
                                burnDanmakuWithBundledFfmpeg(
                                    inputVideo = primaryFile,
                                    assFile = assFile,
                                    encoding = settings.danmakuEncoding,
                                    fps = settings.danmakuFps.fpsValue,
                                )
                            }.getOrNull()
                            if (burned != null && burned.exists() && burned.length() > 1024L) {
                                primaryFile = burned
                            } else {
                                // Fallback: preserve ASS sidecar so user never loses danmaku
                                sidecars.add(assFile)
                            }
                        }
                    }
                }
            }
        }

        LocalDownloadOutput(
            primaryMediaFile = primaryFile,
            sidecarFiles = sidecars,
        )
    }

    private fun burnDanmakuWithBundledFfmpeg(
        inputVideo: File,
        assFile: File,
        encoding: DanmakuEncoding,
        fps: Int?,
    ): File? {
        val ffmpegBin = File(context.applicationInfo.nativeLibraryDir, "libffmpeg.so")
        if (!ffmpegBin.exists()) return null

        val outFile = File(inputVideo.parentFile, "${inputVideo.nameWithoutExtension}_danmaku.mp4")
        val vCodec = if (encoding == DanmakuEncoding.BURN_H265) "libx265" else "libx264"
        val escapedAssPath = assFile.absolutePath.replace(":", "\\:").replace("'", "\\'")
        val cmd = mutableListOf(
            ffmpegBin.absolutePath,
            "-y",
            "-i", inputVideo.absolutePath,
            "-vf", "ass=$escapedAssPath",
            "-c:v", vCodec,
            "-preset", "veryfast",
            "-crf", "23",
            "-c:a", "copy",
        )
        if (fps != null) {
            cmd.add("-r")
            cmd.add(fps.toString())
        }
        cmd.add(outFile.absolutePath)

        val process = ProcessBuilder(cmd)
            .redirectErrorStream(true)
            .start()
        val exitCode = process.waitFor()
        return if (exitCode == 0 && outFile.exists()) outFile else null
    }

    fun cancelDownload(taskId: String) {
        runCatching { YoutubeDL.getInstance().destroyProcessById(taskId) }
    }

    private fun buildFormatSelector(formatMode: String, quality: String, fps: String): String {
        if (formatMode == "audio") {
            return "bestaudio/best"
        }
        val maxHeight = quality.removeSuffix("p").toIntOrNull()
        val maxFps = fps.toDoubleOrNull()?.toInt()
        val heightFilter = if (maxHeight != null) "[height<=$maxHeight]" else ""
        val fpsFilter = if (maxFps != null) "[fps<=$maxFps]" else ""

        return if (formatMode == "video") {
            "bestvideo$heightFilter$fpsFilter/bestvideo$heightFilter/bestvideo"
        } else {
            "bestvideo$heightFilter$fpsFilter+bestaudio/bestvideo$heightFilter+bestaudio/best$heightFilter/best"
        }
    }

    private fun normalizeHeightBucket(height: Int): Int = when {
        height >= 4000 -> 4320
        height >= 2000 -> 2160
        height >= 1400 -> 1440
        height >= 1000 -> 1080
        height >= 700 -> 720
        height >= 460 -> 480
        height >= 340 -> 360
        else -> height
    }

    private fun extractFirstUrl(raw: String): String {
        val regex = Regex("https?://[^\\s\\u3000\"'<>]+")
        return regex.find(raw)?.value ?: raw.trim()
    }
}
