package com.wusper.downloader.u.engine

import com.wusper.downloader.u.model.DanmakuFps
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.File
import java.io.StringReader
import java.util.Locale

/**
 * Pure Kotlin converter transforming Bilibili XML danmaku into an ASS subtitle track,
 * respecting the user's preferred Danmaku FPS timing and preventing vertical overlap.
 */
object BilibiliDanmakuConverter {

    private data class DanmakuItem(
        val timeSec: Double,
        val mode: Int,
        val fontSize: Int,
        val colorRgb: Int,
        val text: String,
    )

    fun convertXmlFileToAss(
        xmlFile: File,
        assFile: File,
        danmakuFps: DanmakuFps,
        videoWidth: Int = 1920,
        videoHeight: Int = 1080,
    ): Boolean {
        if (!xmlFile.exists() || xmlFile.length() == 0L) return false
        val xmlContent = runCatching { xmlFile.readText(Charsets.UTF_8) }.getOrNull() ?: return false
        val items = parseXml(xmlContent)
        if (items.isEmpty()) return false

        val sorted = items.sortedBy { it.timeSec }
        val scrollDuration = when (danmakuFps) {
            DanmakuFps.FPS_60 -> 8.0
            DanmakuFps.FPS_30 -> 8.5
            DanmakuFps.FOLLOW_VIDEO -> 8.0
        }
        val fixedDuration = 4.5
        val laneCount = 18
        val laneHeight = (videoHeight * 0.80 / laneCount).toInt().coerceAtLeast(36)
        val scrollLaneEnd = DoubleArray(laneCount) { 0.0 }
        val topLaneEnd = DoubleArray(laneCount) { 0.0 }
        val bottomLaneEnd = DoubleArray(laneCount) { 0.0 }

        val sb = StringBuilder(sorted.size * 96 + 1024)
        sb.appendLine("[Script Info]")
        sb.appendLine("Title: Bilibili Danmaku")
        sb.appendLine("ScriptType: v4.00+")
        sb.appendLine("PlayResX: $videoWidth")
        sb.appendLine("PlayResY: $videoHeight")
        sb.appendLine("Timer: 100.0000")
        sb.appendLine("WrapStyle: 2")
        sb.appendLine("ScaledBorderAndShadow: yes")
        sb.appendLine()
        sb.appendLine("[V4+ Styles]")
        sb.appendLine("Format: Name, Fontname, Fontsize, PrimaryColour, SecondaryColour, OutlineColour, BackColour, Bold, Italic, Underline, StrikeOut, ScaleX, ScaleY, Spacing, Angle, BorderStyle, Outline, Shadow, Alignment, MarginL, MarginR, MarginV, Encoding")
        sb.appendLine("Style: Default,Noto Sans CJK TC,42,&H20FFFFFF,&H20FFFFFF,&H20000000,&H60000000,1,0,0,0,100,100,0,0,1,2.2,0.8,8,0,0,0,1")
        sb.appendLine()
        sb.appendLine("[Events]")
        sb.appendLine("Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text")

        for (item in sorted) {
            val cleanText = item.text
                .replace("\\", "\\\\")
                .replace("{", "\\{")
                .replace("}", "\\}")
                .replace("\r", " ")
                .replace("\n", "\\N")
                .trim()
            if (cleanText.isEmpty()) continue

            val bgrHex = rgbToAssBgr(item.colorRgb)
            val colorTag = if (item.colorRgb != 0xFFFFFF) "\\c&H$bgrHex&" else ""
            val startStr = formatAssTime(item.timeSec)

            when (item.mode) {
                5 -> { // Top fixed
                    val lane = findAvailableLane(topLaneEnd, item.timeSec)
                    topLaneEnd[lane] = item.timeSec + fixedDuration
                    val y = 24 + lane * laneHeight
                    val endStr = formatAssTime(item.timeSec + fixedDuration)
                    sb.appendLine("Dialogue: 1,$startStr,$endStr,Default,,0,0,0,,{\\an8\\pos(${videoWidth / 2},$y)$colorTag}$cleanText")
                }
                4 -> { // Bottom fixed
                    val lane = findAvailableLane(bottomLaneEnd, item.timeSec)
                    bottomLaneEnd[lane] = item.timeSec + fixedDuration
                    val y = videoHeight - 30 - lane * laneHeight
                    val endStr = formatAssTime(item.timeSec + fixedDuration)
                    sb.appendLine("Dialogue: 1,$startStr,$endStr,Default,,0,0,0,,{\\an2\\pos(${videoWidth / 2},$y)$colorTag}$cleanText")
                }
                else -> { // Scrolling right -> left
                    val lane = findAvailableLane(scrollLaneEnd, item.timeSec)
                    scrollLaneEnd[lane] = item.timeSec + 2.4
                    val y = 24 + lane * laneHeight
                    val textEstWidth = (cleanText.length * 42).coerceAtLeast(160)
                    val startX = videoWidth + textEstWidth / 2
                    val endX = -textEstWidth / 2
                    val endStr = formatAssTime(item.timeSec + scrollDuration)
                    sb.appendLine("Dialogue: 0,$startStr,$endStr,Default,,0,0,0,,{\\move($startX,$y,$endX,$y)$colorTag}$cleanText")
                }
            }
        }

        assFile.writeText(sb.toString(), Charsets.UTF_8)
        return true
    }

    private fun findAvailableLane(laneEnds: DoubleArray, now: Double): Int {
        for (i in laneEnds.indices) {
            if (laneEnds[i] <= now) return i
        }
        var minIdx = 0
        for (i in 1 until laneEnds.size) {
            if (laneEnds[i] < laneEnds[minIdx]) minIdx = i
        }
        return minIdx
    }

    private fun parseXml(xml: String): List<DanmakuItem> {
        val result = mutableListOf<DanmakuItem>()
        try {
            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(StringReader(xml))
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG && parser.name == "d") {
                    val pAttr = parser.getAttributeValue(null, "p")
                    val text = runCatching { parser.nextText() }.getOrDefault("")
                    if (!pAttr.isNullOrBlank() && text.isNotBlank()) {
                        val parts = pAttr.split(",")
                        if (parts.size >= 4) {
                            val timeSec = parts[0].toDoubleOrNull() ?: 0.0
                            val mode = parts[1].toIntOrNull() ?: 1
                            val fontSize = parts[2].toIntOrNull() ?: 25
                            val colorRgb = parts[3].toIntOrNull() ?: 0xFFFFFF
                            result.add(DanmakuItem(timeSec, mode, fontSize, colorRgb, text))
                        }
                    }
                }
                event = parser.next()
            }
        } catch (_: Throwable) {
            // Best-effort parse
        }
        return result
    }

    private fun rgbToAssBgr(rgb: Int): String {
        val r = (rgb shr 16) and 0xFF
        val g = (rgb shr 8) and 0xFF
        val b = rgb and 0xFF
        return String.format(Locale.US, "%02X%02X%02X", b, g, r)
    }

    private fun formatAssTime(seconds: Double): String {
        val clamped = seconds.coerceAtLeast(0.0)
        val totalCs = (clamped * 100.0).toLong()
        val cs = totalCs % 100
        val totalSec = totalCs / 100
        val s = totalSec % 60
        val totalMin = totalSec / 60
        val m = totalMin % 60
        val h = totalMin / 60
        return String.format(Locale.US, "%d:%02d:%02d.%02d", h, m, s, cs)
    }
}
