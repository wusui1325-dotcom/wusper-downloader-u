package com.wusper.downloader.u.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wusper.downloader.u.model.ActiveDownloadTask
import com.wusper.downloader.u.model.LocalDownloadRecord
import com.wusper.downloader.u.model.formatBytes
import com.wusper.downloader.u.ui.theme.GaiBadgeVariant
import com.wusper.downloader.u.ui.theme.GaiMotion
import com.wusper.downloader.u.ui.theme.GaiRadii
import com.wusper.downloader.u.ui.theme.GaiStatusBadge
import com.wusper.downloader.u.ui.theme.GaiTheme
import com.wusper.downloader.u.ui.theme.WusperCreativeProgressBar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Left-to-right expanding Recent Downloads Menu Drawer with pinned Settings item at the bottom.
 * - Phone: 100% full screen width
 * - Tablet: 30% screen width (min 300.dp)
 */
@Composable
fun RecentDownloadsDrawer(
    visible: Boolean,
    isTablet: Boolean,
    screenWidth: Dp,
    activeTasks: List<ActiveDownloadTask>,
    history: List<LocalDownloadRecord>,
    ytDlpVersion: String,
    onClose: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenRecord: (LocalDownloadRecord) -> Unit,
    onRemoveRecord: (String) -> Unit,
    onClearHistory: () -> Unit,
    onCancelTask: (String) -> Unit,
) {
    val colors = GaiTheme.colors
    val typography = GaiTheme.typography
    val drawerWidth = if (isTablet) (screenWidth * 0.30f).coerceAtLeast(300.dp) else screenWidth

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(240, easing = GaiMotion.EaseCalm)),
            exit = fadeOut(tween(200, easing = GaiMotion.EaseCalm)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (isTablet) 0.32f else 0.16f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClose,
                    ),
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInHorizontally(
                animationSpec = tween(GaiMotion.SidebarCollapseMs, easing = GaiMotion.EaseCalm),
                initialOffsetX = { -it },
            ),
            exit = slideOutHorizontally(
                animationSpec = tween(260, easing = GaiMotion.EaseCalm),
                targetOffsetX = { -it },
            ),
        ) {
            Column(
                modifier = Modifier
                    .width(drawerWidth)
                    .fillMaxHeight()
                    .background(colors.bgSidebar)
                    .border(
                        width = if (isTablet) 1.dp else 0.dp,
                        color = if (isTablet) colors.lineWhisper else Color.Transparent,
                    )
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                // Drawer Header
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
                                imageVector = Icons.Rounded.History,
                                contentDescription = "最近下載",
                                tint = colors.inkOnAccent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column {
                            BasicText(
                                text = "最近下載",
                                style = typography.heading2.copy(color = colors.inkPrimary),
                            )
                            BasicText(
                                text = "共 ${history.size} 筆紀錄",
                                style = typography.statCaption.copy(color = colors.inkSecondary),
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (history.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(GaiRadii.PillShape)
                                    .background(colors.bgSurface)
                                    .clickable(onClick = onClearHistory),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "清除全部紀錄",
                                    tint = colors.inkSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(GaiRadii.PillShape)
                                .background(colors.bgSurface)
                                .clickable(onClick = onClose),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "關閉選單",
                                tint = colors.inkPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (activeTasks.isEmpty() && history.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(GaiRadii.PillShape)
                                    .background(colors.bgSurface),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DownloadDone,
                                    contentDescription = null,
                                    tint = colors.inkTertiary,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            BasicText(
                                text = "尚無最近下載紀錄",
                                style = typography.body.copy(color = colors.inkSecondary),
                            )
                            BasicText(
                                text = "下載完成的媒體將顯示於此",
                                style = typography.statCaption.copy(color = colors.inkTertiary),
                            )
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
                                    style = typography.label.copy(color = colors.inkSecondary),
                                    modifier = Modifier.padding(vertical = 4.dp),
                                )
                            }
                            items(activeTasks, key = { "active_${it.taskId}" }) { task ->
                                ActiveTaskDrawerRow(
                                    task = task,
                                    onCancel = { onCancelTask(task.taskId) },
                                )
                            }
                        }

                        if (history.isNotEmpty()) {
                            item {
                                BasicText(
                                    text = "已完成",
                                    style = typography.label.copy(color = colors.inkSecondary),
                                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                                )
                            }
                            items(history, key = { it.id }) { record ->
                                RecentDownloadItemRow(
                                    record = record,
                                    onClick = { onOpenRecord(record) },
                                    onDelete = { onRemoveRecord(record.id) },
                                )
                            }
                        }
                    }
                }

                // Pinned Bottom Settings Entry
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(GaiRadii.TrayItemShape)
                        .background(colors.bgTrayCard)
                        .border(1.dp, colors.lineWhisper, GaiRadii.TrayItemShape)
                        .clickable(onClick = onOpenSettings)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(GaiRadii.PillShape)
                            .background(colors.accentBlue),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "設定",
                            tint = colors.inkOnAccent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        BasicText(
                            text = "設定",
                            style = typography.button.copy(color = colors.inkPrimary),
                        )
                        BasicText(
                            text = if (ytDlpVersion.isNotBlank()) "登入 · 主題 · yt-dlp $ytDlpVersion" else "登入 · 內核更新 · 主題 · 下載設定",
                            style = typography.statCaption.copy(color = colors.inkSecondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = colors.inkTertiary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveTaskDrawerRow(
    task: ActiveDownloadTask,
    onCancel: () -> Unit,
) {
    val colors = GaiTheme.colors
    val typography = GaiTheme.typography

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(GaiRadii.TrayItemShape)
            .background(colors.bgTrayCard)
            .border(1.dp, colors.lineWhisper, GaiRadii.TrayItemShape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BasicText(
                text = task.title,
                style = typography.button.copy(color = colors.inkPrimary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(GaiRadii.PillShape)
                    .background(colors.errorBg)
                    .clickable(onClick = onCancel),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "取消任務",
                    tint = colors.error,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
        BasicText(
            text = task.stage,
            style = typography.statCaption.copy(color = colors.inkSecondary),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        WusperCreativeProgressBar(
            progress = if (task.isSavingLocally) task.localSaveProgress else task.progress,
            height = 10.dp,
        )
    }
}

@Composable
private fun RecentDownloadItemRow(
    record: LocalDownloadRecord,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = GaiTheme.colors
    val typography = GaiTheme.typography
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
            .clip(GaiRadii.TrayItemShape)
            .background(colors.bgTrayCard)
            .border(1.dp, colors.lineWhisper, GaiRadii.TrayItemShape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(GaiRadii.IconBadgeShape)
                .background(colors.accentBlue),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = typeIcon,
                contentDescription = null,
                tint = colors.inkOnAccent,
                modifier = Modifier.size(20.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            BasicText(
                text = record.title.ifBlank { record.filename },
                style = typography.button.copy(color = colors.inkPrimary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            BasicText(
                text = "${record.quality} · ${record.ext.uppercase()} · ${formatBytes(record.fileSizeBytes)} · $timeText",
                style = typography.statCaption.copy(color = colors.inkSecondary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Icon(
            imageVector = Icons.Rounded.FolderOpen,
            contentDescription = "開啟檔案位置",
            tint = colors.blueInk,
            modifier = Modifier.size(19.dp),
        )

        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(GaiRadii.PillShape)
                .background(colors.bgSurface)
                .clickable(onClick = onDelete),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "移除紀錄",
                tint = colors.inkTertiary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
fun FileLocationErrorPage(
    record: LocalDownloadRecord,
    errorMessage: String,
    onBack: () -> Unit,
    onRedownload: (String) -> Unit,
    onRemoveRecord: (String) -> Unit,
) {
    val colors = GaiTheme.colors
    val typography = GaiTheme.typography

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgApp)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .height(40.dp)
                .clip(GaiRadii.PillShape)
                .background(colors.bgSurface)
                .clickable(onClick = onBack)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.ArrowBack,
                contentDescription = "返回",
                tint = colors.inkPrimary,
                modifier = Modifier.size(18.dp),
            )
            BasicText(
                text = "返回",
                style = typography.button.copy(color = colors.inkPrimary),
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .clip(GaiRadii.PanelShape)
                .background(colors.bgPanel)
                .border(1.dp, colors.lineWhisper, GaiRadii.PanelShape)
                .padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(GaiRadii.PillShape)
                    .background(colors.errorBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = "錯誤",
                    tint = colors.error,
                    modifier = Modifier.size(30.dp),
                )
            }

            GaiStatusBadge(text = "無法開啟檔案位置", variant = GaiBadgeVariant.Error)

            BasicText(
                text = record.title.ifBlank { record.filename },
                style = typography.heading2.copy(color = colors.inkPrimary),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            BasicText(
                text = errorMessage,
                style = typography.lead.copy(color = colors.inkSecondary, fontSize = 14.sp),
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .height(42.dp)
                        .clip(GaiRadii.PillShape)
                        .background(colors.bgSurface)
                        .clickable {
                            onRemoveRecord(record.id)
                            onBack()
                        }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "移除紀錄",
                        tint = colors.inkPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                    BasicText(
                        text = "移除紀錄",
                        style = typography.button.copy(color = colors.inkPrimary),
                    )
                }

                if (record.sourceUrl.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .height(42.dp)
                            .clip(GaiRadii.PillShape)
                            .background(colors.accentBlue)
                            .clickable {
                                onBack()
                                onRedownload(record.sourceUrl)
                            }
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "重新下載",
                            tint = colors.inkOnAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        BasicText(
                            text = "重新下載",
                            style = typography.button.copy(color = colors.inkOnAccent),
                        )
                    }
                }
            }
        }
    }
}
