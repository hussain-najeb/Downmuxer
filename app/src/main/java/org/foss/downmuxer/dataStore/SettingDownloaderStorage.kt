package org.foss.downmuxer.dataStore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.foss.downmuxer.settings.logic.DownloaderArgsClass
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.*


interface DownloaderSettingsRepo {

    val settings: Flow<DownloaderArgsClass>

    suspend fun setDownloaderBellState(value: Boolean)
    suspend fun setSleepRequest(value: Int)
    suspend fun setAria2NextMode(value: Aria2NextMode)
    suspend fun setThumbnail(value: ThumbnailFormat)
    suspend fun setAudioFormat(value: AudioFormat)
    suspend fun setVideoFormat(value: VideoFormat)
    suspend fun setVideoComp(value: Boolean)
    suspend fun setExternalDownloader(value: ExternalDownloaders)
    suspend fun setQuickJS(value: Boolean)
    suspend fun setFingerprinting(value: Boolean)
    suspend fun setEmbedThumbnail(value: Boolean)
    suspend fun setHistory(value: Boolean)
    suspend fun setPlaylistStatus(value: Boolean)
    suspend fun setYtdlpDetails(value: Boolean)
    suspend fun setSponsorBlock(value: Boolean)
    suspend fun setSponsorBlockCategories(value: Set<String>)
    suspend fun setUpdateReminder(value: Boolean)
    suspend fun setWifi(value: Connectivity)
    suspend fun setFragRetries(value: Int)
    suspend fun setRetries(value: Int)
    suspend fun setQuickDownloads(value: Boolean)
    suspend fun setIpvConnection(value: IpvConnection)
    suspend fun setYtdlpChannel(value: YtdlpChannel)
    suspend fun setQuickFormat(value: QuickDownloadFormats)
    suspend fun setQuickVideo(value: QuickVideoQuality)
    suspend fun setQuickAudio(value: QuickAudioQuality)
    suspend fun setSeqFormat(value: SeqFormat)
    suspend fun setSeqVideo(value: SeqVideoQuality)
    suspend fun setSeqAudio(value: SeqAudioQuality)
    suspend fun resetArgs(): DownloaderArgumentsSnapshot
    suspend fun restoreArgs(snapshot: DownloaderArgumentsSnapshot)
    suspend fun resetYtdlp(): DownloaderSettingsSnapshot
    suspend fun restoreYtdlp(snapshot: DownloaderSettingsSnapshot)
}

data class DownloaderSettingsSnapshot(
    val sleepRequest: Int?,
    val aria2NextMode: String?,
    val ytdlpDetails: Boolean?,
    val history: Boolean?,
    val embedThumbnail: Boolean?,
    val playlistStatus: Boolean?,
    val sponsorBlock: Boolean?,
    val sponsorBlockCategories: Set<String>?,
    val quickJS: Boolean?,
    val fingerprinting: Boolean?,
    val externalDownloader: String?,
    val wifi: String?,
    val quickDownloads: Boolean?,
    val quickDownloadFormats: String?,
    val quickAudioQuality: String?,
    val quickVideoQuality: String?,
    val seqFormat: String?,
    val seqVideo: String?,
    val seqAudio: String?
)

data class DownloaderArgumentsSnapshot(
    val playlist: Boolean?,
    val sleepRequest: Int?,
    val fragRetries: Int?,
    val retries: Int?,
    val thumbnailFormat: String?,
    val videoFormat: String?,
    val audioFormat: String?,
    val thumbnail: Boolean?,
    val videoComp: Boolean?
)

val Context.dataStore: DataStore<Preferences> by preferencesDataStore("settings_tab")


val DOWNLOADER_BELL_STATE = booleanPreferencesKey("bellState")
val SLEEP_REQUEST_KEY = intPreferencesKey("sleep_request_seconds")
val ARIA2_MODE_KEY = stringPreferencesKey("aria2_mode")
val THUMBNAIL_FORMATS = stringPreferencesKey("thumbnail_selection")
val AUDIO_FORMATS = stringPreferencesKey("audio_formats")
val VIDEO_FORMATS = stringPreferencesKey("video_formats")
val VIDEO_COMP = booleanPreferencesKey("video_comp")
val EXTERNAL_DOWNLOADER = stringPreferencesKey("set_external_downloaders_for_ytdlp")
val DOWNLOADING_DETAILS = booleanPreferencesKey("download_details")
val HISTORY = booleanPreferencesKey("history")
val QUICK_JS = booleanPreferencesKey("quickJs")
val FINGERPRINT = booleanPreferencesKey("fingerprint")
val EMBED_THUMBNAIL = booleanPreferencesKey("embed_thumbnail")
val PLAYLIST_STATUS = booleanPreferencesKey("playlist_status")
val SPONSOR_BLOCK_IMPLEMENTATION = booleanPreferencesKey("sponsor_block")
val DEFAULT_SPONSOR_BLOCK_CATEGORIES = setOf("sponsor", "selfpromo", "interaction")
val SPONSOR_BLOCK_CATEGORIES = stringSetPreferencesKey("sponsor_block_categories")
val UP_TO_DATE = booleanPreferencesKey("up_to_date")
val UPDATE_REMINDER = booleanPreferencesKey("update_reminder")
val YTDLP_CHANNEL = stringPreferencesKey("ytdlp_channels")
val WIFI = stringPreferencesKey("wifi")
val IPV = stringPreferencesKey("ipv")
val FRAG_RETRIES = intPreferencesKey("frag_retries")
val RETRIES = intPreferencesKey("retries")
val QUICK_DOWNLOADS = booleanPreferencesKey("quick_downloads")
val QUICK_DOWNLOADS_FORMAT = stringPreferencesKey("quick_format")
val QUICK_DOWNLOADS_VIDEO = stringPreferencesKey("quick_video")
val QUICK_DOWNLOADS_AUDIO = stringPreferencesKey("quick_audio")

val SEQ_FORMAT = stringPreferencesKey("seq_format")
val SEQ_AUDIO = stringPreferencesKey("seq_audio")
val SEQ_VIDEO = stringPreferencesKey("seq_video")

class DataStoreDownloaderSettings(private val settingStore: DataStore<Preferences>) : DownloaderSettingsRepo {

    constructor(context: Context) : this(context.dataStore)

    private val defaults = DownloaderArgsClass()

    private suspend fun <T> set(key: Preferences.Key<T>, value: T) {
        settingStore.edit { it[key] = value }
    }

    private suspend fun setEnum(key: Preferences.Key<String>, value: Enum<*>) {
        settingStore.edit { it[key] = value.name }
    }
    private inline fun <reified T: Enum<T>> Preferences.getEnum(
        key: Preferences.Key<String>,
        defaults: T
    ): T = this[key]?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: defaults

    override val settings: Flow<DownloaderArgsClass> = settingStore.data.map { prefs ->
        DownloaderArgsClass(
            downloaderBellState = prefs[DOWNLOADER_BELL_STATE] ?: defaults.downloaderBellState,
            sleepRequest = prefs[SLEEP_REQUEST_KEY] ?: defaults.sleepRequest,
            fragRetries = prefs[FRAG_RETRIES] ?: defaults.fragRetries,
            retries = prefs[RETRIES] ?: defaults.retries,
            embedThumbnail = prefs[EMBED_THUMBNAIL] ?: defaults.embedThumbnail,
            quickJS = prefs[QUICK_JS] ?: defaults.quickJS,
            fingerprinting = prefs[FINGERPRINT] ?: defaults.fingerprinting,
            aria2NextMode = prefs.getEnum(ARIA2_MODE_KEY, defaults.aria2NextMode),
            thumbnailFormat = prefs.getEnum(THUMBNAIL_FORMATS, defaults.thumbnailFormat),
            audioFormat = prefs.getEnum(AUDIO_FORMATS, defaults.audioFormat),
            videoFormat = prefs.getEnum(VIDEO_FORMATS, defaults.videoFormat),
            videoComp = prefs[VIDEO_COMP] ?: defaults.videoComp,
            externalDownloaders = prefs.getEnum(EXTERNAL_DOWNLOADER, defaults.externalDownloaders),
            history = prefs[HISTORY] ?: defaults.history,
            ytdlpDetails = prefs[DOWNLOADING_DETAILS] ?: defaults.ytdlpDetails,
            sponsorBlock = prefs[SPONSOR_BLOCK_IMPLEMENTATION] ?: defaults.sponsorBlock,
            playlistStatus = prefs[PLAYLIST_STATUS] ?: defaults.playlistStatus,
            sponsorBlockCategories = prefs[SPONSOR_BLOCK_CATEGORIES] ?: defaults.sponsorBlockCategories,
            updateReminder = prefs[UPDATE_REMINDER] ?: prefs[UP_TO_DATE]?.not() ?: defaults.updateReminder,
            ytdlpChannel = prefs.getEnum(YTDLP_CHANNEL, defaults.ytdlpChannel),
            wifi = prefs.getEnum(WIFI, defaults.wifi),
            ipvConnection = prefs.getEnum(IPV, defaults.ipvConnection),
            quickDownloads = prefs[QUICK_DOWNLOADS] ?: defaults.quickDownloads,
            quickFormat = prefs.getEnum(QUICK_DOWNLOADS_FORMAT, defaults.quickFormat),
            quickVideo = prefs.getEnum(QUICK_DOWNLOADS_VIDEO, defaults.quickVideo),
            quickAudio = prefs.getEnum(QUICK_DOWNLOADS_AUDIO, defaults.quickAudio),
            seqFormat = prefs.getEnum(SEQ_FORMAT, defaults.seqFormat),
            seqAudio = prefs.getEnum(SEQ_AUDIO, defaults.seqAudio),
            seqVideo = prefs.getEnum(SEQ_VIDEO, defaults.seqVideo),
        )
    }.distinctUntilChanged()

    override suspend fun setDownloaderBellState(value: Boolean) = set(DOWNLOADER_BELL_STATE, value)
    override suspend fun setSleepRequest(value: Int) = set(SLEEP_REQUEST_KEY, value)
    override suspend fun setFragRetries(value: Int) = set(FRAG_RETRIES, value)
    override suspend fun setRetries(value: Int) = set(RETRIES, value)

    override suspend fun setAria2NextMode(value: Aria2NextMode) {
        settingStore.edit { preferences ->
            preferences[ARIA2_MODE_KEY] = value.name
            if (value != Aria2NextMode.Disabled) {
                preferences[EXTERNAL_DOWNLOADER] = ExternalDownloaders.Disabled.name
            }
        }
    }

    override suspend fun setThumbnail(value: ThumbnailFormat) = setEnum(THUMBNAIL_FORMATS, value)
    override suspend fun setAudioFormat(value: AudioFormat) = setEnum(AUDIO_FORMATS, value)
    override suspend fun setVideoFormat(value: VideoFormat) = setEnum(VIDEO_FORMATS, value)
    override suspend fun setVideoComp(value: Boolean) = set(VIDEO_COMP, value)

    override suspend fun setExternalDownloader(value: ExternalDownloaders) {
        settingStore.edit { preferences ->
            preferences[EXTERNAL_DOWNLOADER] = value.name
            if (value != ExternalDownloaders.Disabled) {
                preferences[ARIA2_MODE_KEY] = Aria2NextMode.Disabled.name
            }
        }
    }

    override suspend fun setQuickJS(value: Boolean) = set(QUICK_JS, value)
    override suspend fun setFingerprinting(value: Boolean) = set(FINGERPRINT, value)
    override suspend fun setEmbedThumbnail(value: Boolean) = set(EMBED_THUMBNAIL, value)
    override suspend fun setHistory(value: Boolean) = set(HISTORY, value)
    override suspend fun setPlaylistStatus(value: Boolean) = set(PLAYLIST_STATUS, value)
    override suspend fun setYtdlpDetails(value: Boolean) = set(DOWNLOADING_DETAILS, value)
    override suspend fun setSponsorBlock(value: Boolean) = set(SPONSOR_BLOCK_IMPLEMENTATION, value)
    override suspend fun setSponsorBlockCategories(value: Set<String>) = set(SPONSOR_BLOCK_CATEGORIES, value)
    override suspend fun setUpdateReminder(value: Boolean) = set(UPDATE_REMINDER, value)
    override suspend fun setYtdlpChannel(value: YtdlpChannel) = setEnum(YTDLP_CHANNEL, value)
    override suspend fun setWifi(value: Connectivity) = setEnum(WIFI, value)
    override suspend fun setIpvConnection(value: IpvConnection) = setEnum(IPV, value)
    override suspend fun setQuickDownloads(value: Boolean) = set(QUICK_DOWNLOADS, value)
    override suspend fun setQuickFormat(value: QuickDownloadFormats) = setEnum(QUICK_DOWNLOADS_FORMAT, value)
    override suspend fun setQuickVideo(value: QuickVideoQuality) = setEnum(QUICK_DOWNLOADS_VIDEO, value)
    override suspend fun setQuickAudio(value: QuickAudioQuality) = setEnum(QUICK_DOWNLOADS_AUDIO, value)
    override suspend fun setSeqFormat(value: SeqFormat) = setEnum(SEQ_FORMAT, value)
    override suspend fun setSeqVideo(value: SeqVideoQuality) = setEnum(SEQ_VIDEO, value)
    override suspend fun setSeqAudio(value: SeqAudioQuality) = setEnum(SEQ_AUDIO, value)

    override suspend fun resetArgs(): DownloaderArgumentsSnapshot {
        lateinit var snapshot: DownloaderArgumentsSnapshot
        settingStore.edit { preferences ->
            snapshot = DownloaderArgumentsSnapshot(
                playlist = preferences[PLAYLIST_STATUS],
                sleepRequest = preferences[SLEEP_REQUEST_KEY],
                thumbnail = preferences[EMBED_THUMBNAIL],
                thumbnailFormat = preferences[THUMBNAIL_FORMATS],
                videoFormat = preferences[VIDEO_FORMATS],
                audioFormat = preferences[AUDIO_FORMATS],
                videoComp = preferences[VIDEO_COMP],
                fragRetries = preferences[FRAG_RETRIES],
                retries = preferences[RETRIES],
            )
            preferences.remove(key = PLAYLIST_STATUS)
            preferences.remove(key = SLEEP_REQUEST_KEY)
            preferences.remove(key = EMBED_THUMBNAIL)
            preferences.remove(key = THUMBNAIL_FORMATS)
            preferences.remove(key = VIDEO_COMP)
            preferences.remove(key = VIDEO_FORMATS)
            preferences.remove(key = AUDIO_FORMATS)
            preferences.remove(key = RETRIES)
            preferences.remove(key = FRAG_RETRIES)
        }
        return snapshot
    }

    override suspend fun restoreArgs(snapshot: DownloaderArgumentsSnapshot) {
        settingStore.edit { preferences ->
            preferences.restore(key = PLAYLIST_STATUS, snapshot.playlist)
            preferences.restore(key = SLEEP_REQUEST_KEY, snapshot.sleepRequest)
            preferences.restore(key = EMBED_THUMBNAIL, snapshot.thumbnail)
            preferences.restore(key = THUMBNAIL_FORMATS, snapshot.thumbnailFormat)
            preferences.restore(key = VIDEO_COMP, snapshot.videoComp)
            preferences.restore(key = VIDEO_FORMATS, snapshot.videoFormat)
            preferences.restore(key = AUDIO_FORMATS, snapshot.audioFormat)
            preferences.restore(key = FRAG_RETRIES, snapshot.fragRetries)
            preferences.restore(key = RETRIES, snapshot.retries)
        }
    }

    override suspend fun resetYtdlp(): DownloaderSettingsSnapshot {
        lateinit var snapshot: DownloaderSettingsSnapshot
        settingStore.edit { preferences ->
            snapshot = DownloaderSettingsSnapshot(
                sleepRequest = preferences[SLEEP_REQUEST_KEY],
                aria2NextMode = preferences[ARIA2_MODE_KEY],
                ytdlpDetails = preferences[DOWNLOADING_DETAILS],
                history = preferences[HISTORY],
                embedThumbnail = preferences[EMBED_THUMBNAIL],
                playlistStatus = preferences[PLAYLIST_STATUS],
                sponsorBlock = preferences[SPONSOR_BLOCK_IMPLEMENTATION],
                sponsorBlockCategories = preferences[SPONSOR_BLOCK_CATEGORIES],
                quickJS = preferences[QUICK_JS],
                fingerprinting = preferences[FINGERPRINT],
                externalDownloader = preferences[EXTERNAL_DOWNLOADER],
                wifi = preferences[WIFI],
                quickDownloads = preferences[QUICK_DOWNLOADS],
                quickDownloadFormats = preferences[QUICK_DOWNLOADS_FORMAT],
                quickAudioQuality = preferences[QUICK_DOWNLOADS_AUDIO],
                quickVideoQuality = preferences[QUICK_DOWNLOADS_VIDEO],
                seqFormat = preferences[SEQ_FORMAT],
                seqVideo = preferences[SEQ_VIDEO],
                seqAudio = preferences[SEQ_AUDIO]
            )
            preferences.remove(key = SLEEP_REQUEST_KEY)
            preferences.remove(key = ARIA2_MODE_KEY)
            preferences.remove(key = DOWNLOADING_DETAILS)
            preferences.remove(key = HISTORY)
            preferences.remove(key = EMBED_THUMBNAIL)
            preferences.remove(key = PLAYLIST_STATUS)
            preferences.remove(key = SPONSOR_BLOCK_IMPLEMENTATION)
            preferences.remove(key = SPONSOR_BLOCK_CATEGORIES)
            preferences.remove(key = QUICK_JS)
            preferences.remove(key = FINGERPRINT)
            preferences.remove(key = EXTERNAL_DOWNLOADER)
            preferences.remove(key = WIFI)
            preferences.remove(key = QUICK_DOWNLOADS)
            preferences.remove(key = QUICK_DOWNLOADS_VIDEO)
            preferences.remove(key = QUICK_DOWNLOADS_AUDIO)
            preferences.remove(key = QUICK_DOWNLOADS_FORMAT)
            preferences.remove(key = SEQ_FORMAT)
            preferences.remove(key = SEQ_VIDEO)
            preferences.remove(key = SEQ_AUDIO)
        }
        return snapshot
    }

    override suspend fun restoreYtdlp(snapshot: DownloaderSettingsSnapshot) {
        settingStore.edit { preferences ->
            preferences.restore(SLEEP_REQUEST_KEY, snapshot.sleepRequest)
            preferences.restore(ARIA2_MODE_KEY, snapshot.aria2NextMode)
            preferences.restore(DOWNLOADING_DETAILS, snapshot.ytdlpDetails)
            preferences.restore(HISTORY, snapshot.history)
            preferences.restore(EMBED_THUMBNAIL, snapshot.embedThumbnail)
            preferences.restore(PLAYLIST_STATUS, snapshot.playlistStatus)
            preferences.restore(SPONSOR_BLOCK_IMPLEMENTATION, snapshot.sponsorBlock)
            preferences.restore(SPONSOR_BLOCK_CATEGORIES, snapshot.sponsorBlockCategories)
            preferences.restore(QUICK_JS, snapshot.quickJS)
            preferences.restore(FINGERPRINT, snapshot.fingerprinting)
            preferences.restore(EXTERNAL_DOWNLOADER, snapshot.externalDownloader)
            preferences.restore(WIFI, snapshot.wifi)
            preferences.restore(QUICK_DOWNLOADS, snapshot.quickDownloads)
            preferences.restore(QUICK_DOWNLOADS_FORMAT, snapshot.quickDownloadFormats)
            preferences.restore(QUICK_DOWNLOADS_AUDIO, snapshot.quickAudioQuality)
            preferences.restore(QUICK_DOWNLOADS_VIDEO, snapshot.quickVideoQuality)
            preferences.restore(SEQ_FORMAT, snapshot.seqFormat)
            preferences.restore(SEQ_AUDIO, snapshot.seqAudio)
            preferences.restore(SEQ_VIDEO, snapshot.seqVideo)
        }
    }
}

private fun <T> MutablePreferences.restore(
    key: Preferences.Key<T>,
    value: T?
) {
    if (value == null) remove(key) else this[key] = value
}
