package com.wusper.downloader.u.ui.liquidglass

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wusper.downloader.u.model.AppSettings
import com.wusper.downloader.u.model.AudioCodecPref
import com.wusper.downloader.u.model.CustomThemeColors
import com.wusper.downloader.u.model.DanmakuEncoding
import com.wusper.downloader.u.model.DanmakuFps
import com.wusper.downloader.u.model.LoginPlatform
import com.wusper.downloader.u.model.ThemePreference
import com.wusper.downloader.u.model.UiDesignStyle
import com.wusper.downloader.u.model.VideoCodecPref
import com.wusper.downloader.u.model.YtDlpChannelPref
import com.wusper.downloader.u.ui.components.PlatformBrandLogo
import com.wusper.downloader.u.ui.theme.GaiEnergySpectrum
import com.wusper.downloader.u.ui.theme.GaiTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private enum class LgColorSlot(val labelZh: String) {
    BG_APP("背景畫布"),
    BG_SIDEBAR("側邊選單"),
    BG_SURFACE("卡片表面"),
    BG_INPUT("輸入框底色"),
    BG_PANEL("浮窗面板"),
    ACCENT_BLUE("主題強調色"),
    INK_PRIMARY("主要文字"),
    INK_SECONDARY("次要文字"),
    HALO_PRIMARY("光暈主色"),
}

private val LgQuickSwatches = listOf(
    Color(0xFFEAF2FA), Color(0xFFF8FAFC), Color(0xFFFFFFFF), Color(0xFF060A14),
    Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF0EA5E9), Color(0xFF38BDF8),
    Color(0xFF34D399), Color(0xFFF59E0B), Color(0xFFEF4444), Color(0xFFF472B6),
    Color(0xFF818CF8), Color(0xFF6366F1), Color(0xFF192967), Color(0xFF0D9488),
)

@Composable
fun LiquidGlassSettingsScreen(
    settings: AppSettings,
    isUpdatingYtDlp: Boolean,
    isRefreshingCookies: Boolean,
    ytDlpStatusMessage: String,
    isTablet: Boolean,
    onOpenPlatformLogin: (LoginPlatform) -> Unit,
    onRefreshAllCookies: () -> Unit,
    onManualUpdateYtDlp: () -> Unit,
    onToggleAutoUpdateYtDlp: (Boolean) -> Unit,
    onSelectYtDlpChannel: (YtDlpChannelPref) -> Unit,
    onSelectUiDesignStyle: (UiDesignStyle) -> Unit,
    onSelectThemePreference: (ThemePreference) -> Unit,
    onUpdateCustomColors: (isDark: Boolean, (CustomThemeColors) -> CustomThemeColors) -> Unit,
    onResetAllColors: () -> Unit,
    onPickSaveDirectory: () -> Unit,
    onResetSaveDirectory: () -> Unit,
    onSelectVideoCodec: (VideoCodecPref) -> Unit,
    onSelectAudioCodec: (AudioCodecPref) -> Unit,
    onChangeMaxConnections: (Int) -> Unit,
    onToggleDownloadSubtitles: (Boolean) -> Unit,
    onToggleSaveThumbnail: (Boolean) -> Unit,
    onToggleEmbedMetadata: (Boolean) -> Unit,
    onToggleBilibiliDanmaku: (Boolean) -> Unit,
    onSelectDanmakuFps: (DanmakuFps) -> Unit,
    onSelectDanmakuEncoding: (DanmakuEncoding) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = LiquidGlassTheme.palette
    val typo = LiquidGlassTheme.typography
    val gaiColors = GaiTheme.colors
    var editingSlot by remember { mutableStateOf<LgColorSlot?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isTablet) 760.dp else 640.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ───────────────────────────────────────────────────────────────
            // 1. 登入
            // ───────────────────────────────────────────────────────────────
            LgSectionCard(
                title = "登入",
                subtitle = "點擊平台圖示登入；已登入 Cookie 每小時及每次下載前自動保活",
                icon = Icons.Rounded.AccountCircle,
            ) {
                val rows = LoginPlatform.entries.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            rowItems.forEach { platform ->
                                val loggedIn = settings.platformLogins[platform.id]?.loggedIn == true
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .liquidGlassSurface(
                                            cornerRadius = 20.dp,
                                            material = if (loggedIn) GlassMaterial.Success else GlassMaterial.Clear,
                                        )
                                        .clickable { onOpenPlatformLogin(platform) }
                                        .padding(vertical = 14.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    PlatformBrandLogo(platform = platform, size = 34.dp)
                                    BasicText(
                                        text = platform.displayName,
                                        style = typo.label.copy(color = p.inkPrimary),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    BasicText(
                                        text = if (loggedIn) "已登入" else "未登入",
                                        style = typo.caption.copy(
                                            color = if (loggedIn) p.ok else p.inkTertiary,
                                        ),
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    val loggedInCount = settings.platformLogins.values.count { it.loggedIn }
                    if (loggedInCount > 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            BasicText(
                                text = "已啟用 $loggedInCount 個平台自動保活",
                                style = typo.caption.copy(color = p.inkSecondary),
                            )
                            GlassButton(
                                label = if (isRefreshingCookies) "刷新中..." else "立即刷新",
                                icon = if (isRefreshingCookies) null else Icons.Rounded.Refresh,
                                material = GlassMaterial.Clear,
                                height = 36.dp,
                                enabled = !isRefreshingCookies,
                                onClick = onRefreshAllCookies,
                            )
                        }
                    }
                }
            }

            // ───────────────────────────────────────────────────────────────
            // 2. 內核更新
            // ───────────────────────────────────────────────────────────────
            LgSectionCard(
                title = "內核更新",
                subtitle = "本機 yt-dlp 引擎版本與每小時自動檢查",
                icon = Icons.Rounded.SystemUpdate,
            ) {
                val lastCheckText = remember(settings.lastYtDlpCheckMs) {
                    if (settings.lastYtDlpCheckMs <= 0L) "尚未檢查"
                    else SimpleDateFormat("MM/dd HH:mm", Locale.getDefault()).format(Date(settings.lastYtDlpCheckMs))
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(cornerRadius = 18.dp, material = GlassMaterial.Clear)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        BasicText(
                            text = "yt-dlp ${settings.ytDlpVersion.ifBlank { "載入中..." }}",
                            style = typo.button.copy(color = p.inkPrimary),
                        )
                        BasicText(
                            text = ytDlpStatusMessage.ifBlank { "上次檢查：$lastCheckText" },
                            style = typo.caption.copy(color = p.inkSecondary),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    if (isUpdatingYtDlp) {
                        Box(
                            modifier = Modifier
                                .height(38.dp)
                                .liquidGlassSurface(cornerRadius = 999.dp, material = GlassMaterial.Tinted)
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = p.onAccent,
                            )
                        }
                    } else {
                        GlassButton(
                            label = "手動更新",
                            icon = Icons.Rounded.SystemUpdate,
                            material = GlassMaterial.Tinted,
                            height = 38.dp,
                            onClick = onManualUpdateYtDlp,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LgToggleRow(
                    title = "每小時自動檢查並更新 yt-dlp",
                    description = "背景每隔 1 小時自動檢查新版本並靜默升級",
                    checked = settings.autoUpdateYtDlp,
                    onCheckedChange = onToggleAutoUpdateYtDlp,
                )

                Spacer(modifier = Modifier.height(12.dp))

                BasicText(
                    text = "更新頻道",
                    style = typo.label.copy(color = p.inkSecondary),
                )
                Spacer(modifier = Modifier.height(8.dp))
                val channelItems = remember {
                    YtDlpChannelPref.entries.map { GlassTabItem(label = it.labelZh) }
                }
                GlassTabs(
                    items = channelItems,
                    selectedIndex = YtDlpChannelPref.entries.indexOf(settings.ytDlpChannel).coerceAtLeast(0),
                    onSelect = { idx -> onSelectYtDlpChannel(YtDlpChannelPref.entries[idx]) },
                    height = 42.dp,
                )
            }

            // ───────────────────────────────────────────────────────────────
            // 3. 主題（含介面設計切換：原設計 / 新設計）
            // ───────────────────────────────────────────────────────────────
            LgSectionCard(
                title = "主題",
                subtitle = "切換原設計／Liquid Glass 新設計、明暗模式與自定義配色",
                icon = Icons.Rounded.Palette,
            ) {
                // Design Style Switcher (Original vs Liquid Glass)
                BasicText(
                    text = "介面設計風格",
                    style = typo.label.copy(color = p.inkSecondary),
                )
                Spacer(modifier = Modifier.height(8.dp))
                val designTabItems = remember {
                    listOf(
                        GlassTabItem(label = UiDesignStyle.ORIGINAL.labelZh, icon = Icons.Rounded.Layers),
                        GlassTabItem(label = "新設計 · Liquid Glass", icon = Icons.Rounded.AutoAwesome),
                    )
                }
                GlassTabs(
                    items = designTabItems,
                    selectedIndex = if (settings.uiDesignStyle == UiDesignStyle.LIQUID_GLASS) 1 else 0,
                    onSelect = { idx ->
                        val next = if (idx == 1) UiDesignStyle.LIQUID_GLASS else UiDesignStyle.ORIGINAL
                        onSelectUiDesignStyle(next)
                    },
                    height = 46.dp,
                    tintedLens = true,
                )
                Spacer(modifier = Modifier.height(6.dp))
                BasicText(
                    text = settings.uiDesignStyle.descZh,
                    style = typo.caption.copy(color = p.inkSecondary),
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Light / Dark / System Switcher
                BasicText(
                    text = "外觀模式",
                    style = typo.label.copy(color = p.inkSecondary),
                )
                Spacer(modifier = Modifier.height(8.dp))
                val themeTabs = remember {
                    ThemePreference.entries.map { pref ->
                        val ic = when (pref) {
                            ThemePreference.LIGHT -> Icons.Rounded.LightMode
                            ThemePreference.DARK -> Icons.Rounded.DarkMode
                            ThemePreference.SYSTEM -> Icons.Rounded.BrightnessAuto
                        }
                        GlassTabItem(label = pref.labelZh, icon = ic)
                    }
                }
                GlassTabs(
                    items = themeTabs,
                    selectedIndex = ThemePreference.entries.indexOf(settings.themePreference).coerceAtLeast(0),
                    onSelect = { idx -> onSelectThemePreference(ThemePreference.entries[idx]) },
                    height = 44.dp,
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    BasicText(
                        text = "自定義配色（目前：${if (p.isDark) "黑暗" else "明亮"}模式）",
                        style = typo.label.copy(color = p.inkSecondary),
                    )
                    GlassButton(
                        label = "重設配色",
                        icon = Icons.Rounded.RestartAlt,
                        material = GlassMaterial.Clear,
                        height = 34.dp,
                        onClick = onResetAllColors,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                val slotRows = LgColorSlot.entries.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    slotRows.forEach { rowSlots ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowSlots.forEach { slot ->
                                val resolved = resolveLgSlotColor(slot, gaiColors, p, GaiTheme.customHaloTint)
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .liquidGlassSurface(cornerRadius = 16.dp, material = GlassMaterial.Clear)
                                        .clickable { editingSlot = slot }
                                        .padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(resolved)
                                            .border(1.2.dp, p.glassRimBright, CircleShape),
                                    )
                                    BasicText(
                                        text = slot.labelZh,
                                        style = typo.caption.copy(color = p.inkPrimary),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ───────────────────────────────────────────────────────────────
            // 4. 預設儲存位置
            // ───────────────────────────────────────────────────────────────
            LgSectionCard(
                title = "預設儲存位置",
                subtitle = "手動指定下載完成後的檔案存放資料夾",
                icon = Icons.Rounded.FolderOpen,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(cornerRadius = 18.dp, material = GlassMaterial.Clear)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BasicText(
                        text = settings.customSaveDisplayPath,
                        style = typo.mono.copy(color = p.inkPrimary),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassButton(
                            label = "選擇資料夾",
                            icon = Icons.Rounded.FolderOpen,
                            material = GlassMaterial.Tinted,
                            height = 40.dp,
                            onClick = onPickSaveDirectory,
                        )
                        if (settings.customSaveTreeUri.isNotBlank()) {
                            GlassButton(
                                label = "恢復預設",
                                icon = Icons.Rounded.RestartAlt,
                                material = GlassMaterial.Clear,
                                height = 40.dp,
                                onClick = onResetSaveDirectory,
                            )
                        }
                    }
                }
            }

            // ───────────────────────────────────────────────────────────────
            // 5. 下載設定
            // ───────────────────────────────────────────────────────────────
            LgSectionCard(
                title = "下載設定",
                subtitle = "編碼偏好、並發連線、字幕、封面與 B 站彈幕控制",
                icon = Icons.Rounded.Tune,
            ) {
                BasicText(
                    text = "影片編碼喜好",
                    style = typo.label.copy(color = p.inkSecondary),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    VideoCodecPref.entries.forEach { codec ->
                        GlassButton(
                            label = codec.labelZh,
                            material = if (settings.preferredVideoCodec == codec) GlassMaterial.Tinted else GlassMaterial.Clear,
                            height = 36.dp,
                            onClick = { onSelectVideoCodec(codec) },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                BasicText(
                    text = "音訊編碼喜好",
                    style = typo.label.copy(color = p.inkSecondary),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AudioCodecPref.entries.forEach { codec ->
                        GlassButton(
                            label = codec.labelZh,
                            material = if (settings.preferredAudioCodec == codec) GlassMaterial.Tinted else GlassMaterial.Clear,
                            height = 36.dp,
                            onClick = { onSelectAudioCodec(codec) },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        BasicText(
                            text = "最大同時連線數",
                            style = typo.button.copy(color = p.inkPrimary),
                        )
                        BasicText(
                            text = "分片並發下載數（過高可能觸發平台限流）",
                            style = typo.caption.copy(color = p.inkSecondary),
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GlassIconButton(
                            icon = Icons.Rounded.Remove,
                            contentDescription = "減少連線數",
                            size = 32.dp,
                            iconSize = 16.dp,
                            onClick = { onChangeMaxConnections(settings.maxConcurrentConnections - 1) },
                        )
                        BasicText(
                            text = "${settings.maxConcurrentConnections}",
                            style = typo.section.copy(color = p.accent),
                            modifier = Modifier.widthIn(min = 24.dp),
                        )
                        GlassIconButton(
                            icon = Icons.Rounded.Add,
                            contentDescription = "增加連線數",
                            size = 32.dp,
                            iconSize = 16.dp,
                            onClick = { onChangeMaxConnections(settings.maxConcurrentConnections + 1) },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                GlassSlider(
                    value = settings.maxConcurrentConnections.toFloat(),
                    onValueChange = { onChangeMaxConnections(it.roundToInt()) },
                    valueRange = 1f..16f,
                )

                Spacer(modifier = Modifier.height(10.dp))

                LgToggleRow(
                    title = "一併下載字幕",
                    description = "自動抓取可用字幕（優先中／英文）並內嵌至影片",
                    checked = settings.downloadSubtitles,
                    onCheckedChange = onToggleDownloadSubtitles,
                )
                Spacer(modifier = Modifier.height(10.dp))
                LgToggleRow(
                    title = "一併儲存封面",
                    description = "將影片封面寫入媒體標籤並獨立保存 JPG 封面圖檔",
                    checked = settings.saveThumbnail,
                    onCheckedChange = onToggleSaveThumbnail,
                )
                Spacer(modifier = Modifier.height(10.dp))
                LgToggleRow(
                    title = "嵌入媒體元數據",
                    description = "保留影片標題、作者與發佈資訊於檔案中",
                    checked = settings.embedMetadata,
                    onCheckedChange = onToggleEmbedMetadata,
                )

                Spacer(modifier = Modifier.height(10.dp))

                LgToggleRow(
                    title = "（B站）影片包含彈幕",
                    description = "下載 Bilibili 影片時自動抓取彈幕並展開進階設定",
                    checked = settings.bilibiliDanmakuEnabled,
                    onCheckedChange = onToggleBilibiliDanmaku,
                )

                AnimatedVisibility(
                    visible = settings.bilibiliDanmakuEnabled,
                    enter = fadeIn(tween(260)) + expandVertically(tween(300)),
                    exit = fadeOut(tween(200)) + shrinkVertically(tween(240)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .liquidGlassSurface(cornerRadius = 18.dp, material = GlassMaterial.Clear)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        BasicText(
                            text = "彈幕幀數設定",
                            style = typo.label.copy(color = p.inkPrimary),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            DanmakuFps.entries.forEach { fps ->
                                GlassButton(
                                    label = fps.labelZh,
                                    material = if (settings.danmakuFps == fps) GlassMaterial.Tinted else GlassMaterial.Clear,
                                    height = 36.dp,
                                    onClick = { onSelectDanmakuFps(fps) },
                                )
                            }
                        }

                        BasicText(
                            text = "彈幕編碼設定",
                            style = typo.label.copy(color = p.inkPrimary),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            DanmakuEncoding.entries.forEach { enc ->
                                val selected = settings.danmakuEncoding == enc
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .liquidGlassSurface(
                                            cornerRadius = 16.dp,
                                            material = if (selected) GlassMaterial.Tinted else GlassMaterial.Clear,
                                        )
                                        .clickable { onSelectDanmakuEncoding(enc) }
                                        .padding(horizontal = 14.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        BasicText(
                                            text = enc.labelZh,
                                            style = typo.button.copy(
                                                color = if (selected) p.onAccent else p.inkPrimary,
                                            ),
                                        )
                                        BasicText(
                                            text = enc.descZh,
                                            style = typo.caption.copy(
                                                color = if (selected) p.onAccent.copy(alpha = 0.85f) else p.inkSecondary,
                                            ),
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "已選擇",
                                            tint = p.onAccent,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }

        // Liquid Glass Color Picker Dialog
        val slot = editingSlot
        if (slot != null) {
            val initial = resolveLgSlotColor(slot, gaiColors, p, GaiTheme.customHaloTint)
            LiquidGlassColorPickerDialog(
                slotName = slot.labelZh,
                initialColor = initial,
                onDismiss = { editingSlot = null },
                onApply = { picked ->
                    val argbLong = picked.toArgb().toLong() and 0xFFFFFFFFL
                    onUpdateCustomColors(p.isDark) { cur ->
                        when (slot) {
                            LgColorSlot.BG_APP -> cur.copy(bgApp = argbLong)
                            LgColorSlot.BG_SIDEBAR -> cur.copy(bgSidebar = argbLong)
                            LgColorSlot.BG_SURFACE -> cur.copy(bgSurface = argbLong)
                            LgColorSlot.BG_INPUT -> cur.copy(bgInput = argbLong)
                            LgColorSlot.BG_PANEL -> cur.copy(bgPanel = argbLong)
                            LgColorSlot.ACCENT_BLUE -> cur.copy(accentBlue = argbLong)
                            LgColorSlot.INK_PRIMARY -> cur.copy(inkPrimary = argbLong)
                            LgColorSlot.INK_SECONDARY -> cur.copy(inkSecondary = argbLong)
                            LgColorSlot.HALO_PRIMARY -> cur.copy(haloPrimary = argbLong)
                        }
                    }
                    editingSlot = null
                },
            )
        }
    }
}

private fun resolveLgSlotColor(
    slot: LgColorSlot,
    gaiColors: com.wusper.downloader.u.ui.theme.GaiColorTokens,
    palette: LiquidGlassPalette,
    customHaloTint: Color?,
): Color = when (slot) {
    LgColorSlot.BG_APP -> palette.backdropBase
    LgColorSlot.BG_SIDEBAR -> gaiColors.bgSidebar
    LgColorSlot.BG_SURFACE -> gaiColors.bgSurface
    LgColorSlot.BG_INPUT -> gaiColors.bgInput
    LgColorSlot.BG_PANEL -> gaiColors.bgPanel
    LgColorSlot.ACCENT_BLUE -> palette.accent
    LgColorSlot.INK_PRIMARY -> palette.inkPrimary
    LgColorSlot.INK_SECONDARY -> palette.inkSecondary
    LgColorSlot.HALO_PRIMARY -> customHaloTint ?: palette.orbPrimary
}

@Composable
private fun LgSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    content: @Composable () -> Unit,
) {
    val p = LiquidGlassTheme.palette
    val typo = LiquidGlassTheme.typography

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 28.dp,
        material = GlassMaterial.Frosted,
        contentPadding = 18.dp,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .liquidGlassSurface(cornerRadius = 999.dp, material = GlassMaterial.Tinted),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = p.onAccent,
                    modifier = Modifier.size(19.dp),
                )
            }
            Column {
                BasicText(
                    text = title,
                    style = typo.title.copy(color = p.inkPrimary, fontSize = 18.sp),
                )
                BasicText(
                    text = subtitle,
                    style = typo.caption.copy(color = p.inkSecondary),
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        content()
    }
}

@Composable
private fun LgToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val p = LiquidGlassTheme.palette
    val typo = LiquidGlassTheme.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(cornerRadius = 18.dp, material = GlassMaterial.Clear)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            BasicText(
                text = title,
                style = typo.button.copy(color = p.inkPrimary),
            )
            BasicText(
                text = description,
                style = typo.caption.copy(color = p.inkSecondary),
            )
        }
        GlassSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun LiquidGlassColorPickerDialog(
    slotName: String,
    initialColor: Color,
    onDismiss: () -> Unit,
    onApply: (Color) -> Unit,
) {
    val p = LiquidGlassTheme.palette
    val typo = LiquidGlassTheme.typography

    var r by remember(initialColor) { mutableFloatStateOf(initialColor.red) }
    var g by remember(initialColor) { mutableFloatStateOf(initialColor.green) }
    var b by remember(initialColor) { mutableFloatStateOf(initialColor.blue) }

    val previewColor = Color(r, g, b, 1f)
    val hexString = remember(r, g, b) {
        String.format(
            Locale.US,
            "#%02X%02X%02X",
            (r * 255f).toInt().coerceIn(0, 255),
            (g * 255f).toInt().coerceIn(0, 255),
            (b * 255f).toInt().coerceIn(0, 255),
        )
    }
    var hexInput by remember(hexString) { mutableStateOf(hexString) }

    GlassDialogSurface(onDismiss = onDismiss) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .widthIn(max = 420.dp),
            cornerRadius = 30.dp,
            material = GlassMaterial.Elevated,
            contentPadding = 22.dp,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                BasicText(
                    text = "自訂「$slotName」",
                    style = typo.title.copy(color = p.inkPrimary),
                )
                GlassIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "關閉",
                    size = 34.dp,
                    iconSize = 17.dp,
                    onClick = onDismiss,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(previewColor)
                        .border(1.5.dp, p.glassRimBright, RoundedCornerShape(16.dp)),
                )
                BasicTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        hexInput = raw.uppercase().take(7)
                        val clean = hexInput.removePrefix("#")
                        if (clean.length == 6) {
                            clean.toLongOrNull(16)?.let { rgb ->
                                r = ((rgb shr 16) and 0xFF) / 255f
                                g = ((rgb shr 8) and 0xFF) / 255f
                                b = (rgb and 0xFF) / 255f
                            }
                        }
                    },
                    singleLine = true,
                    textStyle = typo.mono.copy(color = p.inkPrimary),
                    cursorBrush = SolidColor(p.accent),
                    modifier = Modifier
                        .weight(1f)
                        .liquidGlassSurface(cornerRadius = 16.dp, material = GlassMaterial.Clear)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LgQuickSwatches.chunked(8).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        row.forEach { swatch ->
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(1.2.dp, p.glassRimBright, CircleShape)
                                    .clickable {
                                        r = swatch.red
                                        g = swatch.green
                                        b = swatch.blue
                                    },
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LgChannelSliderRow("R", r, Color(0xFFEF4444)) { r = it }
            Spacer(modifier = Modifier.height(6.dp))
            LgChannelSliderRow("G", g, Color(0xFF10B981)) { g = it }
            Spacer(modifier = Modifier.height(6.dp))
            LgChannelSliderRow("B", b, Color(0xFF0EA5E9)) { b = it }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                GlassButton(
                    label = "套用配色",
                    icon = Icons.Rounded.Check,
                    material = GlassMaterial.Tinted,
                    onClick = { onApply(previewColor) },
                )
            }
        }
    }
}

@Composable
private fun LgChannelSliderRow(
    label: String,
    value: Float,
    tint: Color,
    onValueChange: (Float) -> Unit,
) {
    val p = LiquidGlassTheme.palette
    val typo = LiquidGlassTheme.typography
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BasicText(
            text = label,
            style = typo.label.copy(color = p.inkSecondary),
            modifier = Modifier.width(16.dp),
        )
        GlassSlider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..1f,
            accentColor = tint,
            modifier = Modifier.weight(1f),
        )
        BasicText(
            text = "${(value * 255f).toInt()}",
            style = typo.caption.copy(color = p.inkSecondary, textAlign = TextAlign.End),
            modifier = Modifier.width(28.dp),
        )
    }
}
