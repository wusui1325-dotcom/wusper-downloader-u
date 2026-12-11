package com.wusper.downloader.u.ui.components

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
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.wusper.downloader.u.ui.theme.GaiEnergySpectrum
import com.wusper.downloader.u.ui.theme.GaiMotion
import com.wusper.downloader.u.ui.theme.GaiRadii
import com.wusper.downloader.u.ui.theme.GaiTheme
import com.wusper.downloader.u.ui.theme.GaiThemeMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ColorSlot(val labelZh: String) {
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

private val QuickColorSwatches = listOf(
    Color(0xFFFAF6EE), Color(0xFFF3EFE6), Color(0xFFFFFFFF), Color(0xFF1B2120),
    Color(0xFF121619), Color(0xFF1F1F1F), Color(0xFF2B7FFF), Color(0xFF3CC8FF),
    Color(0xFF32D583), Color(0xFFFEC802), Color(0xFFFC4C4E), Color(0xFFFE649D),
    Color(0xFF8296FF), Color(0xFFDBF1FF), Color(0xFF192967), Color(0xFF0A4B78),
)

/**
 * Full-screen Settings page strictly ordered from top to bottom:
 * 1. 登入
 * 2. 內核更新
 * 3. 主題
 * 4. 預設儲存位置
 * 5. 下載設定
 */
@Composable
fun SettingsScreen(
    settings: AppSettings,
    isUpdatingYtDlp: Boolean,
    isRefreshingCookies: Boolean,
    ytDlpStatusMessage: String,
    isTablet: Boolean,
    onBack: () -> Unit,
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
) {
    val colors = GaiTheme.colors
    val typography = GaiTheme.typography
    val isDarkActive = GaiTheme.themeMode == GaiThemeMode.Dark
    val activeCustom = if (isDarkActive) settings.customDarkColors else settings.customLightColors

    var editingColorSlot by remember { mutableStateOf<ColorSlot?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgApp)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isTablet) 760.dp else 640.dp)
                .align(Alignment.TopCenter),
        ) {
            // Top Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(GaiRadii.PillShape)
                        .background(colors.bgSurface)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowBack,
                        contentDescription = "返回",
                        tint = colors.inkPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                BasicText(
                    text = "設定",
                    style = typography.heading1.copy(color = colors.inkPrimary, fontSize = 24.sp),
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // ───────────────────────────────────────────────────────────────
                // 1. 登入
                // ───────────────────────────────────────────────────────────────
                SettingsSectionCard(
                    title = "登入",
                    subtitle = "點擊圖示登入平台；已登入的 Cookie 會每小時及每次下載前自動保活刷新",
                    icon = Icons.Rounded.AccountCircle,
                ) {
                    val platforms = LoginPlatform.entries
                    val rows = platforms.chunked(3)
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
                                            .clip(GaiRadii.TrayItemShape)
                                            .background(colors.bgSurface)
                                            .border(
                                                width = 1.dp,
                                                color = if (loggedIn) colors.ok.copy(alpha = 0.45f) else colors.lineWhisper,
                                                shape = GaiRadii.TrayItemShape,
                                            )
                                            .clickable { onOpenPlatformLogin(platform) }
                                            .padding(vertical = 14.dp, horizontal = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        PlatformBrandLogo(platform = platform, size = 34.dp)
                                        BasicText(
                                            text = platform.displayName,
                                            style = typography.label.copy(color = colors.inkPrimary),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        BasicText(
                                            text = if (loggedIn) "已登入 · 自動刷新" else "未登入",
                                            style = typography.statCaption.copy(
                                                color = if (loggedIn) colors.ok else colors.inkTertiary
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }

                        val loggedInCount = settings.platformLogins.values.count { it.loggedIn }
                        if (loggedInCount > 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                BasicText(
                                    text = "已啟用 $loggedInCount 個平台自動刷新保活",
                                    style = typography.statCaption.copy(color = colors.inkSecondary),
                                )
                                Row(
                                    modifier = Modifier
                                        .height(34.dp)
                                        .clip(GaiRadii.PillShape)
                                        .background(colors.bgSurface)
                                        .clickable(enabled = !isRefreshingCookies, onClick = onRefreshAllCookies)
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    if (isRefreshingCookies) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            strokeWidth = 2.dp,
                                            color = colors.inkPrimary,
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = "立即刷新 Cookie",
                                            tint = colors.inkPrimary,
                                            modifier = Modifier.size(15.dp),
                                        )
                                    }
                                    BasicText(
                                        text = if (isRefreshingCookies) "刷新中" else "立即刷新",
                                        style = typography.statCaption.copy(color = colors.inkPrimary),
                                    )
                                }
                            }
                        }
                    }
                }

                // ───────────────────────────────────────────────────────────────
                // 2. 內核更新
                // ───────────────────────────────────────────────────────────────
                SettingsSectionCard(
                    title = "內核更新",
                    subtitle = "本機 yt-dlp 引擎版本與每小時自動檢查設定",
                    icon = Icons.Rounded.SystemUpdate,
                ) {
                    val lastCheckText = remember(settings.lastYtDlpCheckMs) {
                        if (settings.lastYtDlpCheckMs <= 0L) "尚未檢查"
                        else SimpleDateFormat("MM/dd HH:mm", Locale.getDefault()).format(Date(settings.lastYtDlpCheckMs))
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(GaiRadii.InputShape)
                            .background(colors.bgSurface)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            BasicText(
                                text = "yt-dlp 版本：${settings.ytDlpVersion.ifBlank { "載入中..." }}",
                                style = typography.button.copy(color = colors.inkPrimary),
                            )
                            BasicText(
                                text = ytDlpStatusMessage.ifBlank { "上次檢查：$lastCheckText" },
                                style = typography.statCaption.copy(color = colors.inkSecondary),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Row(
                            modifier = Modifier
                                .height(38.dp)
                                .clip(GaiRadii.PillShape)
                                .background(colors.accentBlue)
                                .clickable(enabled = !isUpdatingYtDlp, onClick = onManualUpdateYtDlp)
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (isUpdatingYtDlp) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = colors.inkOnAccent,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.SystemUpdate,
                                    contentDescription = "立即更新",
                                    tint = colors.inkOnAccent,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            BasicText(
                                text = if (isUpdatingYtDlp) "檢查中" else "手動更新",
                                style = typography.chip.copy(color = colors.inkOnAccent),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    SettingsToggleRow(
                        title = "每小時自動檢查並更新 yt-dlp",
                        description = "背景每隔 1 小時自動檢查新版本並靜默升級（預設開啟）",
                        checked = settings.autoUpdateYtDlp,
                        onCheckedChange = onToggleAutoUpdateYtDlp,
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    BasicText(
                        text = "更新頻道",
                        style = typography.label.copy(color = colors.inkSecondary),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        YtDlpChannelPref.entries.forEach { ch ->
                            SettingsChoicePill(
                                label = ch.labelZh,
                                selected = settings.ytDlpChannel == ch,
                                onClick = { onSelectYtDlpChannel(ch) },
                            )
                        }
                    }
                }

                // ───────────────────────────────────────────────────────────────
                // 3. 主題
                // ───────────────────────────────────────────────────────────────
                SettingsSectionCard(
                    title = "主題",
                    subtitle = "切換原設計／Liquid Glass 新設計、明暗模式與自定義介面配色",
                    icon = Icons.Rounded.Palette,
                ) {
                    BasicText(
                        text = "介面設計風格",
                        style = typography.label.copy(color = colors.inkSecondary),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        UiDesignStyle.entries.forEach { style ->
                            val selected = settings.uiDesignStyle == style
                            val styleIcon = when (style) {
                                UiDesignStyle.ORIGINAL -> Icons.Rounded.Layers
                                UiDesignStyle.LIQUID_GLASS -> Icons.Rounded.AutoAwesome
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(GaiRadii.PillShape)
                                    .background(if (selected) colors.accentBlue else colors.bgSurface)
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) Color.Transparent else colors.lineWhisper,
                                        shape = GaiRadii.PillShape,
                                    )
                                    .clickable { onSelectUiDesignStyle(style) }
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = styleIcon,
                                    contentDescription = style.labelZh,
                                    tint = if (selected) colors.inkOnAccent else colors.inkPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                BasicText(
                                    text = if (style == UiDesignStyle.LIQUID_GLASS) "新設計 · Glass" else style.labelZh,
                                    style = typography.chip.copy(
                                        color = if (selected) colors.inkOnAccent else colors.inkPrimary
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    BasicText(
                        text = settings.uiDesignStyle.descZh,
                        style = typography.statCaption.copy(color = colors.inkSecondary),
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    BasicText(
                        text = "外觀模式",
                        style = typography.label.copy(color = colors.inkSecondary),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ThemePreference.entries.forEach { pref ->
                            val selected = settings.themePreference == pref
                            val prefIcon = when (pref) {
                                ThemePreference.LIGHT -> Icons.Rounded.LightMode
                                ThemePreference.DARK -> Icons.Rounded.DarkMode
                                ThemePreference.SYSTEM -> Icons.Rounded.BrightnessAuto
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(GaiRadii.PillShape)
                                    .background(if (selected) colors.accentBlue else colors.bgSurface)
                                    .clickable { onSelectThemePreference(pref) },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = prefIcon,
                                    contentDescription = pref.labelZh,
                                    tint = if (selected) colors.inkOnAccent else colors.inkPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                BasicText(
                                    text = pref.labelZh,
                                    style = typography.chip.copy(
                                        color = if (selected) colors.inkOnAccent else colors.inkPrimary
                                    ),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        BasicText(
                            text = "自定義所有配色（目前：${if (isDarkActive) "黑暗" else "明亮"}模式）",
                            style = typography.label.copy(color = colors.inkSecondary),
                        )
                        Row(
                            modifier = Modifier
                                .height(32.dp)
                                .clip(GaiRadii.PillShape)
                                .background(colors.bgSurface)
                                .clickable(onClick = onResetAllColors)
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = "重設配色",
                                tint = colors.inkPrimary,
                                modifier = Modifier.size(15.dp),
                            )
                            BasicText(
                                text = "重設配色",
                                style = typography.statCaption.copy(color = colors.inkPrimary),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val slotRows = ColorSlot.entries.chunked(3)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        slotRows.forEach { rowSlots ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                rowSlots.forEach { slot ->
                                    val resolvedColor = resolveSlotColor(slot, colors, GaiTheme.customHaloTint)
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(GaiRadii.InputShape)
                                            .background(colors.bgSurface)
                                            .border(1.dp, colors.lineWhisper, GaiRadii.InputShape)
                                            .clickable { editingColorSlot = slot }
                                            .padding(horizontal = 10.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(resolvedColor)
                                                .border(1.dp, colors.outline, CircleShape),
                                        )
                                        BasicText(
                                            text = slot.labelZh,
                                            style = typography.statCaption.copy(color = colors.inkPrimary),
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
                SettingsSectionCard(
                    title = "預設儲存位置",
                    subtitle = "手動指定下載完成後的檔案存放資料夾",
                    icon = Icons.Rounded.FolderOpen,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(GaiRadii.InputShape)
                            .background(colors.bgSurface)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        BasicText(
                            text = settings.customSaveDisplayPath,
                            style = typography.monoOut.copy(color = colors.inkPrimary),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier
                                    .height(38.dp)
                                    .clip(GaiRadii.PillShape)
                                    .background(colors.accentBlue)
                                    .clickable(onClick = onPickSaveDirectory)
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderOpen,
                                    contentDescription = "選擇資料夾",
                                    tint = colors.inkOnAccent,
                                    modifier = Modifier.size(16.dp),
                                )
                                BasicText(
                                    text = "選擇資料夾",
                                    style = typography.chip.copy(color = colors.inkOnAccent),
                                )
                            }

                            if (settings.customSaveTreeUri.isNotBlank()) {
                                Row(
                                    modifier = Modifier
                                        .height(38.dp)
                                        .clip(GaiRadii.PillShape)
                                        .background(colors.bgPanel)
                                        .clickable(onClick = onResetSaveDirectory)
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RestartAlt,
                                        contentDescription = "恢復預設",
                                        tint = colors.inkPrimary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    BasicText(
                                        text = "恢復預設",
                                        style = typography.chip.copy(color = colors.inkPrimary),
                                    )
                                }
                            }
                        }
                    }
                }

                // ───────────────────────────────────────────────────────────────
                // 5. 下載設定
                // ───────────────────────────────────────────────────────────────
                SettingsSectionCard(
                    title = "下載設定",
                    subtitle = "編碼偏好、並發連線、字幕、封面與 B 站彈幕細項控制",
                    icon = Icons.Rounded.Tune,
                ) {
                    // Preferred Video Codec
                    BasicText(
                        text = "影片編碼喜好",
                        style = typography.label.copy(color = colors.inkSecondary),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        VideoCodecPref.entries.forEach { codec ->
                            SettingsChoicePill(
                                label = codec.labelZh,
                                selected = settings.preferredVideoCodec == codec,
                                onClick = { onSelectVideoCodec(codec) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Preferred Audio Codec
                    BasicText(
                        text = "音訊編碼喜好",
                        style = typography.label.copy(color = colors.inkSecondary),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AudioCodecPref.entries.forEach { codec ->
                            SettingsChoicePill(
                                label = codec.labelZh,
                                selected = settings.preferredAudioCodec == codec,
                                onClick = { onSelectAudioCodec(codec) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Max Concurrent Connections
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            BasicText(
                                text = "最大同時連線數",
                                style = typography.button.copy(color = colors.inkPrimary),
                            )
                            BasicText(
                                text = "分片並發下載數（數值越高越快，過高可能觸發平台限流）",
                                style = typography.statCaption.copy(color = colors.inkSecondary),
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(GaiRadii.PillShape)
                                    .background(colors.bgSurface)
                                    .clickable { onChangeMaxConnections(settings.maxConcurrentConnections - 1) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "減少連線數",
                                    tint = colors.inkPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            BasicText(
                                text = "${settings.maxConcurrentConnections}",
                                style = typography.button.copy(color = colors.blueInk),
                                modifier = Modifier.widthIn(min = 24.dp),
                            )
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(GaiRadii.PillShape)
                                    .background(colors.bgSurface)
                                    .clickable { onChangeMaxConnections(settings.maxConcurrentConnections + 1) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "增加連線數",
                                    tint = colors.inkPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                    Slider(
                        value = settings.maxConcurrentConnections.toFloat(),
                        onValueChange = { onChangeMaxConnections(it.toInt()) },
                        valueRange = 1f..16f,
                        steps = 14,
                        colors = SliderDefaults.colors(
                            thumbColor = GaiEnergySpectrum.Blue,
                            activeTrackColor = GaiEnergySpectrum.Blue,
                            inactiveTrackColor = colors.bgSurface,
                        ),
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Subtitles, Cover, Metadata
                    SettingsToggleRow(
                        title = "一併下載字幕",
                        description = "自動抓取可用字幕（優先中／英文）並內嵌至影片",
                        checked = settings.downloadSubtitles,
                        onCheckedChange = onToggleDownloadSubtitles,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingsToggleRow(
                        title = "一併儲存封面",
                        description = "將影片封面寫入媒體標籤並獨立保存 JPG 封面圖檔",
                        checked = settings.saveThumbnail,
                        onCheckedChange = onToggleSaveThumbnail,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingsToggleRow(
                        title = "嵌入媒體元數據",
                        description = "保留影片標題、作者與發佈資訊於檔案中",
                        checked = settings.embedMetadata,
                        onCheckedChange = onToggleEmbedMetadata,
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Bilibili Danmaku + Expandable FPS & Encoding settings
                    SettingsToggleRow(
                        title = "（B站）影片包含彈幕",
                        description = "下載 Bilibili 影片時自動抓取彈幕並展開進階彈幕設定",
                        checked = settings.bilibiliDanmakuEnabled,
                        onCheckedChange = onToggleBilibiliDanmaku,
                    )

                    AnimatedVisibility(
                        visible = settings.bilibiliDanmakuEnabled,
                        enter = fadeIn(tween(260, easing = GaiMotion.EaseCalm)) + expandVertically(tween(300, easing = GaiMotion.EaseCalm)),
                        exit = fadeOut(tween(200)) + shrinkVertically(tween(240)),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                                .clip(GaiRadii.InputShape)
                                .background(colors.bgSurface)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            BasicText(
                                text = "彈幕幀數設定",
                                style = typography.label.copy(color = colors.inkPrimary),
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                DanmakuFps.entries.forEach { fps ->
                                    SettingsChoicePill(
                                        label = fps.labelZh,
                                        selected = settings.danmakuFps == fps,
                                        onClick = { onSelectDanmakuFps(fps) },
                                    )
                                }
                            }

                            BasicText(
                                text = "彈幕編碼設定",
                                style = typography.label.copy(color = colors.inkPrimary),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                DanmakuEncoding.entries.forEach { enc ->
                                    val selected = settings.danmakuEncoding == enc
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(GaiRadii.InputShape)
                                            .background(if (selected) colors.accentBlue else colors.bgPanel)
                                            .clickable { onSelectDanmakuEncoding(enc) }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            BasicText(
                                                text = enc.labelZh,
                                                style = typography.button.copy(
                                                    color = if (selected) colors.inkOnAccent else colors.inkPrimary
                                                ),
                                            )
                                            BasicText(
                                                text = enc.descZh,
                                                style = typography.statCaption.copy(
                                                    color = if (selected) colors.inkOnAccent.copy(alpha = 0.8f) else colors.inkSecondary
                                                ),
                                            )
                                        }
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "已選擇",
                                                tint = colors.inkOnAccent,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }

        // Interactive Color Picker Modal Overlay
        val slotBeingEdited = editingColorSlot
        if (slotBeingEdited != null) {
            val initialColor = resolveSlotColor(slotBeingEdited, colors, GaiTheme.customHaloTint)
            ColorPickerModal(
                slotName = slotBeingEdited.labelZh,
                initialColor = initialColor,
                onDismiss = { editingColorSlot = null },
                onApply = { pickedColor ->
                    val argbLong = pickedColor.toArgb().toLong() and 0xFFFFFFFFL
                    onUpdateCustomColors(isDarkActive) { cur ->
                        when (slotBeingEdited) {
                            ColorSlot.BG_APP -> cur.copy(bgApp = argbLong)
                            ColorSlot.BG_SIDEBAR -> cur.copy(bgSidebar = argbLong)
                            ColorSlot.BG_SURFACE -> cur.copy(bgSurface = argbLong)
                            ColorSlot.BG_INPUT -> cur.copy(bgInput = argbLong)
                            ColorSlot.BG_PANEL -> cur.copy(bgPanel = argbLong)
                            ColorSlot.ACCENT_BLUE -> cur.copy(accentBlue = argbLong)
                            ColorSlot.INK_PRIMARY -> cur.copy(inkPrimary = argbLong)
                            ColorSlot.INK_SECONDARY -> cur.copy(inkSecondary = argbLong)
                            ColorSlot.HALO_PRIMARY -> cur.copy(haloPrimary = argbLong)
                        }
                    }
                    editingColorSlot = null
                },
            )
        }
    }
}

private fun resolveSlotColor(
    slot: ColorSlot,
    colors: com.wusper.downloader.u.ui.theme.GaiColorTokens,
    customHaloTint: Color?,
): Color = when (slot) {
    ColorSlot.BG_APP -> colors.bgApp
    ColorSlot.BG_SIDEBAR -> colors.bgSidebar
    ColorSlot.BG_SURFACE -> colors.bgSurface
    ColorSlot.BG_INPUT -> colors.bgInput
    ColorSlot.BG_PANEL -> colors.bgPanel
    ColorSlot.ACCENT_BLUE -> colors.accentBlue
    ColorSlot.INK_PRIMARY -> colors.inkPrimary
    ColorSlot.INK_SECONDARY -> colors.inkSecondary
    ColorSlot.HALO_PRIMARY -> customHaloTint ?: GaiEnergySpectrum.Blue
}

@Composable
private fun SettingsSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    content: @Composable () -> Unit,
) {
    val colors = GaiTheme.colors
    val typography = GaiTheme.typography

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(GaiRadii.PanelShape)
            .background(colors.bgPanel)
            .border(1.dp, colors.lineWhisper, GaiRadii.PanelShape)
            .padding(18.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(GaiRadii.PillShape)
                    .background(colors.accentBlue),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = colors.inkOnAccent,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column {
                BasicText(
                    text = title,
                    style = typography.heading2.copy(color = colors.inkPrimary),
                )
                BasicText(
                    text = subtitle,
                    style = typography.statCaption.copy(color = colors.inkSecondary),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        content()
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = GaiTheme.colors
    val typography = GaiTheme.typography

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(GaiRadii.InputShape)
            .background(colors.bgSurface.copy(alpha = 0.55f))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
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
                style = typography.button.copy(color = colors.inkPrimary),
            )
            BasicText(
                text = description,
                style = typography.statCaption.copy(color = colors.inkSecondary),
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.inkOnAccent,
                checkedTrackColor = colors.accentBlue,
                uncheckedThumbColor = colors.inkSecondary,
                uncheckedTrackColor = colors.bgPanel,
            ),
        )
    }
}

@Composable
private fun SettingsChoicePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = GaiTheme.colors
    val typography = GaiTheme.typography
    Box(
        modifier = Modifier
            .height(36.dp)
            .clip(GaiRadii.PillShape)
            .background(if (selected) colors.accentBlue else colors.bgPanel)
            .border(
                width = 1.dp,
                color = if (selected) Color.Transparent else colors.lineWhisper,
                shape = GaiRadii.PillShape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = label,
            style = typography.chip.copy(
                color = if (selected) colors.inkOnAccent else colors.inkPrimary
            ),
        )
    }
}

@Composable
private fun ColorPickerModal(
    slotName: String,
    initialColor: Color,
    onDismiss: () -> Unit,
    onApply: (Color) -> Unit,
) {
    val colors = GaiTheme.colors
    val typography = GaiTheme.typography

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 420.dp)
                .clip(GaiRadii.PanelShape)
                .background(colors.bgPanel)
                .border(1.dp, colors.outline, GaiRadii.PanelShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                BasicText(
                    text = "自訂「$slotName」配色",
                    style = typography.heading2.copy(color = colors.inkPrimary),
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(GaiRadii.PillShape)
                        .background(colors.bgSurface)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "關閉",
                        tint = colors.inkPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // Live Preview + Hex input
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(previewColor)
                        .border(1.dp, colors.outline, RoundedCornerShape(14.dp)),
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
                    textStyle = typography.monoOut.copy(color = colors.inkPrimary),
                    cursorBrush = SolidColor(colors.blueInk),
                    modifier = Modifier
                        .weight(1f)
                        .clip(GaiRadii.InputShape)
                        .background(colors.bgSurface)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                )
            }

            // Quick swatches (2 rows x 8)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickColorSwatches.chunked(8).forEach { rowSwatches ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        rowSwatches.forEach { swatch ->
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(1.dp, colors.outline, CircleShape)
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

            // RGB sliders
            ColorChannelSlider("R", r, Color(0xFFEF4444)) { r = it }
            ColorChannelSlider("G", g, Color(0xFF22C55E)) { g = it }
            ColorChannelSlider("B", b, Color(0xFF3B82F6)) { b = it }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .height(40.dp)
                        .clip(GaiRadii.PillShape)
                        .background(colors.accentBlue)
                        .clickable { onApply(previewColor) }
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "套用配色",
                        tint = colors.inkOnAccent,
                        modifier = Modifier.size(18.dp),
                    )
                    BasicText(
                        text = "套用",
                        style = typography.button.copy(color = colors.inkOnAccent),
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorChannelSlider(
    label: String,
    value: Float,
    tint: Color,
    onValueChange: (Float) -> Unit,
) {
    val colors = GaiTheme.colors
    val typography = GaiTheme.typography
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BasicText(
            text = label,
            style = typography.label.copy(color = colors.inkSecondary),
            modifier = Modifier.width(16.dp),
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = tint,
                activeTrackColor = tint,
                inactiveTrackColor = colors.bgSurface,
            ),
        )
        BasicText(
            text = "${(value * 255f).toInt()}",
            style = typography.statCaption.copy(color = colors.inkSecondary, textAlign = TextAlign.End),
            modifier = Modifier.width(28.dp),
        )
    }
}
