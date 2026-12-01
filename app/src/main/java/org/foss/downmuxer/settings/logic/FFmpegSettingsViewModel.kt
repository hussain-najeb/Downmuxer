package org.foss.downmuxer.settings.logic


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.foss.downmuxer.dataStore.DataStoreFFmpegSettings
import org.foss.downmuxer.dataStore.FFmpegSettings
import org.foss.downmuxer.dataStore.FFmpegSettingsRepo
import org.foss.downmuxer.dataStore.FFmpegSettingsSnapshot


class FFmpegSettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val ffmpegSettings: FFmpegSettingsRepo = DataStoreFFmpegSettings(application.applicationContext)

    val settings: StateFlow<FFmpegSettings> = ffmpegSettings.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FFmpegSettings()
        )

    private fun launcher(block: suspend FFmpegSettingsRepo.() -> Unit) {
        viewModelScope.launch { ffmpegSettings.block() }
    }

    fun setAudioBitrate(value: String) = launcher { setAudioBitrate(value) }
    fun setFFmpegBellState(value: Boolean) = launcher { setFFmpegBellState(value) }
    fun setNormalizeAudio(value: Boolean) = launcher { setNormalizeAudio(value) }
    fun setMonoDownmix(value: Boolean) = launcher { setMonoDownmix(value) }
    fun setEnableVideoCompression(value: Boolean) = launcher { setEnableVideoCompression(value) }
    fun setVideoResolution(value: String) = launcher { setVideoResolution(value) }
    fun setVideoCrf(value: Int) = launcher { setVideoCrf(value) }
    fun setUseHardwareEncoder(value: Boolean) = launcher { setUseHardwareEncoder(value) }
    fun setThreadLimit(value: Int) = launcher { setThreadLimit(value) }

    suspend fun resetFFmpegSettings(): FFmpegSettingsSnapshot = ffmpegSettings.resetFFmpeg()
    suspend fun restoreFFmpegSettings(snapshot: FFmpegSettingsSnapshot) = ffmpegSettings.restoreFFmpeg(snapshot)
}
