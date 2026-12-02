package org.foss.downmuxer.ytdlp.logic.sequentialDownloader

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.foss.downmuxer.dataStore.DataStoreDownloaderSettings
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.*
import java.util.*
import kotlin.coroutines.cancellation.CancellationException

const val SEQUENTIAL_URL = "seq_url"

class SequentialViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsTab = DataStoreDownloaderSettings(application)
    private val workManager = WorkManager.getInstance(application)

    private val _state = MutableStateFlow(SequentialDownloadQueueState(phase = SequentialStatus.SeqIdle))
    val state: StateFlow<SequentialDownloadQueueState> = _state

    private val _selectedLogItemId = MutableStateFlow<UUID?>(null)
    val selectedLogItemId: StateFlow<UUID?> = _selectedLogItemId

    private val _showModalSheet = MutableStateFlow(false)
    val showModalSheet: StateFlow<Boolean> = _showModalSheet

    private val _downloadUrl = MutableStateFlow(listOf(SequentialItem()))
    val downloadUrl: StateFlow<List<SequentialItem>> = _downloadUrl

    private var downloaderJob: Job? = null
    private var allIDs: List<UUID> = emptyList()
    private val skippedID = mutableSetOf<UUID>()

    fun addUrlField() {
        _downloadUrl.update { it + SequentialItem() }
    }

    fun updateUrlField(id: UUID, value: String) {
        _downloadUrl.update { list ->
            list.map { if (it.id == id) it.copy(url = value) else it }
        }
    }

    fun removeUrlField(id: UUID) {
        _downloadUrl.update { list -> list.filterNot { it.id == id } }
    }

    fun selectLogItem(id: UUID?) {
        _selectedLogItemId.value = id
    }

    fun startSequentiallyDownloading(urls: List<String>) {
        if (urls.isEmpty()) return

        _selectedLogItemId.value = null
        _state.value = SequentialDownloadQueueState(phase = SequentialStatus.SeqDownload)

        downloaderJob?.cancel()
        downloaderJob = viewModelScope.launch {
            var requestedUrlBuilder: List<OneTimeWorkRequest> = emptyList()
            try {
                val settings = settingsTab.settings.first()
                val ytdlpDetails = settings.ytdlpDetails
                val wifiConstraint = settings.wifi.toWorkConstraints()

                requestedUrlBuilder = urls.map { url ->
                    OneTimeWorkRequestBuilder<DownloadWorker>().addTag("destroy-all-workers")
                        .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                        .setInputData(
                            workDataOf(
                                SEQUENTIAL_URL to url
                            )
                        ).setConstraints(wifiConstraint).build()
                }

                _state.value = SequentialDownloadQueueState(
                    phase = SequentialStatus.SeqDownload,
                    items = requestedUrlBuilder.mapIndexed { index, request ->
                        SequentialItem(
                            id = request.id, url = urls[index]
                        )
                    }
                )
                allIDs = requestedUrlBuilder.map { it.id }
                skippedID.clear()

                for (request in requestedUrlBuilder) {
                    if (request.id in skippedID) {
                        continue
                    }
                    var currentMetadata: DownloadMetadata? = null
                    var lastLogChunk: String? = null
                    workManager.enqueue(request)

                    val finished = workManager.getWorkInfoByIdFlow(request.id).filterNotNull().onEach { workInfo ->
                        if (workInfo.state == WorkInfo.State.RUNNING) {
                            if (currentMetadata == null) {
                                workInfo.progress.getString("metadataJson")?.let { json ->
                                    currentMetadata = parseYtdlpMetadataJson(json)
                                }
                            }
                            val progress = workInfo.progress.getFloat("progress", 0f)
                            val logChunk = workInfo.progress.getString("text")
                            val newLogChunk = logChunk?.takeIf {
                                ytdlpDetails && it.isNotBlank() && it != lastLogChunk
                            }
                            if (newLogChunk != null) {
                                lastLogChunk = newLogChunk
                            }

                            updateItem(request.id) { item ->
                                item.copy(
                                    status = if (currentMetadata == null) {
                                        SequentialItemStatus.FetchingMetadata
                                    } else {
                                        SequentialItemStatus.Downloading
                                    },
                                    progress = progress,
                                    metadata = currentMetadata,
                                    logs = when {
                                        newLogChunk == null -> item.logs
                                        item.logs.isEmpty() -> newLogChunk
                                        else -> "${item.logs}\n$newLogChunk"
                                    }
                                )
                            }
                        }
                    }.first { workInfo ->
                        workInfo.state.isFinished
                    }

                    when (finished.state) {
                        WorkInfo.State.SUCCEEDED -> {
                            val metadata = currentMetadata ?: finished.outputData.getString("metadataJson")
                                ?.let { parseYtdlpMetadataJson(it) }
                            updateItem(request.id) { item ->
                                item.copy(
                                    status = SequentialItemStatus.Completed,
                                    progress = 100f,
                                    metadata = metadata
                                )
                            }
                        }

                        WorkInfo.State.FAILED -> {
                            val error = finished.outputData.getString("error") ?: "Download failed"

                            updateItem(request.id) { item ->
                                val updatedLogs = when {
                                    error in item.logs -> item.logs
                                    item.logs.isBlank() -> error
                                    else -> "${item.logs}\n\n$error"
                                }
                                item.copy(
                                    status = SequentialItemStatus.Failed,
                                    error = error,
                                    logs = updatedLogs
                                )
                            }

                            continue
                        }

                        WorkInfo.State.CANCELLED -> {
                            updateItem(request.id) { item ->
                                item.copy(
                                    status = SequentialItemStatus.Cancelled
                                )
                            }

                            continue
                        }

                        else -> {}
                    }
                }
                _state.update { it.copy(phase = SequentialStatus.SeqDone) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("DownloadAdmission", "Failed to enqueue id=$requestedUrlBuilder", e)
                _state.update { it.copy(phase = SequentialStatus.SeqDone) }
            }
        }
    }

    fun allDestroyer() {
        workManager.cancelAllWorkByTag("destroy-all-workers")
        downloaderJob?.cancel()
        _downloadUrl.value = listOf(SequentialItem())
        skippedID.clear()
        _selectedLogItemId.value = null
        _state.value = SequentialDownloadQueueState(phase = SequentialStatus.SeqIdle)
    }

    fun singleProcessDestroyer(index: Int) {
        val requestId = allIDs.getOrNull(index) ?: return
        skippedID += requestId
        updateItem(requestId) { item ->
            item.copy(status = SequentialItemStatus.Cancelled)
        }
        workManager.cancelWorkById(requestId)
    }

    fun hideDeleteDialog() {
        _showModalSheet.value = false
    }

    fun showBottomSheet() {
        _showModalSheet.value = true
    }

    private fun updateItem(
        id: UUID,
        update: (SequentialItem) -> SequentialItem
    ) {
        _state.update { current ->
            current.copy(
                items = current.items.map { item ->
                    if (item.id == id) update(item) else item
                }
            )
        }
    }
}
