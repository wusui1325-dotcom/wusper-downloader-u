package com.wusper.downloader.u.ui.components

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.wusper.downloader.u.ui.theme.GaiBadgeVariant
import com.wusper.downloader.u.ui.theme.WusperCreativeProgressBar
import com.wusper.downloader.u.ui.theme.GaiEnergyDot
import com.wusper.downloader.u.ui.theme.GaiEnergySpectrum
import com.wusper.downloader.u.ui.theme.GaiMotion
import com.wusper.downloader.u.ui.theme.GaiRadii
import com.wusper.downloader.u.ui.theme.GaiStatusBadge
import com.wusper.downloader.u.ui.theme.GaiTheme
import com.wusper.downloader.u.viewmodel.DownloaderUiState

/**
 * Expanded Video Preview Capsule in the upper-middle area of the screen.
 */
@Composable
fun VideoPreviewCapsule(
    uiState: DownloaderUiState,
    showCoverSection: Boolean,
    showActionsRow: Boolean,
    onCancel: () -> Unit,
    onOpenSpecWizard: () -> Unit,
    onDownload: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = GaiTheme.colors
    val typography = GaiTheme.typography

    val displayTitle = when {
        uiState.inspectResult?.title?.isNotBlank() == true -> uiState.inspectResult.title
        uiState.inspectError != null -> "解析失敗"
        else -> uiState.submittedUrlText
    }
    val durationText = uiState.inspectResult?.durationDisplay().orEmpty()
    val specSummary = if (uiState.userCustomizedSpec) {
        "${uiState.selectedQuality}·${uiState.selectedExt.uppercase()}"
    } else {
        "預設 1080p60"
    }

    // Decode authenticated thumbnail bytes cleanly into ImageBitmap
    val decodedThumbnail = remember(uiState.thumbnailBytes) {
        val bytes = uiState.thumbnailBytes
        if (bytes != null && bytes.isNotEmpty()) {
            try {
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            } catch (_: Throwable) {
                null
            }
        } else null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(colors.bgPanel)
            .border(1.dp, colors.outline, RoundedCornerShape(28.dp))
            .animateContentSize(animationSpec = tween(380, easing = GaiMotion.EaseCalm))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Title header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            GaiEnergyDot(
                color = when {
                    uiState.inspectError != null -> GaiEnergySpectrum.Coral
                    uiState.isInspecting -> GaiEnergySpectrum.Blue
                    else -> GaiEnergySpectrum.Mint
                },
                size = 8.dp,
            )
            AnimatedContent(
                targetState = displayTitle,
                transitionSpec = {
                    fadeIn(tween(260, easing = GaiMotion.EaseCalm))
                        .togetherWith(fadeOut(tween(180)))
                },
                modifier = Modifier.weight(1f),
                label = "capsuleTitleMorph",
            ) { title ->
                BasicText(
                    text = title,
                    style = typography.heading2.copy(
                        color = colors.inkPrimary,
                        lineHeight = 24.sp,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (durationText.isNotBlank()) {
                GaiStatusBadge(text = durationText, variant = GaiBadgeVariant.Blue)
            }
        }

        // 2. Video Cover Thumbnail expanding downward below title
        AnimatedVisibility(
            visible = showCoverSection,
            enter = expandVertically(
                animationSpec = tween(420, easing = GaiMotion.EaseCalm),
                expandFrom = Alignment.Top,
            ) + fadeIn(tween(300)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.bgSurface)
                    .border(1.dp, colors.lineWhisper, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    decodedThumbnail != null -> {
                        Image(
                            bitmap = decodedThumbnail,
                            contentDescription = displayTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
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
                                tint = colors.error,
                                modifier = Modifier.size(30.dp),
                            )
                            BasicText(
                                text = uiState.inspectError,
                                style = typography.statCaption.copy(color = colors.error),
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    !uiState.isThumbnailLoading && uiState.thumbnailUrl.isNotBlank() -> {
                        // Secondary fallback via Coil if direct byte fetch returned null
                        AsyncImage(
                            model = uiState.thumbnailUrl,
                            contentDescription = displayTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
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
                                tint = colors.inkTertiary,
                                modifier = Modifier.size(30.dp),
                            )
                            BasicText(
                                text = if (uiState.isInspecting || uiState.isThumbnailLoading) "正在載入影片封面..." else "無封面預覽",
                                style = typography.statCaption.copy(color = colors.inkSecondary),
                            )
                        }
                    }
                }
            }
        }

        // 3. One row expanding downward below cover with 3 icon buttons:
        //    [1] 取消  [2] 規格選擇  [3] 下載
        AnimatedVisibility(
            visible = showActionsRow,
            enter = expandVertically(
                animationSpec = tween(360, easing = GaiMotion.EaseCalm),
                expandFrom = Alignment.Top,
            ) + fadeIn(tween(260)),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CapsuleActionButton(
                        label = "取消",
                        icon = Icons.Rounded.Close,
                        background = colors.bgSurface,
                        contentColor = colors.inkPrimary,
                        onClick = onCancel,
                        modifier = Modifier.weight(0.85f),
                    )

                    CapsuleActionButton(
                        label = if (uiState.userCustomizedSpec) specSummary else "規格選擇",
                        icon = Icons.Rounded.Tune,
                        background = colors.bgSurface,
                        contentColor = colors.inkPrimary,
                        onClick = onOpenSpecWizard,
                        modifier = Modifier.weight(1.15f),
                    )

                    CapsuleActionButton(
                        label = if (uiState.isWaitingDefaultProbe) "探測中..." else "下載",
                        icon = if (uiState.isWaitingDefaultProbe) Icons.Rounded.HourglassTop else Icons.Rounded.Download,
                        background = colors.accentBlue,
                        contentColor = colors.inkOnAccent,
                        onClick = onDownload,
                        enabled = !uiState.isWaitingDefaultProbe && uiState.inspectError == null,
                        modifier = Modifier.weight(1f),
                    )
                }

                val matchingTask = uiState.activeTasks.firstOrNull {
                    it.sourceUrl == uiState.inspectResult?.resolvedUrl ||
                        it.sourceUrl == uiState.submittedUrlText
                }
                if (matchingTask != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BasicText(
                                text = matchingTask.stage,
                                style = typography.statCaption.copy(color = colors.inkSecondary),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            val pct = if (matchingTask.isSavingLocally) {
                                (matchingTask.localSaveProgress * 100).toInt()
                            } else {
                                (matchingTask.progress * 100).toInt()
                            }
                            BasicText(
                                text = "$pct%",
                                style = typography.label.copy(color = colors.blueInk),
                            )
                        }
                        WusperCreativeProgressBar(
                            progress = if (matchingTask.isSavingLocally) matchingTask.localSaveProgress else matchingTask.progress,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CapsuleActionButton(
    label: String,
    icon: ImageVector,
    background: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(
        modifier = modifier
            .height(44.dp)
            .clip(GaiRadii.PillShape)
            .background(if (enabled) background else background.copy(alpha = 0.55f))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (enabled) contentColor else contentColor.copy(alpha = 0.55f),
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        BasicText(
            text = label,
            style = GaiTheme.typography.button.copy(
                color = if (enabled) contentColor else contentColor.copy(alpha = 0.55f),
                fontSize = 13.5.sp,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
