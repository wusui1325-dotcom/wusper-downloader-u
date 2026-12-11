package com.wusper.downloader.u.ui.liquidglass

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.wusper.downloader.u.model.ActiveDownloadTask
import com.wusper.downloader.u.model.LocalDownloadRecord
import com.wusper.downloader.u.model.LoginPlatform
import com.wusper.downloader.u.model.formatBytes
import com.wusper.downloader.u.storage.MediaSaver
import com.wusper.downloader.u.ui.components.PlatformBrandLogo
import com.wusper.downloader.u.ui.components.PlatformLoginWebView
import com.wusper.downloader.u.ui.components.WusperLogo
import com.wusper.downloader.u.ui.theme.GaiEnergyState
import com.wusper.downloader.u.viewmodel.DownloaderUiState
import com.wusper.downloader.u.viewmodel.DownloaderViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

private val LgPlaceholders = listOf(
    "貼上影片連結，即刻折射解析...",
    "支援 YouTube、Bilibili、X、TikTok、IG、Twitch",
    "https://...",
    "一鍵貼上並自動探測最高畫質",
)

private fun buildLgGreetings(isFirstTime: Boolean): List<String> {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val base = when (hour) {
        in 0..4 -> listOf("夜深了，靜靜收藏喜歡的片段", "深夜靈感時間", "安靜的夜晚，慢一點也沒關係")
        in 5..10 -> listOf("早安，今天想收藏什麼？", "清新早晨，極速開始", "又是精神抖擻的一天")
        in 11..13 -> listOf("午安，休息一下吧", "中午好，發現什麼好影片了？", "今天過得還順利嗎？")
        in 14..17 -> listOf("下午好，來點精彩內容", "發現什麼好東西了嗎？", "忙碌之餘喘口氣")
        else -> listOf("晚上好，今晚想看點什麼？", "辛苦一天了，歇會兒吧", "把想珍藏的連結交給我")
    }
    return if (isFirstTime) base + listOf("歡迎體驗 Liquid Glass", "準備好下載第一支影片了嗎？") else base
}

@Composable
fun LiquidGlassDownloaderApp(
    viewModel: DownloaderViewModel,
    energyState: GaiEnergyState,
    onSetEnergyState: (GaiEnergyState) -> Unit,
    openSettingsInitially: Boolean,
    onSettingsVisibilityChanged: (Boolean) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val p = LiquidGlassTheme.palette
    val typo = LiquidGlassTheme.typography
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current

    // 0 = 下載, 1 = 紀錄, 2 = 設定
    var activeTab by remember { mutableIntStateOf(if (openSettingsInitially) 2 else 0) }
    var isSpecWizardOpen by remember { mutableStateOf(false) }
    var activeLoginPlatform by remember { mutableStateOf<LoginPlatform?>(null) }
    var fileErrorPair by remember { mutableStateOf<Pair<LocalDownloadRecord, String>?>(null) }

    LaunchedEffect(activeTab) {
        onSettingsVisibilityChanged(activeTab == 2)
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ -> }

    val directoryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        if (uri != null) viewModel.setCustomSaveTreeUri(uri)
    }

    fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Rotating placeholders
    var placeholderIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(3400L)
            placeholderIndex = (placeholderIndex + 1) % LgPlaceholders.size
        }
    }

    // Contextual greeting
    var currentGreeting by remember {
        val pool = buildLgGreetings(uiState.history.isEmpty())
        mutableStateOf(pool[Random.nextInt(pool.size)])
    }
    fun cycleGreeting() {
        val pool = buildLgGreetings(uiState.history.isEmpty())
        val candidates = pool.filterNot { it == currentGreeting }.ifEmpty { pool }
        currentGreeting = candidates[Random.nextInt(candidates.size)]
    }

    // Sync energy state for backdrop reactivity
    LaunchedEffect(uiState.isInspecting, uiState.isWaitingDefaultProbe, uiState.activeTasks.size, uiState.submittedUrlText) {
        val next = when {
            uiState.isInspecting || uiState.isWaitingDefaultProbe -> GaiEnergyState.Thinking
            uiState.activeTasks.isNotEmpty() -> GaiEnergyState.Responding
            uiState.submittedUrlText.isNotBlank() -> GaiEnergyState.Listening
            else -> GaiEnergyState.Idle
        }
        onSetEnergyState(next)
    }

    // Auto-clear banner toast
    LaunchedEffect(uiState.bannerMessage) {
        if (uiState.bannerMessage != null) {
            delay(3200L)
            viewModel.clearBanner()
        }
    }

    // Auto-dismiss preview when matching download finishes
    LaunchedEffect(uiState.completionEventId) {
        if (uiState.completionEventId > 0L && uiState.submittedUrlText.isNotBlank()) {
            val previewUrl = uiState.inspectResult?.resolvedUrl?.ifBlank { uiState.submittedUrlText }
                ?: uiState.submittedUrlText
            if (uiState.lastCompletedSourceUrl.isBlank() ||
                uiState.lastCompletedSourceUrl == previewUrl ||
                uiState.lastCompletedSourceUrl == uiState.submittedUrlText
            ) {
                delay(320L)
                viewModel.cancelPreview()
            }
        }
    }

    // Jump to Home tab when external share text arrives
    LaunchedEffect(uiState.submittedUrlText) {
        if (uiState.submittedUrlText.isNotBlank() && activeTab != 0) {
            activeTab = 0
        }
    }

    fun submitUrl(overrideUrl: String? = null) {
        val raw = (overrideUrl ?: uiState.urlInput).trim()
        if (raw.isEmpty()) {
            viewModel.showErrorBanner("請先貼上影片連結")
            return
        }
        focusManager.clearFocus()
        ensureNotificationPermission()
        if (viewModel.submitAndInspect(raw)) {
            activeTab = 0
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isTablet = maxWidth >= 600.dp
        val contentMaxWidth = if (isTablet) 720.dp else maxWidth

        // Live Liquid Glass Aurora Mesh Backdrop
        LiquidGlassBackdrop(energyState = energyState)

        // File Location Error full-screen overlay
        val activeFileError = fileErrorPair
        if (activeFileError != null) {
            LiquidGlassFileErrorPage(
                record = activeFileError.first,
                errorMessage = activeFileError.second,
                onBack = { fileErrorPair = null },
                onRedownload = { url ->
                    fileErrorPair = null
                    submitUrl(url)
                },
                onRemoveRecord = { id -> viewModel.removeHistoryItem(id) },
            )
            return@BoxWithConstraints
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            // ─── Floating Top Glass Bar ─────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = contentMaxWidth)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // Brand Glass Pill
                Row(
                    modifier = Modifier
                        .liquidGlassSurface(cornerRadius = 999.dp, material = GlassMaterial.Frosted)
                        .clickable { activeTab = 0 }
                        .padding(start = 10.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    WusperLogo(
                        color = p.inkPrimary,
                        modifier = Modifier.size(26.dp),
                    )
                    BasicText(
                        text = "Wusper U",
                        style = typo.button.copy(color = p.inkPrimary, fontSize = 15.sp),
                    )
                    Box(
                        modifier = Modifier
                            .liquidGlassSurface(cornerRadius = 999.dp, material = GlassMaterial.Tinted)
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                    ) {
                        BasicText(
                            text = "Glass",
                            style = typo.caption.copy(
                                color = p.onAccent,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                }

                // Right quick lenses
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (uiState.activeTasks.isNotEmpty()) {
                        GlassButton(
                            label = "下載中 ${uiState.activeTasks.size}",
                            icon = Icons.Rounded.Download,
                            material = GlassMaterial.Tinted,
                            height = 38.dp,
                            onClick = { activeTab = 1 },
                        )
                    }
                    GlassIconButton(
                        icon = if (activeTab == 2) Icons.Rounded.ArrowBack else Icons.Rounded.Settings,
                        contentDescription = if (activeTab == 2) "返回下載" else "開啟設定",
                        material = if (activeTab == 2) GlassMaterial.Tinted else GlassMaterial.Clear,
                        size = 40.dp,
                        iconSize = 19.dp,
                        onClick = { activeTab = if (activeTab == 2) 0 else 2 },
                    )
                }
            }

            // ─── Main Stage (3 Tabs with Smooth Crossfade) ──────────────────────
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        fadeIn(tween(220)).togetherWith(fadeOut(tween(180)))
                    },
                    label = "lgMainTabStage",
                ) { tab ->
                    when (tab) {
                        0 -> LiquidGlassHomeStage(
                            uiState = uiState,
                            isTablet = isTablet,
                            contentMaxWidth = contentMaxWidth,
                            currentGreeting = currentGreeting,
                            placeholderText = LgPlaceholders[placeholderIndex],
                            onCycleGreeting = { cycleGreeting() },
                            onUpdateUrl = { viewModel.updateUrlInput(it) },
                            onPaste = {
                                val clip = clipboard.getText()?.text?.trim().orEmpty()
                                if (clip.isNotEmpty()) {
                                    viewModel.updateUrlInput(clip)
                                    viewModel.showInfoBanner("已貼上剪貼簿連結")
                                } else {
                                    viewModel.showErrorBanner("剪貼簿目前為空")
                                }
                            },
                            onSubmit = { submitUrl() },
                            onCancelPreview = { viewModel.cancelPreview() },
                            onOpenSpecWizard = { isSpecWizardOpen = true },
                            onStartDownload = {
                                ensureNotificationPermission()
                                viewModel.startDownload()
                            },
                            onOpenPlatformLogin = { platform -> activeLoginPlatform = platform },
                        )

                        1 -> LiquidGlassDownloadsStage(
                            activeTasks = uiState.activeTasks,
                            history = uiState.history,
                            contentMaxWidth = contentMaxWidth,
                            onCancelTask = { viewModel.cancelOrRemoveTask(it) },
                            onOpenRecord = { record ->
                                val result = MediaSaver.openFileLocationOrFile(context, record)
                                if (result.isFailure) {
                                    fileErrorPair = record to (result.exceptionOrNull()?.message ?: "無法開啟此檔案位置")
                                }
                            },
                            onRemoveRecord = { viewModel.removeHistoryItem(it) },
                            onClearHistory = { viewModel.clearAllHistory() },
                        )

                        else -> LiquidGlassSettingsScreen(
                            settings = uiState.settings,
                            isUpdatingYtDlp = uiState.isUpdatingYtDlp,
                            isRefreshingCookies = uiState.isRefreshingCookies,
                            ytDlpStatusMessage = uiState.ytDlpStatusMessage,
                            isTablet = isTablet,
                            onOpenPlatformLogin = { activeLoginPlatform = it },
                            onRefreshAllCookies = { viewModel.refreshAllPlatformCookies() },
                            onManualUpdateYtDlp = { viewModel.checkAndUpdateYtDlp(manual = true) },
                            onToggleAutoUpdateYtDlp = { viewModel.setAutoUpdateYtDlp(it) },
                            onSelectYtDlpChannel = { viewModel.setYtDlpChannel(it) },
                            onSelectUiDesignStyle = { viewModel.setUiDesignStyle(it) },
                            onSelectThemePreference = { viewModel.setThemePreference(it) },
                            onUpdateCustomColors = { isDark, fn -> viewModel.updateCustomColors(isDark, fn) },
                            onResetAllColors = { viewModel.resetAllCustomColors() },
                            onPickSaveDirectory = { directoryPickerLauncher.launch(null) },
                            onResetSaveDirectory = { viewModel.resetDefaultSaveLocation() },
                            onSelectVideoCodec = { viewModel.setPreferredVideoCodec(it) },
                            onSelectAudioCodec = { viewModel.setPreferredAudioCodec(it) },
                            onChangeMaxConnections = { viewModel.setMaxConcurrentConnections(it) },
                            onToggleDownloadSubtitles = { viewModel.setDownloadSubtitles(it) },
                            onToggleSaveThumbnail = { viewModel.setSaveThumbnail(it) },
                            onToggleEmbedMetadata = { viewModel.setEmbedMetadata(it) },
                            onToggleBilibiliDanmaku = { viewModel.setBilibiliDanmakuEnabled(it) },
                            onSelectDanmakuFps = { viewModel.setDanmakuFps(it) },
                            onSelectDanmakuEncoding = { viewModel.setDanmakuEncoding(it) },
                        )
                    }
                }
            }

            // ─── Floating Bottom Glass Dock (Traveling Lens Navigation) ─────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                val dockItems = remember(uiState.activeTasks.size) {
                    listOf(
                        GlassTabItem("下載", Icons.Rounded.AutoAwesome),
                        GlassTabItem("紀錄", Icons.Rounded.History, showDot = uiState.activeTasks.isNotEmpty()),
                        GlassTabItem("設定", Icons.Rounded.Settings),
                    )
                }
                GlassTabs(
                    items = dockItems,
                    selectedIndex = activeTab,
                    onSelect = { activeTab = it },
                    modifier = Modifier.widthIn(max = 420.dp),
                    height = 50.dp,
                    tintedLens = false,
                )
            }
        }

        // ─── Arriving Glass Toast Banner ────────────────────────────────────────
        AnimatedVisibility(
            visible = uiState.bannerMessage != null,
            enter = slideInVertically(tween(260)) { -it } + fadeIn(tween(220)),
            exit = slideOutVertically(tween(220)) { -it } + fadeOut(tween(180)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 66.dp, start = 20.dp, end = 20.dp),
        ) {
            GlassBadge(
                text = uiState.bannerMessage.orEmpty(),
                material = if (uiState.isBannerError) GlassMaterial.Danger else GlassMaterial.Success,
            )
        }

        // ─── Spec Selection Rising Glass Dialog ─────────────────────────────────
        if (isSpecWizardOpen) {
            LiquidGlassSpecWizardModal(
                uiState = uiState,
                isTablet = isTablet,
                onStartPolling = { viewModel.startSpecWizardPolling() },
                onStopPolling = { viewModel.stopSpecWizardPolling() },
                onSave = { format, quality, ext, fps ->
                    viewModel.saveSpecSelection(format, quality, ext, fps)
                },
                onDismiss = { isSpecWizardOpen = false },
            )
        }

        // ─── Embedded Platform Login WebView ────────────────────────────────────
        val loginPlatform = activeLoginPlatform
        if (loginPlatform != null) {
            PlatformLoginWebView(
                platform = loginPlatform,
                alreadyLoggedIn = uiState.settings.platformLogins[loginPlatform.id]?.loggedIn == true,
                onLoginDetected = { plat ->
                    viewModel.onPlatformLoginCompleted(plat)
                    activeLoginPlatform = null
                },
                onSignOut = { plat -> viewModel.signOutPlatform(plat) },
                onDismiss = { activeLoginPlatform = null },
            )
        }
    }
}

@Composable
private fun LiquidGlassHomeStage(
    uiState: DownloaderUiState,
    isTablet: Boolean,
    contentMaxWidth: androidx.compose.ui.unit.Dp,
    currentGreeting: String,
    placeholderText: String,
    onCycleGreeting: () -> Unit,
    onUpdateUrl: (String) -> Unit,
    onPaste: () -> Unit,
    onSubmit: () -> Unit,
    onCancelPreview: () -> Unit,
    onOpenSpecWizard: () -> Unit,
    onStartDownload: () -> Unit,
    onOpenPlatformLogin: (LoginPlatform) -> Unit,
) {
    val p = LiquidGlassTheme.palette
    val typo = LiquidGlassTheme.typography
    val hasPreview = uiState.submittedUrlText.isNotBlank()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = contentMaxWidth)
                .align(Alignment.TopCenter)
                .padding(horizontal = if (isTablet) 28.dp else 18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Upper / Middle Interactive Area
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = if (hasPreview) Arrangement.Top else Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (!hasPreview) {
                    Spacer(modifier = Modifier.height(16.dp))
                    // Hero Greeting Glass Stage
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onCycleGreeting,
                            )
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        GlassBadge(
                            text = if (uiState.settings.ytDlpVersion.isNotBlank()) {
                                "本機引擎 yt-dlp ${uiState.settings.ytDlpVersion}"
                            } else {
                                "本機高速媒體引擎"
                            },
                            material = GlassMaterial.Clear,
                        )
                        AnimatedContent(
                            targetState = currentGreeting,
                            transitionSpec = {
                                fadeIn(tween(300)).togetherWith(fadeOut(tween(200)))
                            },
                            label = "lgHeroGreeting",
                        ) { greeting ->
                            BasicText(
                                text = greeting,
                                style = typo.display.copy(
                                    color = p.inkPrimary,
                                    textAlign = TextAlign.Center,
                                    fontSize = if (isTablet) 34.sp else 28.sp,
                                    lineHeight = if (isTablet) 44.sp else 36.sp,
                                ),
                            )
                        }
                        BasicText(
                            text = "貼上任何支援平台的連結，以光學玻璃介面快速預覽與下載",
                            style = typo.caption.copy(
                                color = p.inkSecondary,
                                textAlign = TextAlign.Center,
                            ),
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Supported Platforms Glass Ribbon (quick login indicator)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    ) {
                        LoginPlatform.entries.forEach { platform ->
                            val loggedIn = uiState.settings.platformLogins[platform.id]?.loggedIn == true
                            Row(
                                modifier = Modifier
                                    .liquidGlassSurface(
                                        cornerRadius = 999.dp,
                                        material = if (loggedIn) GlassMaterial.Success else GlassMaterial.Clear,
                                    )
                                    .clickable { onOpenPlatformLogin(platform) }
                                    .padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                PlatformBrandLogo(platform = platform, size = 18.dp)
                                BasicText(
                                    text = platform.displayName.substringBefore(" "),
                                    style = typo.caption.copy(color = p.inkPrimary),
                                )
                                if (loggedIn) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(p.ok),
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                    LiquidGlassPreviewCard(
                        uiState = uiState,
                        onCancel = onCancelPreview,
                        onOpenSpecWizard = onOpenSpecWizard,
                        onDownload = onStartDownload,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            // Floating Liquid Glass URL Composer Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 4.dp)
                    .height(60.dp)
                    .liquidGlassSurface(cornerRadius = 999.dp, material = GlassMaterial.Elevated)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GlassIconButton(
                    icon = Icons.Rounded.ContentPaste,
                    contentDescription = "貼上連結",
                    size = 42.dp,
                    iconSize = 19.dp,
                    onClick = onPaste,
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (uiState.urlInput.isEmpty()) {
                        AnimatedContent(
                            targetState = placeholderText,
                            transitionSpec = {
                                fadeIn(tween(380)).togetherWith(fadeOut(tween(260)))
                            },
                            label = "lgPlaceholderFade",
                        ) { hint ->
                            BasicText(
                                text = hint,
                                style = typo.body.copy(color = p.inkTertiary, fontSize = 14.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    BasicTextField(
                        value = uiState.urlInput,
                        onValueChange = onUpdateUrl,
                        singleLine = true,
                        textStyle = typo.body.copy(color = p.inkPrimary),
                        cursorBrush = SolidColor(p.accent),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { onSubmit() }),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Pinch-off clear droplet when text is present
                AnimatedVisibility(
                    visible = uiState.urlInput.isNotEmpty(),
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(150)),
                ) {
                    GlassIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "清除輸入",
                        size = 32.dp,
                        iconSize = 15.dp,
                        onClick = { onUpdateUrl("") },
                    )
                }

                val canSubmit = uiState.urlInput.isNotBlank()
                GlassButton(
                    label = "解析",
                    icon = Icons.Rounded.ArrowUpward,
                    material = if (canSubmit) GlassMaterial.Tinted else GlassMaterial.Clear,
                    height = 42.dp,
                    onClick = onSubmit,
                )
            }
        }
    }
}

@Composable
private fun LiquidGlassPreviewCard(
    uiState: DownloaderUiState,
    onCancel: () -> Unit,
    onOpenSpecWizard: () -> Unit,
    onDownload: () -> Unit,
) {
    val p = LiquidGlassTheme.palette
    val typo = LiquidGlassTheme.typography

    val displayTitle = when {
        uiState.inspectResult?.title?.isNotBlank() == true -> uiState.inspectResult.title
        uiState.inspectError != null -> "解析失敗"
        else -> uiState.submittedUrlText
    }
    val durationText = uiState.inspectResult?.durationDisplay().orEmpty()
    val specSummary = if (uiState.userCustomizedSpec) {
        "${uiState.selectedQuality} · ${uiState.selectedExt.uppercase()}"
    } else {
        "預設 1080p60"
    }

    val decodedThumbnail = remember(uiState.thumbnailBytes) {
        val bytes = uiState.thumbnailBytes
        if (bytes != null && bytes.isNotEmpty()) {
            runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() }.getOrNull()
        } else null
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(320)),
        cornerRadius = 30.dp,
        material = GlassMaterial.Frosted,
        contentPadding = 16.dp,
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            uiState.inspectError != null -> p.error
                            uiState.isInspecting -> p.accent
                            else -> p.ok
                        }
                    ),
            )
            BasicText(
                text = displayTitle,
                style = typo.section.copy(color = p.inkPrimary),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            GlassIconButton(
                icon = Icons.Rounded.Close,
                contentDescription = "取消預覽",
                size = 34.dp,
                iconSize = 17.dp,
                onClick = onCancel,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Edge-to-edge 16:9 Artwork with Floating Glass Overlay Badges
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .liquidGlassSurface(cornerRadius = 22.dp, material = GlassMaterial.Clear),
            contentAlignment = Alignment.Center,
        ) {
            when {
                decodedThumbnail != null -> {
                    Image(
                        bitmap = decodedThumbnail,
                        contentDescription = displayTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(22.dp)),
                    )
                }
                uiState.inspectError != null -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = "解析錯誤",
                            tint = p.error,
                            modifier = Modifier.size(30.dp),
                        )
                        BasicText(
                            text = uiState.inspectError,
                            style = typo.caption.copy(color = p.error, textAlign = TextAlign.Center),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                !uiState.isThumbnailLoading && uiState.thumbnailUrl.isNotBlank() -> {
                    AsyncImage(
                        model = uiState.thumbnailUrl,
                        contentDescription = displayTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(22.dp)),
                    )
                }
                else -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Movie,
                            contentDescription = "載入封面中",
                            tint = p.inkTertiary,
                            modifier = Modifier.size(30.dp),
                        )
                        BasicText(
                            text = if (uiState.isInspecting || uiState.isThumbnailLoading) "正在光學解析媒體..." else "無封面預覽",
                            style = typo.caption.copy(color = p.inkSecondary),
                        )
                    }
                }
            }

            // Floating Duration Glass Pill (Top-Right)
            if (durationText.isNotBlank()) {
                GlassBadge(
                    text = durationText,
                    material = GlassMaterial.Elevated,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                )
            }

            // Floating Spec Pill (Bottom-Right)
            GlassBadge(
                text = specSummary,
                material = GlassMaterial.Elevated,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp),
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Action Buttons Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassButton(
                label = "規格選擇",
                icon = Icons.Rounded.Tune,
                material = GlassMaterial.Clear,
                onClick = onOpenSpecWizard,
                modifier = Modifier.weight(1.05f),
            )
            GlassButton(
                label = if (uiState.isWaitingDefaultProbe) "探測中..." else "立即下載",
                icon = if (uiState.isWaitingDefaultProbe) Icons.Rounded.HourglassTop else Icons.Rounded.Download,
                material = GlassMaterial.Tinted,
                enabled = !uiState.isWaitingDefaultProbe && uiState.inspectError == null,
                onClick = onDownload,
                modifier = Modifier.weight(1.15f),
            )
        }

        // Active Download Progress for this URL
        val matchingTask = uiState.activeTasks.firstOrNull {
            it.sourceUrl == uiState.inspectResult?.resolvedUrl ||
                it.sourceUrl == uiState.submittedUrlText
        }
        if (matchingTask != null) {
            Spacer(modifier = Modifier.height(12.dp))
            val prog = if (matchingTask.isSavingLocally) matchingTask.localSaveProgress else matchingTask.progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText(
                    text = matchingTask.stage,
                    style = typo.caption.copy(color = p.inkSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                BasicText(
                    text = "${(prog * 100).toInt()}%",
                    style = typo.label.copy(color = p.accent),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            GlassProgressBar(progress = prog)
        }
    }
}

@Composable
private fun LiquidGlassDownloadsStage(
    activeTasks: List<ActiveDownloadTask>,
    history: List<LocalDownloadRecord>,
    contentMaxWidth: androidx.compose.ui.unit.Dp,
    onCancelTask: (String) -> Unit,
    onOpenRecord: (LocalDownloadRecord) -> Unit,
    onRemoveRecord: (String) -> Unit,
    onClearHistory: () -> Unit,
) {
    val p = LiquidGlassTheme.palette
    val typo = LiquidGlassTheme.typography

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = contentMaxWidth)
                .align(Alignment.TopCenter)
                .padding(horizontal = 18.dp),
        ) {
            // Header Summary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    BasicText(
                        text = "下載紀錄",
                        style = typo.title.copy(color = p.inkPrimary),
                    )
                    BasicText(
                        text = "進行中 ${activeTasks.size} · 已完成 ${history.size}",
                        style = typo.caption.copy(color = p.inkSecondary),
                    )
                }
            }

            if (activeTasks.isEmpty() && history.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    GlassCard(
                        cornerRadius = 28.dp,
                        material = GlassMaterial.Clear,
                        contentPadding = 28.dp,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .liquidGlassSurface(cornerRadius = 999.dp, material = GlassMaterial.Frosted),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DownloadDone,
                                    contentDescription = null,
                                    tint = p.inkSecondary,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            BasicText(
                                text = "尚無下載紀錄",
                                style = typo.section.copy(color = p.inkPrimary),
                            )
                            BasicText(
                                text = "完成的影片與音訊將以玻璃卡片呈現於此",
                                style = typo.caption.copy(color = p.inkSecondary),
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (activeTasks.isNotEmpty()) {
                        item {
                            BasicText(
                                text = "進行中（${activeTasks.size}）",
                                style = typo.label.copy(color = p.inkSecondary),
                                modifier = Modifier.padding(vertical = 4.dp),
                            )
                        }
                        items(activeTasks, key = { "lg_active_${it.taskId}" }) { task ->
                            val prog = if (task.isSavingLocally) task.localSaveProgress else task.progress
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 22.dp,
                                material = GlassMaterial.Frosted,
                                contentPadding = 14.dp,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    BasicText(
                                        text = task.title,
                                        style = typo.button.copy(color = p.inkPrimary),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    GlassIconButton(
                                        icon = Icons.Rounded.Close,
                                        contentDescription = "取消任務",
                                        material = GlassMaterial.Danger,
                                        size = 30.dp,
                                        iconSize = 15.dp,
                                        onClick = { onCancelTask(task.taskId) },
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    BasicText(
                                        text = task.stage,
                                        style = typo.caption.copy(color = p.inkSecondary),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    BasicText(
                                        text = "${(prog * 100).toInt()}%",
                                        style = typo.label.copy(color = p.accent),
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                GlassProgressBar(progress = prog)
                            }
                        }
                    }

                    if (history.isNotEmpty()) {
                        item {
                            BasicText(
                                text = "已完成",
                                style = typo.label.copy(color = p.inkSecondary),
                                modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
                            )
                        }
                        items(history, key = { "lg_hist_${it.id}" }) { record ->
                            val timeText = remember(record.completedAtMs) {
                                SimpleDateFormat("MM/dd HH:mm", Locale.getDefault()).format(Date(record.completedAtMs))
                            }
                            val typeIcon = when (record.format) {
                                "audio" -> Icons.Rounded.MusicNote
                                "video" -> Icons.Rounded.Videocam
                                else -> Icons.Rounded.Movie
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlassSurface(cornerRadius = 22.dp, material = GlassMaterial.Frosted)
                                    .clickable { onOpenRecord(record) }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .liquidGlassSurface(cornerRadius = 15.dp, material = GlassMaterial.Tinted),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = typeIcon,
                                        contentDescription = null,
                                        tint = p.onAccent,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    BasicText(
                                        text = record.title.ifBlank { record.filename },
                                        style = typo.button.copy(color = p.inkPrimary),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    BasicText(
                                        text = "${record.quality} · ${record.ext.uppercase()} · ${formatBytes(record.fileSizeBytes)} · $timeText",
                                        style = typo.caption.copy(color = p.inkSecondary),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.FolderOpen,
                                    contentDescription = "開啟檔案位置",
                                    tint = p.accent,
                                    modifier = Modifier.size(20.dp),
                                )
                                GlassIconButton(
                                    icon = Icons.Rounded.DeleteOutline,
                                    contentDescription = "移除紀錄",
                                    size = 32.dp,
                                    iconSize = 16.dp,
                                    onClick = { onRemoveRecord(record.id) },
                                )
                            }
                        }

                        // Signature Liquid Glass Slide-to-Confirm for Clear All History
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            GlassSlideToConfirm(
                                label = "右滑清除全部下載紀錄",
                                material = GlassMaterial.Danger,
                                onConfirmed = onClearHistory,
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiquidGlassFileErrorPage(
    record: LocalDownloadRecord,
    errorMessage: String,
    onBack: () -> Unit,
    onRedownload: (String) -> Unit,
    onRemoveRecord: (String) -> Unit,
) {
    val p = LiquidGlassTheme.palette
    val typo = LiquidGlassTheme.typography

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(22.dp),
    ) {
        GlassButton(
            label = "返回",
            icon = Icons.Rounded.ArrowBack,
            material = GlassMaterial.Frosted,
            height = 42.dp,
            onClick = onBack,
            modifier = Modifier.align(Alignment.TopStart),
        )

        GlassCard(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            cornerRadius = 30.dp,
            material = GlassMaterial.Elevated,
            contentPadding = 26.dp,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .liquidGlassSurface(cornerRadius = 999.dp, material = GlassMaterial.Danger),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = "錯誤",
                        tint = p.error,
                        modifier = Modifier.size(30.dp),
                    )
                }
                GlassBadge(text = "無法開啟檔案位置", material = GlassMaterial.Danger)
                BasicText(
                    text = record.title.ifBlank { record.filename },
                    style = typo.title.copy(color = p.inkPrimary, textAlign = TextAlign.Center),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                BasicText(
                    text = errorMessage,
                    style = typo.body.copy(color = p.inkSecondary, textAlign = TextAlign.Center),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlassButton(
                        label = "移除紀錄",
                        icon = Icons.Rounded.DeleteOutline,
                        material = GlassMaterial.Clear,
                        onClick = {
                            onRemoveRecord(record.id)
                            onBack()
                        },
                    )
                    if (record.sourceUrl.isNotBlank()) {
                        GlassButton(
                            label = "重新下載",
                            icon = Icons.Rounded.Refresh,
                            material = GlassMaterial.Tinted,
                            onClick = { onRedownload(record.sourceUrl) },
                        )
                    }
                }
            }
        }
    }
}
