package com.wusper.downloader.u.ui

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.wusper.downloader.u.model.LocalDownloadRecord
import com.wusper.downloader.u.model.LoginPlatform
import com.wusper.downloader.u.model.ThemePreference
import com.wusper.downloader.u.model.UiDesignStyle
import com.wusper.downloader.u.ui.liquidglass.LiquidGlassDownloaderApp
import com.wusper.downloader.u.ui.liquidglass.LiquidGlassThemeProvider
import com.wusper.downloader.u.ui.components.PlatformLoginWebView
import com.wusper.downloader.u.ui.components.SettingsScreen
import com.wusper.downloader.u.storage.MediaSaver
import com.wusper.downloader.u.ui.components.FileLocationErrorPage
import com.wusper.downloader.u.ui.components.RecentDownloadsDrawer
import com.wusper.downloader.u.ui.components.SpecWizardModal
import com.wusper.downloader.u.ui.components.VideoPreviewCapsule
import com.wusper.downloader.u.ui.components.WusperLogo
import com.wusper.downloader.u.ui.components.WusperLogoArrowOnly
import com.wusper.downloader.u.ui.theme.CreamWhiteCanvas
import com.wusper.downloader.u.ui.theme.GaiBadgeVariant
import com.wusper.downloader.u.ui.theme.GaiEnergySpectrum
import com.wusper.downloader.u.ui.theme.GaiEnergyState
import com.wusper.downloader.u.ui.theme.GaiFeatheredBorderHalo
import com.wusper.downloader.u.ui.theme.GaiMotion
import com.wusper.downloader.u.ui.theme.GaiRadii
import com.wusper.downloader.u.ui.theme.GaiStatusBadge
import com.wusper.downloader.u.ui.theme.GaiTheme
import com.wusper.downloader.u.ui.theme.GaiThemeMode
import com.wusper.downloader.u.ui.theme.rememberGaiWorkspaceController
import com.wusper.downloader.u.viewmodel.DownloaderViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private enum class SubmitStage {
    Idle,
    TextFlyingOut,
    ArrowDescending,
    ArrowMorphingToCapsule,
    CapsuleRising,
    ExpandedPreview,
}

private val RotatingPlaceholders = listOf(
    "https://....",
    "貼上視頻鏈接",
    "支持b站和Youtube",
    "體驗從來未有的高速下載體驗",
    "眨眼間下載，令人驚嘆",
)

private fun buildContextualGreetings(isFirstTime: Boolean): List<String> {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val list = mutableListOf<String>()
    when (hour) {
        in 0..4 -> {
            list += listOf(
                "夜深人靜，早點休息",
                "還沒睡呀？",
                "深夜靈感時間？",
                "還有事情沒解決？",
                "安靜的夜晚，慢一點也沒關係",
            )
        }
        in 5..10 -> {
            list += listOf(
                "早上好！",
                "又是精神抖擻的一天！",
                "早安，今天想收藏點什麼？",
                "新的一天，從好心情開始",
                "還有事情沒解決？",
            )
        }
        in 11..13 -> {
            list += listOf(
                "中午好！",
                "吃飯了嗎？",
                "午休時間，放鬆一下吧",
                "還有事情沒解決？",
                "今天過得還順利嗎？",
            )
        }
        in 14..17 -> {
            list += listOf(
                "下午好！",
                "來杯咖啡提提神？",
                "發現什麼好東西了嗎？",
                "還有事情沒解決？",
                "忙碌之餘也別忘了喘口氣",
            )
        }
        else -> {
            list += listOf(
                "晚上好！",
                "吃飯了嗎？",
                "辛苦一天了，歇會兒吧",
                "今晚想看點什麼？",
                "還有事情沒解決？",
            )
        }
    }
    if (isFirstTime) {
        list += listOf(
            "第一次來？",
            "準備好下載第一支影片了嗎？",
            "把連結交給我吧",
        )
    }
    return list
}

@Composable
fun WusperDownloaderApp(viewModel: DownloaderViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val systemDark = isSystemInDarkTheme()
    val resolvedDark = when (uiState.settings.themePreference) {
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
        ThemePreference.SYSTEM -> systemDark
    }
    val themeMode = if (resolvedDark) GaiThemeMode.Dark else GaiThemeMode.Light
    val activeCustomColors = if (resolvedDark) uiState.settings.customDarkColors else uiState.settings.customLightColors

    val workspaceController = rememberGaiWorkspaceController(
        initialTheme = themeMode,
        initialState = GaiEnergyState.Idle,
    )

    LaunchedEffect(themeMode) {
        workspaceController.setTheme(themeMode)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !resolvedDark
            insetsController.isAppearanceLightNavigationBars = !resolvedDark
        }
    }


    var isSettingsOpen by remember { mutableStateOf(false) }
    var splashPlayedOnce by remember { mutableStateOf(false) }

    GaiTheme(
        themeMode = workspaceController.themeMode,
        customColors = activeCustomColors,
    ) {
        AnimatedContent(
            targetState = uiState.settings.uiDesignStyle,
            transitionSpec = {
                fadeIn(tween(320, easing = GaiMotion.EaseCalm))
                    .togetherWith(fadeOut(tween(240, easing = GaiMotion.EaseCalm)))
            },
            label = "uiDesignStyleSwitch",
        ) { designStyle ->
            when (designStyle) {
                UiDesignStyle.ORIGINAL -> {
                    WusperWorkspaceRoot(
                        viewModel = viewModel,
                        energyState = workspaceController.energyState,
                        onSetEnergyState = { workspaceController.setState(it) },
                        isSettingsOpen = isSettingsOpen,
                        onSetSettingsOpen = { isSettingsOpen = it },
                        skipSplash = splashPlayedOnce,
                        onSplashFinished = { splashPlayedOnce = true },
                    )
                }
                UiDesignStyle.LIQUID_GLASS -> {
                    LiquidGlassThemeProvider(
                        isDark = resolvedDark,
                        customColors = activeCustomColors,
                    ) {
                        LiquidGlassDownloaderApp(
                            viewModel = viewModel,
                            energyState = workspaceController.energyState,
                            onSetEnergyState = { workspaceController.setState(it) },
                            openSettingsInitially = isSettingsOpen,
                            onSettingsVisibilityChanged = { isSettingsOpen = it },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WusperWorkspaceRoot(
    viewModel: DownloaderViewModel,
    energyState: GaiEnergyState,
    onSetEnergyState: (GaiEnergyState) -> Unit,
    isSettingsOpen: Boolean,
    onSetSettingsOpen: (Boolean) -> Unit,
    skipSplash: Boolean,
    onSplashFinished: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = GaiTheme.colors
    val typography = GaiTheme.typography
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ -> }

    val directoryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        if (uri != null) {
            viewModel.setCustomSaveTreeUri(uri)
        }
    }

    var activeLoginPlatform by remember { mutableStateOf<LoginPlatform?>(null) }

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

    // Splash animation state: 0f = centered on Cream White, 1f = landed at top-left
    val splashProgress = remember { Animatable(if (skipSplash) 1f else 0f) }
    var splashDone by remember { mutableStateOf(skipSplash) }

    LaunchedEffect(Unit) {
        if (!skipSplash) {
            delay(140L)
            splashProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 680, easing = GaiMotion.EaseCalm),
            )
            splashDone = true
            onSplashFinished()
            ensureNotificationPermission()
        }
    }

    // Interactive composer halo boost: tap -> intense & fast spin for 3s -> smooth gradual decay
    val composerBoost = remember { Animatable(0f) }
    var composerBoostJob by remember { mutableStateOf<Job?>(null) }

    fun triggerComposerBoost() {
        composerBoostJob?.cancel()
        composerBoostJob = scope.launch {
            composerBoost.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 220, easing = GaiMotion.EaseCalm),
            )
            delay(3000L)
            composerBoost.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 1800, easing = GaiMotion.EaseCalm),
            )
        }
    }

    // Rotating input placeholder index (fade-out / fade-in every 3.2s)
    var placeholderIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(3200L)
            placeholderIndex = (placeholderIndex + 1) % RotatingPlaceholders.size
        }
    }

    // Contextual idle greeting (randomized on app open, randomized on tap)
    val isFirstTimeUser = uiState.history.isEmpty()
    var currentGreeting by remember {
        val pool = buildContextualGreetings(isFirstTime = isFirstTimeUser)
        mutableStateOf(pool[Random.nextInt(pool.size)])
    }

    fun pickNextGreeting() {
        val pool = buildContextualGreetings(isFirstTime = uiState.history.isEmpty())
        val candidates = pool.filterNot { it == currentGreeting }.ifEmpty { pool }
        currentGreeting = candidates[Random.nextInt(candidates.size)]
    }

    // UI states
    var isInputFocused by remember { mutableStateOf(false) }
    var isDrawerOpen by remember { mutableStateOf(false) }
    var isSpecWizardOpen by remember { mutableStateOf(false) }
    var fileErrorPair by remember { mutableStateOf<Pair<LocalDownloadRecord, String>?>(null) }

    // Measured exact screen coordinates
    var rootBounds by remember { mutableStateOf(Rect.Zero) }
    var inputTextBounds by remember { mutableStateOf(Rect.Zero) }
    var bottomBarBounds by remember { mutableStateOf(Rect.Zero) }
    var landedLogoBounds by remember { mutableStateOf(Rect.Zero) }

    // Submit choreography states
    var submitStage by remember { mutableStateOf(SubmitStage.Idle) }
    var flyingText by remember { mutableStateOf("") }
    var capturedTextBounds by remember { mutableStateOf(Rect.Zero) }
    var capturedBarTopY by remember { mutableStateOf(0f) }

    val textFlyProgress = remember { Animatable(0f) }
    val arrowFlyProgress = remember { Animatable(0f) }
    val capsuleMorphProgress = remember { Animatable(0f) }
    val capsuleRiseProgress = remember { Animatable(0f) }
    var showCoverSection by remember { mutableStateOf(false) }
    var showActionsRow by remember { mutableStateOf(false) }

    // Automatically dismiss the preview capsule when download completes!
    LaunchedEffect(uiState.completionEventId) {
        if (uiState.completionEventId > 0L && submitStage != SubmitStage.Idle) {
            val previewUrl = uiState.inspectResult?.resolvedUrl?.ifBlank { uiState.submittedUrlText }
                ?: uiState.submittedUrlText
            if (uiState.lastCompletedSourceUrl.isBlank() ||
                uiState.lastCompletedSourceUrl == previewUrl ||
                uiState.lastCompletedSourceUrl == uiState.submittedUrlText
            ) {
                showActionsRow = false
                delay(140L)
                showCoverSection = false
                delay(240L)
                submitStage = SubmitStage.Idle
                viewModel.cancelPreview()
            }
        }
    }

    LaunchedEffect(uiState.isInspecting, uiState.isWaitingDefaultProbe, uiState.activeTasks.size, isInputFocused, submitStage) {
        val next = when {
            uiState.isInspecting || uiState.isWaitingDefaultProbe -> GaiEnergyState.Thinking
            uiState.activeTasks.isNotEmpty() -> GaiEnergyState.Responding
            isInputFocused || submitStage != SubmitStage.Idle -> GaiEnergyState.Listening
            else -> GaiEnergyState.Idle
        }
        onSetEnergyState(next)
    }

    LaunchedEffect(uiState.bannerMessage) {
        if (uiState.bannerMessage != null) {
            delay(3200L)
            viewModel.clearBanner()
        }
    }

    fun triggerSubmitFlow(overrideUrl: String? = null) {
        val raw = (overrideUrl ?: uiState.urlInput).trim()
        if (raw.isEmpty()) {
            viewModel.showErrorBanner("請先貼上影片連結")
            return
        }
        triggerComposerBoost()
        capturedTextBounds = inputTextBounds
        capturedBarTopY = bottomBarBounds.top
        focusManager.clearFocus()

        val started = viewModel.submitAndInspect(raw)
        if (!started) return

        flyingText = raw
        showCoverSection = false
        showActionsRow = false

        scope.launch {
            textFlyProgress.snapTo(0f)
            arrowFlyProgress.snapTo(0f)
            capsuleMorphProgress.snapTo(0f)
            capsuleRiseProgress.snapTo(0f)

            submitStage = SubmitStage.TextFlyingOut
            textFlyProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = GaiMotion.EaseCalm),
            )
            delay(180L)

            submitStage = SubmitStage.ArrowDescending
            arrowFlyProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 580, easing = GaiMotion.EaseCalm),
            )

            submitStage = SubmitStage.ArrowMorphingToCapsule
            capsuleMorphProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 560, easing = GaiMotion.EaseCalm),
            )
            delay(100L)

            submitStage = SubmitStage.CapsuleRising
            capsuleRiseProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 580, easing = GaiMotion.EaseCalm),
            )

            submitStage = SubmitStage.ExpandedPreview
            delay(120L)
            showCoverSection = true
            delay(220L)
            showActionsRow = true
        }
    }

    LaunchedEffect(uiState.submittedUrlText) {
        if (uiState.submittedUrlText.isNotBlank() && submitStage == SubmitStage.Idle) {
            flyingText = uiState.submittedUrlText
            submitStage = SubmitStage.ExpandedPreview
            showCoverSection = true
            showActionsRow = true
        }
    }

    val activeFileError = fileErrorPair
    if (activeFileError != null) {
        FileLocationErrorPage(
            record = activeFileError.first,
            errorMessage = activeFileError.second,
            onBack = { fileErrorPair = null },
            onRedownload = { url -> triggerSubmitFlow(url) },
            onRemoveRecord = { id -> viewModel.removeHistoryItem(id) },
        )
        return
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgApp)
            .onGloballyPositioned { rootBounds = it.boundsInRoot() },
    ) {
        val screenWidth = maxWidth
        val screenHeight = maxHeight
        val isTablet = screenWidth >= 600.dp
        val contentMaxWidth = if (isTablet) 680.dp else screenWidth
        val density = LocalDensity.current

        val contentAlpha by animateFloatAsState(
            targetValue = if (splashProgress.value > 0.35f) 1f else 0f,
            animationSpec = tween(360, easing = GaiMotion.EaseCalm),
            label = "mainContentAlpha",
        )

        // 1. Main Workspace Content Layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .alpha(contentAlpha),
        ) {
            // Top-left Header: Menu Button + Landed App Logo anchor
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(GaiRadii.PillShape)
                        .background(colors.bgSurface)
                        .border(1.dp, colors.lineWhisper, GaiRadii.PillShape)
                        .clickable { isDrawerOpen = true },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "開啟最近下載選單",
                        tint = colors.inkPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                    if (uiState.activeTasks.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(7.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(GaiEnergySpectrum.Blue),
                        )
                    }
                }

                Spacer(
                    modifier = Modifier
                        .size(40.dp)
                        .onGloballyPositioned { landedLogoBounds = it.boundsInRoot() },
                )
            }

            // Transient Status Toast Banner (top-center)
            AnimatedVisibility(
                visible = uiState.bannerMessage != null,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(200)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp, start = 76.dp, end = 24.dp),
            ) {
                val msg = uiState.bannerMessage.orEmpty()
                GaiStatusBadge(
                    text = msg,
                    variant = if (uiState.isBannerError) GaiBadgeVariant.Error else GaiBadgeVariant.Ok,
                )
            }

            // Center / Upper-Middle Content Stage
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (isTablet) 32.dp else 22.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                // Idle Contextual Random Greeting (tap to swap randomly)
                AnimatedVisibility(
                    visible = submitStage == SubmitStage.Idle,
                    enter = fadeIn(tween(380, easing = GaiMotion.EaseCalm)),
                    exit = fadeOut(tween(220)),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(bottom = 96.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(GaiRadii.PanelShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { pickNextGreeting() },
                            )
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        AnimatedContent(
                            targetState = currentGreeting,
                            transitionSpec = {
                                fadeIn(tween(360, easing = GaiMotion.EaseCalm))
                                    .togetherWith(fadeOut(tween(240, easing = GaiMotion.EaseCalm)))
                            },
                            label = "idleGreetingSwap",
                        ) { greeting ->
                            BasicText(
                                text = greeting,
                                style = typography.heading1.copy(
                                    color = colors.inkPrimary,
                                    textAlign = TextAlign.Center,
                                    fontSize = if (isTablet) 34.sp else 28.sp,
                                    lineHeight = if (isTablet) 44.sp else 38.sp,
                                ),
                            )
                        }
                    }
                }

                // Expanded Video Preview Capsule
                AnimatedVisibility(
                    visible = submitStage == SubmitStage.ExpandedPreview,
                    enter = fadeIn(tween(240, easing = GaiMotion.EaseCalm)),
                    exit = fadeOut(tween(260, easing = GaiMotion.EaseCalm)),
                    modifier = Modifier
                        .padding(top = if (isTablet) 88.dp else 78.dp)
                        .widthIn(max = contentMaxWidth),
                ) {
                    VideoPreviewCapsule(
                        uiState = uiState,
                        showCoverSection = showCoverSection,
                        showActionsRow = showActionsRow,
                        onCancel = {
                            submitStage = SubmitStage.Idle
                            showCoverSection = false
                            showActionsRow = false
                            viewModel.cancelPreview()
                        },
                        onOpenSpecWizard = { isSpecWizardOpen = true },
                        onDownload = {
                            ensureNotificationPermission()
                            viewModel.startDownload()
                        },
                    )
                }
            }

            // Floating Bottom Rounded Rectangle Input Bar with Wide Feathered Rotating Halo + 3s Tap Boost
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(
                        start = if (isTablet) 32.dp else 18.dp,
                        end = if (isTablet) 32.dp else 18.dp,
                        bottom = if (isTablet) 34.dp else 26.dp,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                GaiFeatheredBorderHalo(
                    state = energyState,
                    cornerRadius = GaiRadii.Composer,
                    isFocused = isInputFocused,
                    boostLevel = composerBoost.value,
                    maxWidth = contentMaxWidth,
                    modifier = Modifier.onGloballyPositioned { bottomBarBounds = it.boundsInRoot() },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp)
                            .clip(GaiRadii.ComposerShape)
                            .background(colors.bgInput)
                            .border(1.dp, colors.lineWhisper, GaiRadii.ComposerShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { triggerComposerBoost() },
                            )
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        // Left Button: 貼上 (Paste) with icon
                        Row(
                            modifier = Modifier
                                .height(44.dp)
                                .clip(GaiRadii.PillShape)
                                .background(colors.bgSurface)
                                .clickable {
                                    triggerComposerBoost()
                                    val clipText = clipboard.getText()?.text?.trim().orEmpty()
                                    if (clipText.isNotEmpty()) {
                                        viewModel.updateUrlInput(clipText)
                                        viewModel.showInfoBanner("已貼上剪貼簿連結")
                                    } else {
                                        viewModel.showErrorBanner("剪貼簿目前為空")
                                    }
                                }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentPaste,
                                contentDescription = "貼上",
                                tint = colors.inkPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                            BasicText(
                                text = "貼上",
                                style = typography.button.copy(
                                    color = colors.inkPrimary,
                                    fontSize = 13.sp,
                                ),
                            )
                        }

                        // Center Input Field with Fade-in / Fade-out Rotating Grey Placeholders
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp)
                                .onGloballyPositioned { inputTextBounds = it.boundsInRoot() },
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (uiState.urlInput.isEmpty()) {
                                AnimatedContent(
                                    targetState = RotatingPlaceholders[placeholderIndex],
                                    transitionSpec = {
                                        fadeIn(tween(520, easing = GaiMotion.EaseCalm))
                                            .togetherWith(fadeOut(tween(420, easing = GaiMotion.EaseCalm)))
                                    },
                                    label = "rotatingPlaceholderFade",
                                ) { hint ->
                                    BasicText(
                                        text = hint,
                                        style = typography.body.copy(
                                            color = colors.inkTertiary,
                                            fontSize = 14.5.sp,
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            BasicTextField(
                                value = uiState.urlInput,
                                onValueChange = { viewModel.updateUrlInput(it) },
                                singleLine = true,
                                textStyle = typography.body.copy(color = colors.inkPrimary),
                                cursorBrush = SolidColor(GaiEnergySpectrum.Blue),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(onSend = { triggerSubmitFlow() }),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { focusState ->
                                        val wasFocused = isInputFocused
                                        isInputFocused = focusState.isFocused
                                        if (focusState.isFocused && !wasFocused) {
                                            triggerComposerBoost()
                                        }
                                    },
                            )
                        }

                        // Right Button: 送出 (Submit) with icon
                        val canSubmit = uiState.urlInput.isNotBlank()
                        Row(
                            modifier = Modifier
                                .height(44.dp)
                                .clip(GaiRadii.PillShape)
                                .background(if (canSubmit) colors.accentBlue else colors.bgSurface)
                                .clickable { triggerSubmitFlow() }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = "送出",
                                tint = if (canSubmit) colors.inkOnAccent else colors.inkSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                            BasicText(
                                text = "送出",
                                style = typography.button.copy(
                                    color = if (canSubmit) colors.inkOnAccent else colors.inkSecondary,
                                    fontSize = 13.sp,
                                ),
                            )
                        }
                    }
                }
            }
        }

        // 2. Organic Submit Choreography Overlay
        if (submitStage == SubmitStage.TextFlyingOut ||
            submitStage == SubmitStage.ArrowDescending ||
            submitStage == SubmitStage.ArrowMorphingToCapsule ||
            submitStage == SubmitStage.CapsuleRising
        ) {
            val screenWPx = with(density) { screenWidth.toPx() }
            val screenHPx = with(density) { screenHeight.toPx() }

            val realTextLeft = if (capturedTextBounds != Rect.Zero) {
                capturedTextBounds.left - rootBounds.left
            } else {
                screenWPx * 0.25f
            }
            val realTextCenterY = if (capturedTextBounds != Rect.Zero) {
                capturedTextBounds.center.y - rootBounds.top
            } else {
                screenHPx - with(density) { 86.dp.toPx() }
            }
            val realTextWidth = if (capturedTextBounds != Rect.Zero && capturedTextBounds.width > 40f) {
                capturedTextBounds.width
            } else {
                with(density) { 200.dp.toPx() }
            }

            val barTopLocal = if (capturedBarTopY > 0f) capturedBarTopY - rootBounds.top else (screenHPx - with(density) { 118.dp.toPx() })
            val pauseCenterY = barTopLocal - with(density) { 54.dp.toPx() }
            val upperMidCenterY = with(density) { (if (isTablet) 128.dp else 118.dp).toPx() }

            val targetPillW = with(density) { 276.dp.toPx() }.coerceAtMost(screenWPx - with(density) { 48.dp.toPx() })
            val targetLargeW = with(density) { (contentMaxWidth - 36.dp).coerceAtLeast(240.dp).toPx() }

            val flyP = textFlyProgress.value
            val morphP = capsuleMorphProgress.value
            val riseP = capsuleRiseProgress.value

            val currentLeftPx = when (submitStage) {
                SubmitStage.TextFlyingOut -> lerp(realTextLeft, (screenWPx - targetPillW) * 0.5f, flyP)
                SubmitStage.ArrowDescending, SubmitStage.ArrowMorphingToCapsule -> (screenWPx - targetPillW) * 0.5f
                SubmitStage.CapsuleRising -> lerp((screenWPx - targetPillW) * 0.5f, (screenWPx - targetLargeW) * 0.5f, riseP)
                else -> (screenWPx - targetLargeW) * 0.5f
            }
            val currentCenterYPx = when (submitStage) {
                SubmitStage.TextFlyingOut -> lerp(realTextCenterY, pauseCenterY, flyP)
                SubmitStage.ArrowDescending, SubmitStage.ArrowMorphingToCapsule -> pauseCenterY
                SubmitStage.CapsuleRising -> lerp(pauseCenterY, upperMidCenterY, riseP)
                else -> upperMidCenterY
            }
            val currentTextBoxWPx = when (submitStage) {
                SubmitStage.TextFlyingOut -> lerp(realTextWidth, targetPillW, flyP)
                SubmitStage.ArrowDescending, SubmitStage.ArrowMorphingToCapsule -> targetPillW
                SubmitStage.CapsuleRising -> lerp(targetPillW, targetLargeW, riseP)
                else -> targetLargeW
            }

            if (submitStage == SubmitStage.ArrowMorphingToCapsule || submitStage == SubmitStage.CapsuleRising) {
                val capMorph = if (submitStage == SubmitStage.CapsuleRising) 1f else morphP
                val capsuleWPx = if (submitStage == SubmitStage.CapsuleRising) {
                    lerp(targetPillW, targetLargeW, riseP)
                } else {
                    lerp(with(density) { 38.dp.toPx() }, targetPillW, capMorph)
                }
                val capsuleHPx = if (submitStage == SubmitStage.CapsuleRising) {
                    lerp(with(density) { 46.dp.toPx() }, with(density) { 66.dp.toPx() }, riseP)
                } else {
                    lerp(with(density) { 38.dp.toPx() }, with(density) { 46.dp.toPx() }, capMorph)
                }
                val capsuleCorner = if (submitStage == SubmitStage.CapsuleRising) {
                    lerp(999.dp, 28.dp, riseP)
                } else {
                    999.dp
                }
                val capsuleAlpha = (capMorph * 1.4f).coerceIn(0f, 1f)

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                ((screenWPx - capsuleWPx) * 0.5f).roundToInt(),
                                (currentCenterYPx - capsuleHPx * 0.5f).roundToInt(),
                            )
                        }
                        .width(with(density) { capsuleWPx.toDp() })
                        .height(with(density) { capsuleHPx.toDp() })
                        .alpha(capsuleAlpha)
                        .clip(RoundedCornerShape(capsuleCorner))
                        .background(colors.bgPanel)
                        .border(1.dp, colors.outline, RoundedCornerShape(capsuleCorner)),
                )
            }

            if (submitStage == SubmitStage.ArrowDescending || submitStage == SubmitStage.ArrowMorphingToCapsule) {
                val logoStartX = if (landedLogoBounds != Rect.Zero) landedLogoBounds.center.x - rootBounds.left else with(density) { 90.dp.toPx() }
                val logoStartY = if (landedLogoBounds != Rect.Zero) landedLogoBounds.center.y - rootBounds.top else with(density) { 64.dp.toPx() }
                val destX = screenWPx * 0.5f
                val destY = pauseCenterY

                val pArrow = arrowFlyProgress.value
                val arcX = sin(pArrow * Math.PI).toFloat() * with(density) { 42.dp.toPx() }
                val arrowX = lerp(logoStartX, destX, pArrow) + arcX
                val arrowY = lerp(logoStartY, destY, pArrow)

                val arrowAlpha = if (submitStage == SubmitStage.ArrowDescending) 1f else (1f - morphP * 1.6f).coerceIn(0f, 1f)
                val arrowScaleX = if (submitStage == SubmitStage.ArrowDescending) lerp(0.85f, 1.1f, pArrow) else lerp(1.1f, 2.2f, morphP)
                val arrowScaleY = if (submitStage == SubmitStage.ArrowDescending) lerp(0.85f, 1.1f, pArrow) else lerp(1.1f, 0.72f, morphP)

                if (arrowAlpha > 0.01f) {
                    WusperLogoArrowOnly(
                        color = colors.inkPrimary,
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (arrowX - 13.dp.toPx()).roundToInt(),
                                    (arrowY - 17.dp.toPx()).roundToInt(),
                                )
                            }
                            .size(26.dp)
                            .graphicsLayer {
                                alpha = arrowAlpha
                                scaleX = arrowScaleX
                                scaleY = arrowScaleY
                            },
                    )
                }
            }

            val textRowHeight = with(density) { 46.dp.toPx() }
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            currentLeftPx.roundToInt(),
                            (currentCenterYPx - textRowHeight * 0.5f).roundToInt(),
                        )
                    }
                    .width(with(density) { currentTextBoxWPx.toDp() })
                    .height(46.dp)
                    .padding(horizontal = if (submitStage == SubmitStage.TextFlyingOut) lerp(0.dp, 18.dp, flyP) else 18.dp),
                contentAlignment = if (submitStage == SubmitStage.TextFlyingOut && flyP < 0.35f) Alignment.CenterStart else Alignment.Center,
            ) {
                BasicText(
                    text = flyingText,
                    style = typography.body.copy(
                        color = colors.inkPrimary,
                        fontSize = lerp(16f, 14.5f, flyP).sp,
                        textAlign = if (submitStage == SubmitStage.TextFlyingOut && flyP < 0.35f) TextAlign.Start else TextAlign.Center,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // 3. Full-screen Cream White Splash Overlay + Vivid Center-to-Top-Left Flying App Logo
        val p = splashProgress.value
        val splashBgAlpha = (1f - (p * 1.45f)).coerceIn(0f, 1f)
        if (!splashDone || splashBgAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CreamWhiteCanvas.copy(alpha = splashBgAlpha)),
            )
        }

        val logoSize = lerp(124.dp, 38.dp, p)
        val startCenterX = with(density) { (screenWidth * 0.5f).toPx() }
        val startCenterY = with(density) { (screenHeight * 0.5f).toPx() }
        val endCenterX = with(density) { 90.dp.toPx() }
        val endCenterY = with(density) { 35.dp.toPx() }
        val arcLift = sin(p * Math.PI).toFloat() * with(density) { 28.dp.toPx() }
        val logoCenterX = lerp(startCenterX, endCenterX, p)
        val logoCenterY = lerp(startCenterY, endCenterY, p) - arcLift

        val logoColor by animateColorAsState(
            targetValue = if (p < 0.45f) Color(0xFF131313) else colors.inkPrimary,
            animationSpec = tween(320, easing = GaiMotion.EaseCalm),
            label = "logoColor",
        )
        val logoArrowAlpha by animateFloatAsState(
            targetValue = if (submitStage == SubmitStage.ArrowDescending || submitStage == SubmitStage.ArrowMorphingToCapsule) 0f else 1f,
            animationSpec = tween(260),
            label = "logoArrowAlpha",
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            WusperLogo(
                color = logoColor,
                arrowAlpha = logoArrowAlpha,
                modifier = Modifier
                    .offset {
                        val half = logoSize.toPx() * 0.5f
                        IntOffset(
                            (logoCenterX - half).roundToInt(),
                            (logoCenterY - half).roundToInt(),
                        )
                    }
                    .size(logoSize)
                    .graphicsLayer {
                        val pop = 1f + sin(p * Math.PI).toFloat() * 0.08f
                        scaleX = pop
                        scaleY = pop
                    },
            )
        }

        // 4. Left-to-Right Expanding Recent Downloads Drawer (Phone 100% / Tablet 30%)
        RecentDownloadsDrawer(
            visible = isDrawerOpen,
            isTablet = isTablet,
            screenWidth = screenWidth,
            activeTasks = uiState.activeTasks,
            history = uiState.history,
            ytDlpVersion = uiState.settings.ytDlpVersion,
            onClose = { isDrawerOpen = false },
            onOpenSettings = {
                isDrawerOpen = false
                onSetSettingsOpen(true)
            },
            onOpenRecord = { record ->
                val result = MediaSaver.openFileLocationOrFile(context, record)
                if (result.isFailure) {
                    isDrawerOpen = false
                    fileErrorPair = record to (result.exceptionOrNull()?.message ?: "無法開啟此檔案位置")
                } else {
                    isDrawerOpen = false
                }
            },
            onRemoveRecord = { id -> viewModel.removeHistoryItem(id) },
            onClearHistory = { viewModel.clearAllHistory() },
            onCancelTask = { taskId -> viewModel.cancelOrRemoveTask(taskId) },
        )

        // 4b. Full-Screen Settings Page
        if (isSettingsOpen) {
            SettingsScreen(
                settings = uiState.settings,
                isUpdatingYtDlp = uiState.isUpdatingYtDlp,
                isRefreshingCookies = uiState.isRefreshingCookies,
                ytDlpStatusMessage = uiState.ytDlpStatusMessage,
                isTablet = isTablet,
                onBack = { onSetSettingsOpen(false) },
                onOpenPlatformLogin = { platform -> activeLoginPlatform = platform },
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

        // 4c. Embedded In-App Platform Login Browser
        val loginPlatform = activeLoginPlatform
        if (loginPlatform != null) {
            PlatformLoginWebView(
                platform = loginPlatform,
                alreadyLoggedIn = uiState.settings.platformLogins[loginPlatform.id]?.loggedIn == true,
                onLoginDetected = { p ->
                    viewModel.onPlatformLoginCompleted(p)
                    activeLoginPlatform = null
                },
                onSignOut = { p -> viewModel.signOutPlatform(p) },
                onDismiss = { activeLoginPlatform = null },
            )
        }

        // 5. Spec Selection Guided Wizard Floating Modal
        if (isSpecWizardOpen) {
            SpecWizardModal(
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
    }
}
