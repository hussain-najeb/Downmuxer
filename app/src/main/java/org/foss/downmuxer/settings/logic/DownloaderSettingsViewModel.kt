package org.foss.downmuxer.settings.logic

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.foss.downmuxer.dataStore.DataStoreDownloaderSettings
import org.foss.downmuxer.dataStore.DownloaderArgumentsSnapshot
import org.foss.downmuxer.dataStore.DownloaderSettingsRepo
import org.foss.downmuxer.dataStore.DownloaderSettingsSnapshot
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.*
import org.foss.youtube.next.YoutubeDL
import java.util.concurrent.atomic.AtomicBoolean

class DownloaderSettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val settingsTab = DataStoreDownloaderSettings(application.applicationContext)

    val settings: StateFlow<DownloaderArgsClass> = settingsTab.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DownloaderArgsClass()
        )

    private fun launcher(value: suspend DownloaderSettingsRepo.() -> Unit) {
        viewModelScope.launch { settingsTab.value() }
    }

    fun setSleepRequest(value: Int) = launcher { setSleepRequest(value) }
    fun setAria2NextMode(value: Aria2NextMode) = launcher { setAria2NextMode(value) }
    fun setThumbnailFormat(value: ThumbnailFormat) = launcher { setThumbnail(value) }
    fun setAudioFormat(value: AudioFormat) = launcher { setAudioFormat(value) }
    fun setVideoFormat(value: VideoFormat) = launcher { setVideoFormat(value) }
    fun setVideoComp(value: Boolean) = launcher { setVideoComp(value) }
    fun setExternalDownloaders(value: ExternalDownloaders) = launcher { setExternalDownloader(value) }
    fun setPlaylistState(value: Boolean) = launcher { setPlaylistStatus(value) }
    fun setEmbedThumbnail(value: Boolean) = launcher { setEmbedThumbnail(value) }
    fun setHistory(value: Boolean) = launcher { setHistory(value) }
    fun setQuickJS(value: Boolean) = launcher { setQuickJS(value) }
    fun setFingerprint(value: Boolean) = launcher { setFingerprinting(value) }
    fun setYtdlpDetails(value: Boolean) = launcher { setYtdlpDetails(value) }
    fun setSponsorBlock(value: Boolean) = launcher { setSponsorBlock(value) }
    fun setSponsorBlockCategories(value: Set<String>) = launcher { setSponsorBlockCategories(value) }
    fun setDownloaderBellState(value: Boolean) = launcher { setDownloaderBellState(value) }
    fun setWifi(value: Connectivity) = launcher { setWifi(value) }
    fun setIpvConnection(value: IpvConnection) = launcher { setIpvConnection(value) }
    fun setFragRetries(value: Int) = launcher { setFragRetries(value) }
    fun setRetries(value: Int) = launcher { setRetries(value) }
    fun setQuickDownloads(value: Boolean) = launcher { setQuickDownloads(value) }
    fun setQuickFormat(value: QuickDownloadFormats) = launcher { setQuickFormat(value) }
    fun setQuickVideo(value: QuickVideoQuality) = launcher { setQuickVideo(value) }
    fun setQuickAudio(value: QuickAudioQuality) = launcher { setQuickAudio(value) }
    fun setSeqFormat(value: SeqFormat) = launcher { setSeqFormat(value) }
    fun setSeqAudio(value: SeqAudioQuality) = launcher { setSeqAudio(value) }
    fun setSeqVideo(value: SeqVideoQuality) = launcher { setSeqVideo(value) }
    fun setUpdateReminder(value: Boolean) = launcher { setUpdateReminder(value) }

    suspend fun resetDownloaderSettings(): DownloaderSettingsSnapshot = settingsTab.resetYtdlp()
    suspend fun restoreDownloaderSettings(snapshot: DownloaderSettingsSnapshot) = settingsTab.restoreYtdlp(snapshot)
    suspend fun resetArguments(): DownloaderArgumentsSnapshot = settingsTab.resetArgs()
    suspend fun restoreArguments(snapshot: DownloaderArgumentsSnapshot) = settingsTab.restoreArgs(snapshot)



    private val isUpdatingYtdlp = AtomicBoolean(false)
    private val _isCheckingForUpdate = MutableStateFlow(false)
    val isCheckingForUpdate: StateFlow<Boolean> = _isCheckingForUpdate
    private val _ytdlpUpdateStatus = MutableStateFlow<String?>(null)
    val ytdlpUpdateStatus: StateFlow<String?> = _ytdlpUpdateStatus
    private val _currentVersionName =
        MutableStateFlow(YoutubeDL.versionName(getApplication()) ?: BUNDLED_YTDLP_VERSION)
    val currentVersionName: StateFlow<String> = _currentVersionName

    fun checkYtdlpUpdate(channel: YtdlpChannel) {
        if (!isUpdatingYtdlp.compareAndSet(false, true)) return
        _isCheckingForUpdate.value = true
        viewModelScope.launch(Dispatchers.IO) {
            _ytdlpUpdateStatus.value = "Updating yt-dlp..."

            try {
                settingsTab.setYtdlpChannel(channel)

                val updateChannel = when (channel) {
                    YtdlpChannel.Stable -> YoutubeDL.UpdateChannel.Stable
                    YtdlpChannel.Nightly -> YoutubeDL.UpdateChannel.Nightly
                    YtdlpChannel.Master -> YoutubeDL.UpdateChannel.Master
                }

                val result = YoutubeDL.updateYoutubeDL(
                    appContext = getApplication(),
                    updateChannel = updateChannel
                )

                _ytdlpUpdateStatus.value = when (result) {
                    YoutubeDL.UpdateStatus.Done -> {
                        settingsTab.setUpdateReminder(false)
                        "yt-dlp updated successfully"
                    }

                    YoutubeDL.UpdateStatus.AlreadyUpToDate -> {
                        settingsTab.setUpdateReminder(false)
                        "yt-dlp is already up to date"
                    }

                    null -> {
                        "yt-dlp update completed with an unknown result"
                    }
                }

                _currentVersionName.value = YoutubeDL.versionName(getApplication()) ?: BUNDLED_YTDLP_VERSION
            } catch (e: Exception) {
                Log.e("downmuxerYtdlpUpdater", "yt-dlp update failed", e)
                _ytdlpUpdateStatus.value =
                    "Update failed"
            } finally {
                _isCheckingForUpdate.value = false
                isUpdatingYtdlp.set(false)
            }
        }
    }

    companion object {
        private const val BUNDLED_YTDLP_VERSION = "2026.11.04.232659"
    }
}
