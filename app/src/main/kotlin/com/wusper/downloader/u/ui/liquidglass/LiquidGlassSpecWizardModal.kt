package com.wusper.downloader.u.ui.liquidglass

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.wusper.downloader.u.ui.components.formatDisplayName
import com.wusper.downloader.u.viewmodel.DownloaderUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiquidGlassSpecWizardModal(
    uiState: DownloaderUiState,
    isTablet: Boolean,
    onStartPolling: () -> Unit,
    onStopPolling: () -> Unit,
    onSave: (format: String, quality: String, ext: String, fps: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val p = LiquidGlassTheme.palette
    val typo = LiquidGlassTheme.typography
    val scope = rememberCoroutineScope()

    DisposableEffect(Unit) {
        onStartPolling()
        onDispose { onStopPolling() }
    }

    var currentStep by remember { mutableIntStateOf(0) }
    var draftFormat by remember { mutableStateOf(uiState.selectedFormat) }
    var draftQuality by remember { mutableStateOf(uiState.selectedQuality) }
    var draftExt by remember { mutableStateOf(uiState.selectedExt) }
    var draftFps by remember { mutableStateOf(uiState.selectedFps) }

    val isAudioOnly = draftFormat == "audio"
    val availableQualities = remember(uiState.inspectResult, uiState.options, isAudioOnly) {
        if (isAudioOnly) {
            uiState.inspectResult?.availableAudioQualities?.ifEmpty { uiState.options.audioQualities }
                ?: uiState.options.audioQualities
        } else {
            uiState.inspectResult?.availableVideoQualities?.ifEmpty { uiState.options.videoQualities }
                ?: uiState.options.videoQualities
        }
    }
    val availableFps = remember(uiState.inspectResult, uiState.options) {
        uiState.inspectResult?.availableFps?.ifEmpty {
            uiState.options.fpsOptions.map { it.value }
        } ?: uiState.options.fpsOptions.map { it.value }
    }
    val availableExts = remember(uiState.options, isAudioOnly) {
        if (isAudioOnly) uiState.options.audioExts.ifEmpty { listOf("mp3", "aac", "wav", "flac", "ogg") }
        else uiState.options.videoExts.ifEmpty { listOf("mp4", "webm", "mov", "avi") }
    }

    LaunchedEffect(isAudioOnly, availableQualities, availableExts) {
        if (draftQuality !in availableQualities) {
            draftQuality = if (!isAudioOnly && "1080p" in availableQualities) "1080p"
            else availableQualities.firstOrNull().orEmpty()
        }
        if (draftExt !in availableExts) {
            draftExt = availableExts.firstOrNull().orEmpty()
        }
    }

    var visible by remember { mutableStateOf(false) }
    var closing by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    fun dismissSmoothly(after: () -> Unit = {}) {
        if (closing) return
        closing = true
        visible = false
        scope.launch {
            delay(240L)
            after()
            onDismiss()
        }
    }

    val modalAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(240),
        label = "lgWizardAlpha",
    )
    val modalScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.90f,
        animationSpec = LiquidGlassMotion.DialogSpring,
        label = "lgWizardScale",
    )
    val modalLift by animateDpAsState(
        targetValue = if (visible) 0.dp else 28.dp,
        animationSpec = LiquidGlassMotion.LensSpringDp,
        label = "lgWizardLift",
    )

    GlassDialogSurface(onDismiss = { dismissSmoothly() }) {
        GlassCard(
            modifier = Modifier
                .padding(horizontal = if (isTablet) 48.dp else 18.dp, vertical = 24.dp)
                .widthIn(max = if (isTablet) 540.dp else 460.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = modalAlpha
                    scaleX = modalScale
                    scaleY = modalScale
                    translationY = modalLift.toPx()
                },
            cornerRadius = 32.dp,
            material = GlassMaterial.Elevated,
            contentPadding = 22.dp,
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .liquidGlassSurface(cornerRadius = 999.dp, material = GlassMaterial.Tinted),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "規格選擇",
                            tint = p.onAccent,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    BasicText(
                        text = "規格選擇",
                        style = typo.title.copy(color = p.inkPrimary),
                    )
                }

                GlassIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "關閉",
                    size = 36.dp,
                    iconSize = 18.dp,
                    onClick = { dismissSmoothly() },
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Traveling Lens 3-Step Tabs
            val stepTabs = remember(isAudioOnly) {
                listOf(
                    GlassTabItem("1. 類型", Icons.Rounded.Movie),
                    GlassTabItem(if (isAudioOnly) "2. 音質" else "2. 畫質", Icons.Rounded.HighQuality),
                    GlassTabItem("3. 格式", Icons.Rounded.Description),
                )
            }
            GlassTabs(
                items = stepTabs,
                selectedIndex = currentStep,
                onSelect = { currentStep = it },
                height = 42.dp,
                tintedLens = true,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Inner Glass Content Pane
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .liquidGlassSurface(cornerRadius = 22.dp, material = GlassMaterial.Clear)
                    .padding(14.dp),
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        val dir = if (targetState > initialState) 1 else -1
                        (slideInHorizontally(tween(240)) { it / 3 * dir } + fadeIn(tween(200)))
                            .togetherWith(slideOutHorizontally(tween(180)) { -it / 3 * dir } + fadeOut(tween(150)))
                    },
                    label = "lgWizardStep",
                ) { step ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        when (step) {
                            0 -> {
                                BasicText(
                                    text = "選擇下載類型",
                                    style = typo.label.copy(color = p.inkSecondary),
                                )
                                LgWizardOptionCard(
                                    title = "完整下載",
                                    subtitle = "包含畫面與音訊（預設）",
                                    icon = Icons.Rounded.Movie,
                                    selected = draftFormat == "default",
                                    onClick = { draftFormat = "default" },
                                )
                                LgWizardOptionCard(
                                    title = "僅音頻",
                                    subtitle = "只提取純音樂／人聲音軌",
                                    icon = Icons.Rounded.MusicNote,
                                    selected = draftFormat == "audio",
                                    onClick = { draftFormat = "audio" },
                                )
                                LgWizardOptionCard(
                                    title = "僅視頻",
                                    subtitle = "只保留無聲高畫質影像軌",
                                    icon = Icons.Rounded.Videocam,
                                    selected = draftFormat == "video",
                                    onClick = { draftFormat = "video" },
                                )
                            }

                            1 -> {
                                BasicText(
                                    text = if (isAudioOnly) "選擇音質" else "選擇畫質與幀率",
                                    style = typo.label.copy(color = p.inkSecondary),
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    availableQualities.forEach { q ->
                                        val est = uiState.inspectResult?.formattedSizeFor(q).orEmpty()
                                        val label = if (est.isNotBlank()) "$q ($est)" else q
                                        GlassButton(
                                            label = label,
                                            icon = if (draftQuality == q) Icons.Rounded.Check else if (isAudioOnly) Icons.Rounded.MusicNote else Icons.Rounded.HighQuality,
                                            material = if (draftQuality == q) GlassMaterial.Tinted else GlassMaterial.Clear,
                                            height = 38.dp,
                                            onClick = { draftQuality = q },
                                        )
                                    }
                                }
                                if (!isAudioOnly) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    BasicText(
                                        text = "幀率優先",
                                        style = typo.label.copy(color = p.inkSecondary),
                                    )
                                    val fpsChoices = remember(availableFps) {
                                        (listOf("auto", "60", "30") + availableFps).distinct()
                                    }
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        fpsChoices.forEach { f ->
                                            val label = if (f == "auto") "自動" else "${f}fps"
                                            GlassButton(
                                                label = label,
                                                icon = if (draftFps == f) Icons.Rounded.Check else Icons.Rounded.Speed,
                                                material = if (draftFps == f) GlassMaterial.Tinted else GlassMaterial.Clear,
                                                height = 36.dp,
                                                onClick = { draftFps = f },
                                            )
                                        }
                                    }
                                }
                            }

                            else -> {
                                BasicText(
                                    text = if (isAudioOnly) "選擇音頻格式" else "選擇視頻格式",
                                    style = typo.label.copy(color = p.inkSecondary),
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    availableExts.forEach { ext ->
                                        GlassButton(
                                            label = ext.uppercase(),
                                            icon = if (draftExt == ext) Icons.Rounded.Check else Icons.Rounded.Description,
                                            material = if (draftExt == ext) GlassMaterial.Tinted else GlassMaterial.Clear,
                                            height = 38.dp,
                                            onClick = { draftExt = ext },
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                GlassBadge(
                                    text = "已選：${formatDisplayName(draftFormat)} · $draftQuality · ${draftExt.uppercase()}",
                                    material = GlassMaterial.Tinted,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                if (currentStep > 0) {
                    GlassButton(
                        label = "上一步",
                        icon = Icons.Rounded.ArrowBack,
                        material = GlassMaterial.Clear,
                        height = 42.dp,
                        onClick = { currentStep -= 1 },
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                if (currentStep < 2) {
                    GlassButton(
                        label = "下一步",
                        icon = Icons.Rounded.ArrowForward,
                        material = GlassMaterial.Tinted,
                        height = 42.dp,
                        onClick = { currentStep += 1 },
                    )
                } else {
                    GlassButton(
                        label = "儲存規格",
                        icon = Icons.Rounded.Check,
                        material = GlassMaterial.Tinted,
                        height = 42.dp,
                        onClick = {
                            dismissSmoothly {
                                onSave(draftFormat, draftQuality, draftExt, draftFps)
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun LgWizardOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val p = LiquidGlassTheme.palette
    val typo = LiquidGlassTheme.typography
    val fg = if (selected) p.onAccent else p.inkPrimary
    val sub = if (selected) p.onAccent.copy(alpha = 0.85f) else p.inkSecondary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                cornerRadius = 18.dp,
                material = if (selected) GlassMaterial.Tinted else GlassMaterial.Frosted,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = fg,
            modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            BasicText(text = title, style = typo.button.copy(color = fg))
            BasicText(text = subtitle, style = typo.caption.copy(color = sub))
        }
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "已選擇",
                tint = fg,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
