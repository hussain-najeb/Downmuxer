package org.foss.downmuxer.ytdlp.logic.oneTimeDownloader

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.foss.downmuxer.dataStore.DataStoreDownloaderSettings
import org.foss.youtube.next.YoutubeDL
import java.util.*


const val VIDEO = "video"
const val AUDIO = "audio"
const val URL = "url"

fun Connectivity.toWorkConstraints(): Constraints = when (this) {
    Connectivity.Wifi -> Constraints.Builder()
        .setRequiredNetworkType(NetworkType.UNMETERED)
        .build()

    Connectivity.Cellular -> Constraints.Builder()
        .setRequiredNetworkType(NetworkType.METERED)
        .build()

    Connectivity.Any -> Constraints.NONE
}

class DownloadSession(
    application: Application,
    private val workName: String,
    private val scope: CoroutineScope
) {
    companion object {
        val flavorError = listOf(
            "Oh, something must have gone wrong",
            "Could be a connection issue, check your internet connection",
            "Must have been a network issue",
            "What does an LLM say about it?",
            "Did you paste a URL?"
        )
    }

    private val settingsTab = DataStoreDownloaderSettings(application)
    private val workManager = WorkManager.getInstance(application)

    private val _state = MutableStateFlow<DownloadStatus>(DownloadStatus.Idle)
    val state: StateFlow<DownloadStatus> = _state

    private val _downloadUrl = MutableStateFlow("")
    val downloadUrl: StateFlow<String> = _downloadUrl

    private val _downloaderLogs = MutableStateFlow("")
    val downloaderLogs: StateFlow<String> = _downloaderLogs

    private var activeProcess: UUID? = null
    private var downloaderJob: Job? = null
    private var currentMetadata: DownloadMetadata? = null

    fun updateUrl(url: String) {
        _downloadUrl.value = url
    }

    fun applySharedUrl(url: String) {
        val current = _state.value
        if (current is DownloadStatus.Idle || current is DownloadStatus.Error || current is DownloadStatus.Completed) {
            _state.value = DownloadStatus.Idle
            _downloadUrl.value = url
        }
    }

    fun userPickedArgs() {
        if (_downloadUrl.value.isBlank()) return
        _state.value = DownloadStatus.UserArgs
    }

    fun quickDownloads() {
        if (_downloadUrl.value.isBlank()) return
        _state.value = DownloadStatus.QuickDownload
    }

    fun startingDownload(
        audio: AudioQuality? = null,
        video: VideoQuality? = null
    ) {
        if (activeProcess != null || (_state.value !is DownloadStatus.UserArgs && _state.value !is DownloadStatus.QuickDownload)) {
            Log.d("DownloadAdmission", "Ignoring duplicate download request, active id=$activeProcess")
            return
        }

        _state.value = DownloadStatus.LoadingMetadata
        currentMetadata = null
        _downloaderLogs.value = ""

        downloaderJob?.cancel()
        downloaderJob = scope.launch {
            var requestedId: UUID? = null
            try {
                val settings = settingsTab.settings.first()
                val ytdlpDetails = settings.ytdlpDetails
                val wifiConstraint = settings.wifi.toWorkConstraints()

                val requestedUrls = OneTimeWorkRequestBuilder<DownloadWorker>()
                    .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                    .setInputData(
                        workDataOf(
                            URL to _downloadUrl.value,
                            AUDIO to audio?.name,
                            VIDEO to video?.name
                        )
                    )
                    .setConstraints(wifiConstraint)
                    .build()

                requestedId = requestedUrls.id
                activeProcess = requestedUrls.id

                Log.d("DownloadAdmission", "Prepared download id=${requestedUrls.id}")

                val existingWork = workManager
                    .getWorkInfosForUniqueWorkFlow(workName)
                    .first()
                    .firstOrNull { !it.state.isFinished }
                val observedId = if (existingWork != null) {
                    activeProcess = existingWork.id

                    Log.d(
                        "DownloadAdmission",
                        "Keeping existing download id=${existingWork.id} state=${existingWork.state}"
                    )

                    existingWork.id
                } else {
                    Log.d(
                        "DownloadAdmission",
                        "Enqueue unique download id=${requestedUrls.id}"
                    )

                    workManager.enqueueUniqueWork(
                        workName,
                        ExistingWorkPolicy.KEEP,
                        requestedUrls
                    )
                    requestedUrls.id
                }

                var lastLogChunk: String? = null
                workManager.getWorkInfoByIdFlow(observedId)
                    .filterNotNull()
                    .onEach { workInfo ->
                        when (workInfo.state) {
                            WorkInfo.State.RUNNING -> {
                                if (ytdlpDetails) {
                                    val logs = workInfo.progress.getString("text")
                                    if (!logs.isNullOrBlank() && logs != lastLogChunk) {
                                        lastLogChunk = logs
                                        _downloaderLogs.update { existing ->
                                            if (existing.isEmpty()) logs else "$existing\n$logs"
                                        }
                                    }
                                }

                                if (currentMetadata == null) {
                                    workInfo.progress.getString("metadataJson")?.let { json ->
                                        currentMetadata = parseYtdlpMetadataJson(json)
                                    }
                                }

                                val progress = workInfo.progress.getFloat("progress", 0f)

                                _state.value = DownloadStatus.Downloading(
                                    downloadProgress = progress,
                                    metadata = currentMetadata
                                )
                            }

                            WorkInfo.State.SUCCEEDED -> {
                                val metadata = currentMetadata
                                    ?: workInfo.outputData
                                        .getString("metadataJson")
                                        ?.let { parseYtdlpMetadataJson(it) }

                                _state.value = DownloadStatus.Completed(
                                    metadata ?: DownloadMetadata(
                                        url = "",
                                        mediaId = "",
                                        extractor = "",
                                        title = "",
                                        thumbnail = null,
                                        duration = 0,
                                        uploader = null,
                                        audioQuality = null,
                                        size = null,
                                        format = "",
                                        resolution = ""
                                    )
                                )
                                activeProcess = null
                                _downloaderLogs.value = ""
                            }

                            WorkInfo.State.FAILED -> {
                                val error = workInfo.outputData.getString("error") ?: "Download failed"
                                _state.value = DownloadStatus.Error(flavorError.random(), rawError = error)
                                if (error.isNotBlank() && error !in _downloaderLogs.value) {
                                    _downloaderLogs.update { existing ->
                                        if (existing.isEmpty()) error else "$existing\n\n$error"
                                    }
                                }
                                activeProcess = null
                                currentMetadata = null
                            }

                            WorkInfo.State.CANCELLED -> {
                                _state.value = DownloadStatus.Idle
                                activeProcess = null
                                _downloaderLogs.value = ""
                                currentMetadata = null
                            }

                            else -> {}
                        }
                    }
                    .first { it.state.isFinished }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    "DownloadAdmission",
                    "Failed to enqueue id=$requestedId",
                    e
                )
                if (requestedId == null || activeProcess == requestedId) {
                    activeProcess = null
                    downloadErrorHandler(e)
                }
            }
        }
    }

    private fun downloadErrorHandler(e: Exception) {
        Log.e("MetadataFetch", "Fetch failed: ${e.javaClass.simpleName}", e)
        val raw = when (e) {
            is TimeoutCancellationException -> "Timed out waiting for a response, check network connection"
            else -> e.message ?: e.toString()
        }
        if (raw.isNotBlank() && raw !in _downloaderLogs.value) {
            _downloaderLogs.update { existing ->
                if (existing.isEmpty()) raw else "$existing\n\n$raw"
            }
        }
        _state.value = DownloadStatus.Error(flavorError.random(), raw)
    }

    /**
     * Downloader cancel button to clear a process such as:
     * * Handle Mid-download task that's unwanted
     * * Handle the reset process after an error
     * * Clear a successful process.
     * * Kills all processes that were triggered by the user, such as ffmpeg, yt-dlp, aria2, and quickJs.
     */
    fun cancelButton() {
        activeProcess?.let { id ->
            YoutubeDL.destroyProcessById(id)
            workManager.cancelWorkById(id)
        }
        downloaderJob?.cancel()
        downloaderJob = null
        _state.value = DownloadStatus.Idle
        _downloadUrl.value = ""
        _downloaderLogs.value = ""
        activeProcess = null
        currentMetadata = null
    }
}

class DownloaderViewModel(application: Application) : AndroidViewModel(application) {
    companion object {
        private const val MAIN_DOWNLOAD_WORK_NAME = "downmuxer_actived_download"
        private const val QUICK_DOWNLOAD_WORK_NAME = "downmuxer_quick_download"
    }

    val main = DownloadSession(application, MAIN_DOWNLOAD_WORK_NAME, viewModelScope)
    val quick = DownloadSession(application, QUICK_DOWNLOAD_WORK_NAME, viewModelScope)
}
