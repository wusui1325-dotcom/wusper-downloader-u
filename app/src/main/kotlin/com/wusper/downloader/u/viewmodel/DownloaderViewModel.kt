package com.wusper.downloader.u.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.wusper.downloader.u.WusperApp
import com.wusper.downloader.u.engine.LocalYtDlpEngine
import com.wusper.downloader.u.model.ActiveDownloadTask
import com.wusper.downloader.u.model.AppSettings
import com.wusper.downloader.u.model.AudioCodecPref
import com.wusper.downloader.u.model.CustomThemeColors
import com.wusper.downloader.u.model.DanmakuEncoding
import com.wusper.downloader.u.model.DanmakuFps
import com.wusper.downloader.u.model.InspectResponse
import com.wusper.downloader.u.model.LocalDownloadRecord
import com.wusper.downloader.u.model.LoginPlatform
import com.wusper.downloader.u.model.OptionsResponse
import com.wusper.downloader.u.model.ThemePreference
import com.wusper.downloader.u.model.UiDesignStyle
import com.wusper.downloader.u.model.VideoCodecPref
import com.wusper.downloader.u.model.YtDlpChannelPref
import com.wusper.downloader.u.service.DownloadForegroundService
import com.wusper.downloader.u.storage.AppSettingsStore
import com.wusper.downloader.u.storage.CookieRefreshManager
import com.wusper.downloader.u.storage.DownloadHistoryStore
import com.wusper.downloader.u.storage.MediaSaver
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

data class DownloaderUiState(
    val urlInput: String = "",
    val submittedUrlText: String = "",
    val options: OptionsResponse = OptionsResponse.fallback(),
    val isBootstrapping: Boolean = true,
    val isInspecting: Boolean = false,
    val inspectResult: InspectResponse? = null,
    val inspectError: String? = null,
    val thumbnailUrl: String = "",
    val thumbnailBytes: ByteArray? = null,
    val isThumbnailLoading: Boolean = false,
    val selectedFormat: String = "default",
    val selectedQuality: String = "1080p",
    val selectedExt: String = "mp4",
    val selectedFps: String = "60",
    val userCustomizedSpec: Boolean = false,
    val isProbingFormats: Boolean = false,
    val probeCompleted: Boolean = false,
    val probePollCount: Int = 0,
    val isWaitingDefaultProbe: Boolean = false,
    val activeTasks: List<ActiveDownloadTask> = emptyList(),
    val history: List<LocalDownloadRecord> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val isUpdatingYtDlp: Boolean = false,
    val isRefreshingCookies: Boolean = false,
    val ytDlpStatusMessage: String = "",
    val bannerMessage: String? = null,
    val isBannerError: Boolean = false,
    val completionEventId: Long = 0L,
    val lastCompletedSourceUrl: String = "",
)

class DownloaderViewModel(application: Application) : AndroidViewModel(application) {

    private val historyStore = DownloadHistoryStore(application)
    private val settingsStore = AppSettingsStore(application)
    private val localEngine = LocalYtDlpEngine(application, settingsStore)

    private val _uiState = MutableStateFlow(
        DownloaderUiState(
            history = historyStore.loadHistory(),
            settings = settingsStore.load(),
        )
    )
    val uiState: StateFlow<DownloaderUiState> = _uiState.asStateFlow()

    private val taskJobs = mutableMapOf<String, Job>()
    private var inspectJob: Job? = null
    private var specWizardPollJob: Job? = null

    init {
        DownloadForegroundService.ensureChannels(application)
        bootstrapLocalEngine()
    }

    private fun bootstrapLocalEngine() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBootstrapping = true) }
            val ready = localEngine.ensureReady()
            val ver = if (ready) localEngine.getInstalledVersion() else "初始化失敗"
            val updated = settingsStore.load().copy(ytDlpVersion = ver)
            settingsStore.save(updated)
            _uiState.update {
                it.copy(
                    isBootstrapping = false,
                    settings = updated,
                )
            }

            // Silently refresh any logged-in platform cookies older than 30 minutes on startup
            launch {
                val summary = CookieRefreshManager.refreshAllLoggedIn(
                    context = getApplication(),
                    settingsStore = settingsStore,
                    onlyIfStaleMs = 30L * 60L * 1000L,
                )
                if (summary.refreshedCount > 0) {
                    val latestSettings = settingsStore.load()
                    _uiState.update { it.copy(settings = latestSettings) }
                }
            }

            // If auto-update is enabled and >= 1 hour since last check, silently check in background
            val now = System.currentTimeMillis()
            if (ready && updated.autoUpdateYtDlp && (now - updated.lastYtDlpCheckMs) >= ONE_HOUR_MS) {
                launch {
                    checkAndUpdateYtDlp(manual = false)
                }
            }
        }
    }

    fun updateUrlInput(text: String) {
        _uiState.update { it.copy(urlInput = text) }
    }

    fun handleSharedText(sharedText: String) {
        if (sharedText.isBlank()) return
        _uiState.update { it.copy(urlInput = sharedText) }
        submitAndInspect(sharedText)
    }

    fun clearBanner() {
        _uiState.update { it.copy(bannerMessage = null, isBannerError = false) }
    }

    fun showInfoBanner(msg: String) {
        _uiState.update { it.copy(bannerMessage = msg, isBannerError = false) }
    }

    fun showErrorBanner(msg: String) {
        _uiState.update { it.copy(bannerMessage = msg, isBannerError = true) }
    }

    // ─── Settings Mutations ────────────────────────────────────────────────────

    private fun mutateSettings(transform: (AppSettings) -> AppSettings) {
        val next = transform(_uiState.value.settings)
        settingsStore.save(next)
        _uiState.update { it.copy(settings = next) }
    }

    fun onPlatformLoginCompleted(platform: LoginPlatform) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = settingsStore.exportPlatformCookiesFromWebView(platform)
            val refreshed = settingsStore.load()
            withContext(Dispatchers.Main) {
                _uiState.update {
                    it.copy(
                        settings = refreshed,
                        bannerMessage = if (ok) "${platform.displayName} 登入狀態已儲存至本機" else "尚未偵測到 ${platform.displayName} 登入憑證",
                        isBannerError = !ok,
                    )
                }
            }
        }
    }

    fun refreshAllPlatformCookies() {
        if (_uiState.value.isRefreshingCookies) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshingCookies = true) }
            val summary = CookieRefreshManager.refreshAllLoggedIn(
                context = getApplication(),
                settingsStore = settingsStore,
                onlyIfStaleMs = 0L,
            )
            val refreshed = settingsStore.load()
            _uiState.update {
                it.copy(
                    isRefreshingCookies = false,
                    settings = refreshed,
                    bannerMessage = summary.message,
                    isBannerError = summary.totalLoggedIn == 0,
                )
            }
        }
    }

    fun signOutPlatform(platform: LoginPlatform) {
        viewModelScope.launch(Dispatchers.IO) {
            settingsStore.clearPlatformLogin(platform)
            val refreshed = settingsStore.load()
            withContext(Dispatchers.Main) {
                _uiState.update {
                    it.copy(
                        settings = refreshed,
                        bannerMessage = "已清除 ${platform.displayName} 本地登入憑證",
                        isBannerError = false,
                    )
                }
            }
        }
    }

    fun setAutoUpdateYtDlp(enabled: Boolean) {
        mutateSettings { it.copy(autoUpdateYtDlp = enabled) }
        WusperApp.syncHourlyYtDlpUpdateSchedule(getApplication(), enabled)
    }

    fun setYtDlpChannel(channel: YtDlpChannelPref) {
        mutateSettings { it.copy(ytDlpChannel = channel) }
    }

    fun checkAndUpdateYtDlp(manual: Boolean = true) {
        if (_uiState.value.isUpdatingYtDlp) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isUpdatingYtDlp = true,
                    ytDlpStatusMessage = "正在檢查 yt-dlp 更新...",
                )
            }
            val outcome = localEngine.updateYtDlp(_uiState.value.settings.ytDlpChannel)
            val refreshed = settingsStore.load()
            _uiState.update {
                it.copy(
                    isUpdatingYtDlp = false,
                    settings = refreshed,
                    ytDlpStatusMessage = outcome.message,
                    bannerMessage = if (manual || outcome.updated) outcome.message else it.bannerMessage,
                    isBannerError = if (manual) !outcome.success else it.isBannerError,
                )
            }
        }
    }

    fun setUiDesignStyle(style: UiDesignStyle) {
        mutateSettings { it.copy(uiDesignStyle = style) }
    }

    fun setThemePreference(pref: ThemePreference) {
        mutateSettings { it.copy(themePreference = pref) }
    }

    fun updateCustomColors(isDark: Boolean, transform: (CustomThemeColors) -> CustomThemeColors) {
        mutateSettings { cur ->
            if (isDark) cur.copy(customDarkColors = transform(cur.customDarkColors))
            else cur.copy(customLightColors = transform(cur.customLightColors))
        }
    }

    fun resetAllCustomColors() {
        mutateSettings {
            it.copy(
                customLightColors = CustomThemeColors(),
                customDarkColors = CustomThemeColors(),
            )
        }
        showInfoBanner("已重設為預設配色")
    }

    fun setCustomSaveTreeUri(uri: Uri) {
        val app = getApplication<Application>()
        runCatching {
            app.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        }
        val docName = runCatching { DocumentFile.fromTreeUri(app, uri)?.name }.getOrNull()
        val display = docName?.takeIf { it.isNotBlank() }?.let { "自訂資料夾 / $it" }
            ?: uri.lastPathSegment
            ?: "自訂資料夾"
        mutateSettings {
            it.copy(
                customSaveTreeUri = uri.toString(),
                customSaveDisplayPath = display,
            )
        }
        showInfoBanner("已更新預設儲存位置：$display")
    }

    fun resetDefaultSaveLocation() {
        mutateSettings {
            it.copy(
                customSaveTreeUri = "",
                customSaveDisplayPath = "Downloads/WusperDownloaderU",
            )
        }
        showInfoBanner("已恢復預設儲存位置：Downloads/WusperDownloaderU")
    }

    fun setPreferredVideoCodec(pref: VideoCodecPref) = mutateSettings { it.copy(preferredVideoCodec = pref) }
    fun setPreferredAudioCodec(pref: AudioCodecPref) = mutateSettings { it.copy(preferredAudioCodec = pref) }
    fun setMaxConcurrentConnections(count: Int) = mutateSettings { it.copy(maxConcurrentConnections = count.coerceIn(1, 16)) }
    fun setDownloadSubtitles(enabled: Boolean) = mutateSettings { it.copy(downloadSubtitles = enabled) }
    fun setSaveThumbnail(enabled: Boolean) = mutateSettings { it.copy(saveThumbnail = enabled) }
    fun setEmbedMetadata(enabled: Boolean) = mutateSettings { it.copy(embedMetadata = enabled) }
    fun setBilibiliDanmakuEnabled(enabled: Boolean) = mutateSettings { it.copy(bilibiliDanmakuEnabled = enabled) }
    fun setDanmakuFps(fps: DanmakuFps) = mutateSettings { it.copy(danmakuFps = fps) }
    fun setDanmakuEncoding(encoding: DanmakuEncoding) = mutateSettings { it.copy(danmakuEncoding = encoding) }

    // ─── Inspect & Local Download Flow ─────────────────────────────────────────

    fun submitAndInspect(overrideText: String? = null): Boolean {
        val raw = (overrideText ?: _uiState.value.urlInput).trim()
        if (raw.isEmpty()) {
            _uiState.update { it.copy(bannerMessage = "請先貼上影片連結", isBannerError = true) }
            return false
        }

        inspectJob?.cancel()
        specWizardPollJob?.cancel()

        _uiState.update {
            it.copy(
                urlInput = "",
                submittedUrlText = raw,
                isInspecting = true,
                inspectResult = null,
                inspectError = null,
                thumbnailUrl = "",
                thumbnailBytes = null,
                isThumbnailLoading = true,
                selectedFormat = "default",
                selectedQuality = "1080p",
                selectedExt = "mp4",
                selectedFps = "60",
                userCustomizedSpec = false,
                isProbingFormats = false,
                probeCompleted = false,
                probePollCount = 0,
                bannerMessage = null,
                isBannerError = false,
            )
        }

        inspectJob = viewModelScope.launch {
            try {
                val res = localEngine.inspectUrl(raw)
                val hasCaps = res.caps != null || res.availableVideoQualities.isNotEmpty()
                _uiState.update { state ->
                    state.copy(
                        isInspecting = false,
                        inspectResult = res,
                        inspectError = null,
                        thumbnailUrl = res.thumbnailUrl,
                        isThumbnailLoading = res.thumbnailUrl.isNotBlank(),
                        probeCompleted = hasCaps,
                    )
                }

                if (res.thumbnailUrl.isNotBlank()) {
                    launch {
                        val bytes = localEngine.fetchThumbnailBytes(res.thumbnailUrl, res.resolvedUrl.ifBlank { raw })
                        _uiState.update { state ->
                            state.copy(
                                thumbnailBytes = bytes,
                                isThumbnailLoading = false,
                            )
                        }
                    }
                } else {
                    _uiState.update { it.copy(isThumbnailLoading = false) }
                }
            } catch (_: CancellationException) {
                // Cancelled
            } catch (e: Throwable) {
                val msg = e.message?.takeIf { it.isNotBlank() } ?: "本地解析失敗，請檢查連結或更新 yt-dlp"
                _uiState.update {
                    it.copy(
                        isInspecting = false,
                        isThumbnailLoading = false,
                        inspectError = msg,
                        bannerMessage = msg,
                        isBannerError = true,
                    )
                }
            }
        }
        return true
    }

    fun startSpecWizardPolling() {
        specWizardPollJob?.cancel()
        specWizardPollJob = viewModelScope.launch {
            while (isActive) {
                val state = _uiState.value
                if (state.probeCompleted) break
                val target = state.inspectResult?.resolvedUrl?.ifBlank { null }
                    ?: state.submittedUrlText.trim()
                if (target.isNotBlank() && !state.isInspecting && !state.isProbingFormats) {
                    _uiState.update { it.copy(isProbingFormats = true) }
                    runCatching { localEngine.inspectUrl(target) }
                        .onSuccess { probed ->
                            _uiState.update { s ->
                                s.copy(
                                    isProbingFormats = false,
                                    inspectResult = probed,
                                    probeCompleted = true,
                                    probePollCount = s.probePollCount + 1,
                                )
                            }
                        }
                        .onFailure {
                            _uiState.update { s ->
                                s.copy(
                                    isProbingFormats = false,
                                    probePollCount = s.probePollCount + 1,
                                )
                            }
                        }
                }
                delay(1000L)
            }
        }
    }

    fun stopSpecWizardPolling() {
        specWizardPollJob?.cancel()
        specWizardPollJob = null
        _uiState.update { it.copy(isProbingFormats = false) }
    }

    fun saveSpecSelection(
        format: String,
        quality: String,
        ext: String,
        fps: String,
    ) {
        _uiState.update {
            it.copy(
                selectedFormat = format,
                selectedQuality = quality,
                selectedExt = ext,
                selectedFps = fps,
                userCustomizedSpec = true,
                bannerMessage = "已儲存規格設定",
                isBannerError = false,
            )
        }
    }

    fun cancelPreview() {
        inspectJob?.cancel()
        stopSpecWizardPolling()
        _uiState.update {
            it.copy(
                submittedUrlText = "",
                isInspecting = false,
                inspectResult = null,
                inspectError = null,
                thumbnailUrl = "",
                thumbnailBytes = null,
                isThumbnailLoading = false,
                userCustomizedSpec = false,
                probeCompleted = false,
                probePollCount = 0,
                isWaitingDefaultProbe = false,
            )
        }
    }

    fun startDownload() {
        val initial = _uiState.value
        val targetUrl = initial.inspectResult?.resolvedUrl?.ifBlank { null }
            ?: initial.submittedUrlText.trim().ifBlank { null }
            ?: initial.urlInput.trim()

        if (targetUrl.isBlank()) {
            _uiState.update { it.copy(bannerMessage = "請先送出影片連結", isBannerError = true) }
            return
        }

        val taskId = "local_${UUID.randomUUID().toString().take(10)}"
        val latest = _uiState.value
        val availQualities = latest.inspectResult?.availableVideoQualities.orEmpty()
        val availFps = latest.inspectResult?.availableFps.orEmpty()
        val maxFps = latest.inspectResult?.caps?.maxFps ?: 0.0

        val chosenFormat: String
        val chosenQuality: String
        val chosenExt: String
        val chosenFps: String

        if (!latest.userCustomizedSpec) {
            chosenFormat = "default"
            chosenQuality = when {
                "1080p" in availQualities -> "1080p"
                availQualities.isEmpty() -> "1080p"
                else -> availQualities.firstOrNull { it in listOf("1080p", "720p", "最佳") }
                    ?: availQualities.first()
            }
            chosenFps = when {
                "60" in availFps || maxFps >= 59.0 -> "60"
                "30" in availFps || maxFps >= 29.0 -> "30"
                availFps.isEmpty() -> "60"
                else -> ""
            }
            chosenExt = "mp4"
        } else {
            chosenFormat = latest.selectedFormat
            chosenQuality = latest.selectedQuality
            chosenExt = latest.selectedExt
            chosenFps = if (chosenFormat == "audio" || latest.selectedFps == "auto") "" else latest.selectedFps
        }

        val initialTitle = latest.inspectResult?.title?.ifBlank { null } ?: "本地下載任務"
        val task = ActiveDownloadTask(
            taskId = taskId,
            title = initialTitle,
            sourceUrl = targetUrl,
            format = chosenFormat,
            quality = chosenQuality,
            ext = chosenExt,
            status = "downloading",
            progress = 0f,
            stage = "正在啟動本地 yt-dlp...",
        )

        _uiState.update { s ->
            s.copy(
                activeTasks = listOf(task) + s.activeTasks,
                bannerMessage = "已啟動本地下載（$chosenQuality）",
                isBannerError = false,
            )
        }
        syncForegroundService()

        val currentSettings = _uiState.value.settings
        taskJobs[taskId] = viewModelScope.launch {
            var lastNotifPct = -1
            try {
                val output = localEngine.downloadMedia(
                    taskId = taskId,
                    url = targetUrl,
                    formatMode = chosenFormat,
                    quality = chosenQuality,
                    ext = chosenExt,
                    fps = chosenFps,
                    settings = currentSettings,
                    onProgress = { prog, stage ->
                        updateTask(taskId) { cur ->
                            cur.copy(
                                progress = prog,
                                stage = stage,
                            )
                        }
                        val pctInt = (prog * 100f).toInt()
                        if (pctInt - lastNotifPct >= 4 || pctInt == 100) {
                            lastNotifPct = pctInt
                            syncForegroundService()
                        }
                    },
                )

                // Publish primary file to user's chosen directory (or Downloads/WusperDownloaderU)
                updateTask(taskId) {
                    it.copy(
                        isSavingLocally = true,
                        localSaveProgress = 0f,
                        stage = "正在寫入儲存位置...",
                    )
                }
                syncForegroundService()

                val savedPrimary = withContext(Dispatchers.IO) {
                    val res = MediaSaver.saveLocalFile(
                        context = getApplication(),
                        sourceFile = output.primaryMediaFile,
                        displayFilename = output.primaryMediaFile.name,
                        customTreeUri = currentSettings.customSaveTreeUri,
                        onProgress = { p ->
                            updateTask(taskId) { cur ->
                                cur.copy(
                                    localSaveProgress = p,
                                    stage = "正在寫入 ${currentSettings.customSaveDisplayPath} (${(p * 100).toInt()}%)",
                                )
                            }
                        },
                    )
                    // Save any sidecars (thumbnail, danmaku XML/ASS) alongside
                    for (sidecar in output.sidecarFiles) {
                        runCatching {
                            MediaSaver.saveLocalFile(
                                context = getApplication(),
                                sourceFile = sidecar,
                                displayFilename = sidecar.name,
                                customTreeUri = currentSettings.customSaveTreeUri,
                            )
                        }
                    }
                    // Clean up staging work directory
                    runCatching { output.primaryMediaFile.parentFile?.deleteRecursively() }
                    res
                }

                val record = LocalDownloadRecord(
                    id = taskId,
                    title = initialTitle,
                    sourceUrl = targetUrl,
                    format = chosenFormat,
                    quality = chosenQuality,
                    ext = output.primaryMediaFile.extension.ifBlank { chosenExt },
                    filename = savedPrimary.displayName,
                    contentUri = savedPrimary.contentUri,
                    mimeType = savedPrimary.mimeType,
                    fileSizeBytes = savedPrimary.bytesWritten,
                    completedAtMs = System.currentTimeMillis(),
                )
                val updatedHistory = historyStore.addRecord(record)

                _uiState.update { s ->
                    s.copy(
                        activeTasks = s.activeTasks.filterNot { it.taskId == taskId },
                        history = updatedHistory,
                        completionEventId = s.completionEventId + 1L,
                        lastCompletedSourceUrl = targetUrl,
                        bannerMessage = "已儲存：${savedPrimary.displayName}",
                        isBannerError = false,
                    )
                }
                DownloadForegroundService.notifyCompleted(getApplication(), initialTitle, savedPrimary.displayName)
                syncForegroundService()
            } catch (_: CancellationException) {
                localEngine.cancelDownload(taskId)
            } catch (e: Throwable) {
                val msg = e.message?.takeIf { it.isNotBlank() } ?: "本地下載失敗"
                DownloadForegroundService.notifyFailed(getApplication(), initialTitle, msg)
                _uiState.update { s ->
                    s.copy(
                        activeTasks = s.activeTasks.filterNot { it.taskId == taskId },
                        bannerMessage = "下載失敗：$msg",
                        isBannerError = true,
                    )
                }
                syncForegroundService()
            } finally {
                taskJobs.remove(taskId)
            }
        }
    }

    fun cancelOrRemoveTask(taskId: String) {
        localEngine.cancelDownload(taskId)
        taskJobs[taskId]?.cancel()
        taskJobs.remove(taskId)
        _uiState.update { s ->
            s.copy(activeTasks = s.activeTasks.filterNot { it.taskId == taskId })
        }
        syncForegroundService()
    }

    fun removeHistoryItem(id: String) {
        val updated = historyStore.removeRecord(id)
        _uiState.update { it.copy(history = updated) }
    }

    fun clearAllHistory() {
        historyStore.clearHistory()
        _uiState.update { it.copy(history = emptyList()) }
    }

    private fun syncForegroundService() {
        val app = getApplication<Application>()
        val tasks = _uiState.value.activeTasks
        if (tasks.isEmpty()) {
            DownloadForegroundService.stop(app)
            return
        }
        val lead = tasks.first()
        val pct = if (lead.isSavingLocally) {
            (lead.localSaveProgress * 100f).toInt().coerceIn(0, 100)
        } else {
            (lead.progress * 100f).toInt().coerceIn(0, 100)
        }
        DownloadForegroundService.updateProgress(
            context = app,
            title = lead.title,
            stage = lead.stage,
            progressPercent = if (pct > 0) pct else -1,
            activeCount = tasks.size,
        )
    }

    private fun updateTask(taskId: String, transform: (ActiveDownloadTask) -> ActiveDownloadTask) {
        _uiState.update { s ->
            s.copy(
                activeTasks = s.activeTasks.map { if (it.taskId == taskId) transform(it) else it }
            )
        }
    }

    companion object {
        private const val ONE_HOUR_MS = 60L * 60L * 1000L
    }
}
