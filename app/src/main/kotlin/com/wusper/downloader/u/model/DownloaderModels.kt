package com.wusper.downloader.u.model

import kotlinx.serialization.Serializable
import java.util.Locale

@Serializable
data class OptionItem(
    val value: String = "",
    val labelZh: String = "",
    val labelEn: String = "",
    val hintZh: String = ""
)

@Serializable
data class PrefOptionItem(
    val key: String = "",
    val capKey: String = "",
    val labelZh: String = "",
    val labelEn: String = ""
)

@Serializable
data class OptionsResponse(
    val ok: Boolean = true,
    val formats: List<OptionItem> = emptyList(),
    val videoQualities: List<String> = emptyList(),
    val audioQualities: List<String> = emptyList(),
    val fpsOptions: List<OptionItem> = emptyList(),
    val videoExts: List<String> = emptyList(),
    val audioExts: List<String> = emptyList(),
    val audioPrefs: List<PrefOptionItem> = emptyList(),
    val hdrPrefs: List<PrefOptionItem> = emptyList()
) {
    companion object {
        fun fallback(): OptionsResponse = OptionsResponse(
            ok = true,
            formats = listOf(
                OptionItem("default", "完整下載", "Full video"),
                OptionItem("audio", "僅音頻", "Audio only"),
                OptionItem("video", "僅視頻", "Video only")
            ),
            videoQualities = listOf("最佳", "4320p", "2160p", "1440p", "1080p", "720p", "480p", "360p"),
            audioQualities = listOf("原始", "320kbps", "256kbps", "128kbps", "64kbps", "32kbps"),
            fpsOptions = listOf(
                OptionItem("auto", "幀數 自動", "Auto FPS"),
                OptionItem("24", "24 fps", "24 fps"),
                OptionItem("25", "25 fps", "25 fps"),
                OptionItem("29.97", "29.97 fps", "29.97 fps"),
                OptionItem("30", "30 fps", "30 fps"),
                OptionItem("50", "50 fps", "50 fps"),
                OptionItem("59.94", "59.94 fps", "59.94 fps"),
                OptionItem("60", "60 fps", "60 fps")
            ),
            videoExts = listOf("mp4", "mkv", "webm", "mov"),
            audioExts = listOf("mp3", "m4a", "opus", "flac", "wav"),
            audioPrefs = listOf(
                PrefOptionItem("lossless", "lossless", "無損", "Lossless")
            ),
            hdrPrefs = listOf(
                PrefOptionItem("hdr", "hdr", "HDR", "HDR")
            )
        )
    }
}

@Serializable
data class VideoCaps(
    val maxHeight: Double? = null,
    val heights: List<Double> = emptyList(),
    val maxFps: Double? = null,
    val fpsValues: List<Double> = emptyList()
)

@Serializable
data class InspectResponse(
    val ok: Boolean = false,
    val url: String = "",
    val resolvedUrl: String = "",
    val title: String = "",
    val durationSec: Long = 0L,
    val estimatedSizeBytes: Long = 0L,
    val sizeMap: Map<String, Long> = emptyMap(),
    val caps: VideoCaps? = null,
    val availableVideoQualities: List<String> = emptyList(),
    val availableAudioQualities: List<String> = emptyList(),
    val availableFps: List<String> = emptyList(),
    val thumbnailUrl: String = "",
    val extractorKey: String = "",
    val error: String = ""
) {
    fun durationDisplay(): String {
        if (durationSec <= 0L) return ""
        val hrs = durationSec / 3600
        val mins = (durationSec % 3600) / 60
        val secs = durationSec % 60
        return if (hrs > 0) String.format(Locale.US, "%d:%02d:%02d", hrs, mins, secs)
        else String.format(Locale.US, "%d:%02d", mins, secs)
    }

    fun formattedSizeFor(quality: String): String {
        val bytes = sizeMap[quality] ?: return ""
        return formatBytes(bytes)
    }

    fun estimatedSizeDisplay(): String = formatBytes(estimatedSizeBytes)
}

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return ""
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format(Locale.US, "%.2f GB", gb)
        mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
        kb >= 1.0 -> String.format(Locale.US, "%.0f KB", kb)
        else -> "$bytes B"
    }
}

@Serializable
data class LocalDownloadRecord(
    val id: String,
    val title: String,
    val sourceUrl: String,
    val format: String,
    val quality: String,
    val ext: String,
    val filename: String,
    val contentUri: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val completedAtMs: Long
)

data class ActiveDownloadTask(
    val taskId: String,
    val title: String,
    val sourceUrl: String,
    val format: String,
    val quality: String,
    val ext: String,
    val status: String = "pending",
    val progress: Float = 0f,
    val stage: String = "正在準備本地引擎...",
    val error: String? = null,
    val filename: String = "",
    val isSavingLocally: Boolean = false,
    val localSaveProgress: Float = 0f
)
