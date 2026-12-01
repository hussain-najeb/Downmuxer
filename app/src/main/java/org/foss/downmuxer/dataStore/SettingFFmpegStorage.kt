package org.foss.downmuxer.dataStore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.foss.downmuxer.ffmpeg.logic.FFmpegUserPrefs

data class FFmpegSettings(
    val audioBitrate: String = "",
    val ffmpegBellState: Boolean = false,
    val normalizeAudio: Boolean = false,
    val monoDownmix: Boolean = false,
    val enableVideoCompression: Boolean = false,
    val videoResolution: String = "",
    val videoCrf: Int = 23,
    val useHardwareEncoder: Boolean = false,
    val threadLimit: Int = 0,
) {
    fun toUserPrefs(): FFmpegUserPrefs = FFmpegUserPrefs(
        audioBitrate = audioBitrate.takeIf { it.isNotBlank() },
        normalizeAudio = normalizeAudio,
        monoDownmix = monoDownmix,
        enableVideoCompression = enableVideoCompression,
        videoResolution = videoResolution.takeIf { it.isNotBlank() },
        videoCrf = videoCrf,
        useHardwareEncoder = useHardwareEncoder,
        threadLimit = threadLimit.takeIf { it > 0 },
    )
}

interface FFmpegSettingsRepo {

    val settings: Flow<FFmpegSettings>

    suspend fun setAudioBitrate(value: String)
    suspend fun setFFmpegBellState(value: Boolean)
    suspend fun setNormalizeAudio(value: Boolean)
    suspend fun setMonoDownmix(value: Boolean)
    suspend fun setEnableVideoCompression(value: Boolean)
    suspend fun setVideoResolution(value: String)
    suspend fun setVideoCrf(value: Int)
    suspend fun setUseHardwareEncoder(value: Boolean)
    suspend fun setThreadLimit(value: Int)
    suspend fun resetFFmpeg(): FFmpegSettingsSnapshot
    suspend fun restoreFFmpeg(snapshot: FFmpegSettingsSnapshot)
}

data class FFmpegSettingsSnapshot(
    val audioBitrate: String?,
    val normalizeAudio: Boolean?,
    val monoDownmix: Boolean?,
    val enableVideoCompression: Boolean?,
    val videoResolution: String?,
    val videoCrf: Int?,
    val useHardwareEncoder: Boolean?,
    val threadLimit: Int?
)

val AUDIO_BITRATE_KEY = stringPreferencesKey("ffmpeg_audio_bitrate")
val FFMPEG_BELL_STATE = booleanPreferencesKey("ffmpeg_notifs")
val NORMALIZE_AUDIO_KEY = booleanPreferencesKey("ffmpeg_normalize_audio")
val MONO_DOWNMIX_KEY = booleanPreferencesKey("ffmpeg_mono_downmix")
val ENABLE_VIDEO_COMPRESSION_KEY = booleanPreferencesKey("ffmpeg_enable_video_compression")
val VIDEO_RESOLUTION_KEY = stringPreferencesKey("ffmpeg_video_resolution")
val VIDEO_CRF_KEY = intPreferencesKey("ffmpeg_video_crf")
val USE_HARDWARE_ENCODER_KEY = booleanPreferencesKey("ffmpeg_hardware_encoder")
val THREAD_LIMIT_KEY = intPreferencesKey("ffmpeg_thread_limit")


class DataStoreFFmpegSettings(private val settingStore: DataStore<Preferences>) : FFmpegSettingsRepo {

    constructor(context: Context) : this(context.dataStore)

    private val defaults = FFmpegSettings()

    private suspend fun <T> set(key: Preferences.Key<T>, value: T) {
        settingStore.edit { it[key] = value }
    }

    override val settings: Flow<FFmpegSettings> = settingStore.data.map { prefs ->
        FFmpegSettings(
            audioBitrate = prefs[AUDIO_BITRATE_KEY] ?: defaults.audioBitrate,
            ffmpegBellState = prefs[FFMPEG_BELL_STATE] ?: defaults.ffmpegBellState,
            normalizeAudio = prefs[NORMALIZE_AUDIO_KEY] ?: defaults.normalizeAudio,
            monoDownmix = prefs[MONO_DOWNMIX_KEY] ?: defaults.monoDownmix,
            enableVideoCompression = prefs[ENABLE_VIDEO_COMPRESSION_KEY] ?: defaults.enableVideoCompression,
            videoResolution = prefs[VIDEO_RESOLUTION_KEY] ?: defaults.videoResolution,
            videoCrf = prefs[VIDEO_CRF_KEY] ?: defaults.videoCrf,
            useHardwareEncoder = prefs[USE_HARDWARE_ENCODER_KEY] ?: defaults.useHardwareEncoder,
            threadLimit = prefs[THREAD_LIMIT_KEY] ?: defaults.threadLimit,
        )
    }.distinctUntilChanged()

    override suspend fun setAudioBitrate(value: String) = set(AUDIO_BITRATE_KEY, value)
    override suspend fun setFFmpegBellState(value: Boolean) = set(FFMPEG_BELL_STATE, value)
    override suspend fun setNormalizeAudio(value: Boolean) = set(NORMALIZE_AUDIO_KEY, value)
    override suspend fun setMonoDownmix(value: Boolean) = set(MONO_DOWNMIX_KEY, value)
    override suspend fun setEnableVideoCompression(value: Boolean) = set(ENABLE_VIDEO_COMPRESSION_KEY, value)
    override suspend fun setVideoResolution(value: String) = set(VIDEO_RESOLUTION_KEY, value)
    override suspend fun setVideoCrf(value: Int) = set(VIDEO_CRF_KEY, value)
    override suspend fun setUseHardwareEncoder(value: Boolean) = set(USE_HARDWARE_ENCODER_KEY, value)
    override suspend fun setThreadLimit(value: Int) = set(THREAD_LIMIT_KEY, value)


    override suspend fun resetFFmpeg(): FFmpegSettingsSnapshot {
        lateinit var snapshot: FFmpegSettingsSnapshot
        settingStore.edit { preferences ->
            snapshot = FFmpegSettingsSnapshot(
                audioBitrate = preferences[AUDIO_BITRATE_KEY],
                normalizeAudio = preferences[NORMALIZE_AUDIO_KEY],
                monoDownmix = preferences[MONO_DOWNMIX_KEY],
                enableVideoCompression = preferences[ENABLE_VIDEO_COMPRESSION_KEY],
                videoResolution = preferences[VIDEO_RESOLUTION_KEY],
                videoCrf = preferences[VIDEO_CRF_KEY],
                useHardwareEncoder = preferences[USE_HARDWARE_ENCODER_KEY],
                threadLimit = preferences[THREAD_LIMIT_KEY]
            )
            preferences.remove(AUDIO_BITRATE_KEY)
            preferences.remove(NORMALIZE_AUDIO_KEY)
            preferences.remove(MONO_DOWNMIX_KEY)
            preferences.remove(ENABLE_VIDEO_COMPRESSION_KEY)
            preferences.remove(VIDEO_RESOLUTION_KEY)
            preferences.remove(VIDEO_CRF_KEY)
            preferences.remove(USE_HARDWARE_ENCODER_KEY)
            preferences.remove(THREAD_LIMIT_KEY)
        }
        return snapshot
    }

    override suspend fun restoreFFmpeg(snapshot: FFmpegSettingsSnapshot) {
        settingStore.edit { preferences ->
            preferences.restore(AUDIO_BITRATE_KEY, snapshot.audioBitrate)
            preferences.restore(NORMALIZE_AUDIO_KEY, snapshot.normalizeAudio)
            preferences.restore(MONO_DOWNMIX_KEY, snapshot.monoDownmix)
            preferences.restore(ENABLE_VIDEO_COMPRESSION_KEY, snapshot.enableVideoCompression)
            preferences.restore(VIDEO_RESOLUTION_KEY, snapshot.videoResolution)
            preferences.restore(VIDEO_CRF_KEY, snapshot.videoCrf)
            preferences.restore(USE_HARDWARE_ENCODER_KEY, snapshot.useHardwareEncoder)
            preferences.restore(THREAD_LIMIT_KEY, snapshot.threadLimit)
        }
    }
}

private fun <T> MutablePreferences.restore(key: Preferences.Key<T>, value: T?) {
    if (value == null) remove(key) else this[key] = value
}
