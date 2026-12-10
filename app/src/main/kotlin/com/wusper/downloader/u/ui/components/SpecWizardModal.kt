package com.wusper.downloader.u.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wusper.downloader.u.ui.theme.GaiBadgeVariant
import com.wusper.downloader.u.ui.theme.GaiEnergyState
import com.wusper.downloader.u.ui.theme.GaiFeatheredBorderHalo
import com.wusper.downloader.u.ui.theme.GaiMotion
import com.wusper.downloader.u.ui.theme.GaiRadii
import com.wusper.downloader.u.ui.theme.GaiStatusBadge
import com.wusper.downloader.u.ui.theme.GaiTheme
import com.wusper.downloader.u.viewmodel.DownloaderUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 3-Step Guided Spec Selection Wizard floating modal (圓角浮窗).
 * - Gentle, unhurried, natural entrance & exit animations (EaseCalm, no jarring bounce).
 * - Step 1 & Step 2: bottom-right primary button is "下一步".
 * - Step 3: bottom-right primary button is "儲存".
 * - Bottom-left only shows "上一步" when on step 2 or 3.
 * - Wrapped in wide feathered rotating border halo; silently polls specs every 1s.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpecWizardModal(
    uiState: DownloaderUiState,
    isTablet: Boolean,
    onStartPolling: () -> Unit,
    onStopPolling: () -> Unit,
    onSave: (format: String, quality: String, ext: String, fps: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = GaiTheme.colors
    val typography = GaiTheme.typography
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

    // Gentle, slower, natural entrance & exit (520ms EaseCalm)
    var visibleState by remember { mutableStateOf(false) }
    var isClosing by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visibleState = true }

    fun dismissSmoothly(afterDismiss: () -> Unit = {}) {
        if (isClosing) return
        isClosing = true
        visibleState = false
        scope.launch {
            delay(300L)
            afterDismiss()
            onDismiss()
        }
    }

    val scrimAlpha by animateFloatAsState(
        targetValue = if (visibleState) 0.40f else 0f,
        animationSpec = tween(durationMillis = if (visibleState) 460 else 280, easing = GaiMotion.EaseCalm),
        label = "wizardScrimAlpha",
    )
    val modalAlpha by animateFloatAsState(
        targetValue = if (visibleState) 1f else 0f,
        animationSpec = tween(durationMillis = if (visibleState) 500 else 260, easing = GaiMotion.EaseCalm),
        label = "wizardModalAlpha",
    )
    val modalScale by animateFloatAsState(
        targetValue = if (visibleState) 1f else 0.91f,
        animationSpec = tween(durationMillis = if (visibleState) 540 else 280, easing = GaiMotion.EaseCalm),
        label = "wizardModalScale",
    )
    val modalLift by animateDpAsState(
        targetValue = if (visibleState) 0.dp else 30.dp,
        animationSpec = tween(durationMillis = if (visibleState) 540 else 280, easing = GaiMotion.EaseCalm),
        label = "wizardModalLift",
    )

    // Scrim: tap anywhere outside to gently dismiss
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = scrimAlpha))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { dismissSmoothly() },
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Floating Rounded Modal wrapped with Wide Feathered Rotating Border Halo
        GaiFeatheredBorderHalo(
            state = if (uiState.isProbingFormats) GaiEnergyState.Thinking else GaiEnergyState.Listening,
            cornerRadius = 28.dp,
            isFocused = true,
            maxWidth = if (isTablet) 540.dp else 460.dp,
            modifier = Modifier
                .padding(horizontal = if (isTablet) 48.dp else 20.dp, vertical = 24.dp)
                .graphicsLayer {
                    scaleX = modalScale
                    scaleY = modalScale
                    translationY = modalLift.toPx()
                    alpha = modalAlpha
                },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(colors.bgPanel)
                    .border(1.dp, colors.lineWhisper, RoundedCornerShape(28.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Clean Header (no probe count displayed)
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
                                .size(36.dp)
                                .clip(GaiRadii.PillShape)
                                .background(colors.accentBlue),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "規格選擇",
                                tint = colors.inkOnAccent,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        BasicText(
                            text = "規格選擇精靈",
                            style = typography.heading2.copy(color = colors.inkPrimary),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(GaiRadii.PillShape)
                            .background(colors.bgSurface)
                            .clickable { dismissSmoothly() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "關閉",
                            tint = colors.inkSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                // 3-Step Pill Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    WizardStepTab(
                        label = "1. 類型",
                        icon = Icons.Rounded.Movie,
                        active = currentStep == 0,
                        completed = currentStep > 0,
                        onClick = { currentStep = 0 },
                        modifier = Modifier.weight(1f),
                    )
                    WizardStepTab(
                        label = if (isAudioOnly) "2. 音質" else "2. 畫質",
                        icon = Icons.Rounded.HighQuality,
                        active = currentStep == 1,
                        completed = currentStep > 1,
                        onClick = { currentStep = 1 },
                        modifier = Modifier.weight(1f),
                    )
                    WizardStepTab(
                        label = "3. 格式",
                        icon = Icons.Rounded.Description,
                        active = currentStep == 2,
                        completed = false,
                        onClick = { currentStep = 2 },
                        modifier = Modifier.weight(1f),
                    )
                }

                // Step Content
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .clip(GaiRadii.TrayItemShape)
                        .background(colors.bgTray)
                        .border(1.dp, colors.lineWhisper, GaiRadii.TrayItemShape)
                        .padding(14.dp),
                ) {
                    AnimatedContent(
                        targetState = currentStep,
                        transitionSpec = {
                            val dir = if (targetState > initialState) 1 else -1
                            (slideInHorizontally(tween(260, easing = GaiMotion.EaseCalm)) { it / 3 * dir } + fadeIn(tween(220)))
                                .togetherWith(slideOutHorizontally(tween(200)) { -it / 3 * dir } + fadeOut(tween(160)))
                        },
                        label = "wizardStepContent",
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
                                        text = "第一步：選擇下載類型",
                                        style = typography.label.copy(color = colors.inkSecondary),
                                    )
                                    WizardOptionRow(
                                        title = "完整下載",
                                        subtitle = "包含畫面與音訊（預設）",
                                        icon = Icons.Rounded.Movie,
                                        selected = draftFormat == "default",
                                        onClick = { draftFormat = "default" },
                                    )
                                    WizardOptionRow(
                                        title = "僅音頻",
                                        subtitle = "只提取純音樂／人聲音軌",
                                        icon = Icons.Rounded.MusicNote,
                                        selected = draftFormat == "audio",
                                        onClick = { draftFormat = "audio" },
                                    )
                                    WizardOptionRow(
                                        title = "僅視頻",
                                        subtitle = "只保留無聲高畫質影像軌",
                                        icon = Icons.Rounded.Videocam,
                                        selected = draftFormat == "video",
                                        onClick = { draftFormat = "video" },
                                    )
                                }

                                1 -> {
                                    BasicText(
                                        text = if (isAudioOnly) "第二步：選擇音質" else "第二步：選擇畫質與幀率",
                                        style = typography.label.copy(color = colors.inkSecondary),
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        availableQualities.forEach { q ->
                                            val estSize = uiState.inspectResult?.formattedSizeFor(q).orEmpty()
                                            val label = if (estSize.isNotBlank()) "$q ($estSize)" else q
                                            WizardChoiceChip(
                                                text = label,
                                                icon = if (isAudioOnly) Icons.Rounded.MusicNote else Icons.Rounded.HighQuality,
                                                selected = draftQuality == q,
                                                onClick = { draftQuality = q },
                                            )
                                        }
                                    }

                                    if (!isAudioOnly) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        BasicText(
                                            text = "幀率優先（未選擇時預設 60fps 優先）",
                                            style = typography.label.copy(color = colors.inkSecondary),
                                        )
                                        val fpsChoices = remember(availableFps) {
                                            val base = listOf("auto", "60", "30")
                                            (base + availableFps).distinct()
                                        }
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            fpsChoices.forEach { f ->
                                                val label = if (f == "auto") "自動" else "${f}fps"
                                                WizardChoiceChip(
                                                    text = label,
                                                    icon = Icons.Rounded.Speed,
                                                    selected = draftFps == f,
                                                    onClick = { draftFps = f },
                                                )
                                            }
                                        }
                                    }
                                }

                                else -> {
                                    BasicText(
                                        text = if (isAudioOnly) "第三步：選擇音頻格式" else "第三步：選擇視頻格式",
                                        style = typography.label.copy(color = colors.inkSecondary),
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        availableExts.forEach { ext ->
                                            WizardChoiceChip(
                                                text = ext.uppercase(),
                                                icon = Icons.Rounded.Description,
                                                selected = draftExt == ext,
                                                onClick = { draftExt = ext },
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    GaiStatusBadge(
                                        text = "已選：${formatDisplayName(draftFormat)} · $draftQuality · ${draftExt.uppercase()}",
                                        variant = GaiBadgeVariant.Blue,
                                    )
                                }
                            }
                        }
                    }
                }

                // Footer: Left ONLY shows "上一步" when step > 0;
                // Bottom-Right shows "下一步" on steps 1 & 2, and "儲存" on step 3.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (currentStep > 0) {
                        WizardActionPill(
                            text = "上一步",
                            icon = Icons.Rounded.ArrowBack,
                            isPrimary = false,
                            onClick = { currentStep -= 1 },
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    if (currentStep < 2) {
                        WizardActionPill(
                            text = "下一步",
                            icon = Icons.Rounded.ArrowForward,
                            isPrimary = true,
                            onClick = { currentStep += 1 },
                        )
                    } else {
                        WizardActionPill(
                            text = "儲存",
                            icon = Icons.Rounded.Check,
                            isPrimary = true,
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
}

@Composable
private fun WizardStepTab(
    label: String,
    icon: ImageVector,
    active: Boolean,
    completed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = GaiTheme.colors
    val bg = when {
        active -> colors.accentBlue
        completed -> colors.okBg
        else -> colors.bgSurface
    }
    val fg = when {
        active -> colors.inkOnAccent
        completed -> colors.ok
        else -> colors.inkSecondary
    }
    Row(
        modifier = modifier
            .height(36.dp)
            .clip(GaiRadii.PillShape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = if (completed) Icons.Rounded.Check else icon,
            contentDescription = label,
            tint = fg,
            modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(5.dp))
        BasicText(
            text = label,
            style = GaiTheme.typography.chip.copy(color = fg, fontSize = 12.5.sp),
            maxLines = 1,
        )
    }
}

@Composable
private fun WizardOptionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = GaiTheme.colors
    val bg = if (selected) colors.accentBlue else colors.bgTrayCard
    val fg = if (selected) colors.inkOnAccent else colors.inkPrimary
    val sub = if (selected) colors.inkOnAccent.copy(alpha = 0.78f) else colors.inkSecondary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(GaiRadii.InputShape)
            .background(bg)
            .border(
                width = 1.dp,
                color = if (selected) Color.Transparent else colors.lineWhisper,
                shape = GaiRadii.InputShape,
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
            BasicText(
                text = title,
                style = GaiTheme.typography.button.copy(color = fg),
            )
            BasicText(
                text = subtitle,
                style = GaiTheme.typography.statCaption.copy(color = sub),
            )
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

@Composable
private fun WizardChoiceChip(
    text: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = GaiTheme.colors
    val bg = if (selected) colors.accentBlue else colors.bgTrayCard
    val fg = if (selected) colors.inkOnAccent else colors.inkPrimary

    Row(
        modifier = Modifier
            .height(36.dp)
            .clip(GaiRadii.PillShape)
            .background(bg)
            .border(
                width = 1.dp,
                color = if (selected) Color.Transparent else colors.lineWhisper,
                shape = GaiRadii.PillShape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = if (selected) Icons.Rounded.Check else icon,
            contentDescription = text,
            tint = fg,
            modifier = Modifier.size(15.dp),
        )
        BasicText(
            text = text,
            style = GaiTheme.typography.chip.copy(color = fg),
        )
    }
}

@Composable
private fun WizardActionPill(
    text: String,
    icon: ImageVector,
    isPrimary: Boolean,
    onClick: () -> Unit,
) {
    val colors = GaiTheme.colors
    val bg = if (isPrimary) colors.accentBlue else colors.bgSurface
    val fg = if (isPrimary) colors.inkOnAccent else colors.inkPrimary

    Row(
        modifier = Modifier
            .height(40.dp)
            .clip(GaiRadii.PillShape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            tint = fg,
            modifier = Modifier.size(18.dp),
        )
        BasicText(
            text = text,
            style = GaiTheme.typography.button.copy(
                color = fg,
                fontWeight = FontWeight.Medium,
            ),
        )
    }
}

fun formatDisplayName(format: String): String = when (format) {
    "audio" -> "僅音頻"
    "video" -> "僅視頻"
    else -> "完整下載"
}
