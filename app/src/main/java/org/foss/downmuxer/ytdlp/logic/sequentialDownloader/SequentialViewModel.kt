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
import org.foss.youtube.next.YoutubeDL
import java.util.*
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.cancellation.CancellationException

const val SEQUENTIAL_URL = "seq_url"
private const val SEQUENTIAL_WORK_NAME = "sequential_download_queue"
private const val SEQ_INDEX_TAG_PREFIX = "seq_idx:"
private const val SEQ_URL_TAG_PREFIX = "seq_url:"

object SequentialCancelStore {
    private val cancelledIds = ConcurrentHashMap.newKeySet<UUID>()
    fun markCancelled(id: UUID) { cancelledIds.add(id) }
    fun consume(id: UUID): Boolean = cancelledIds.remove(id)
    fun clear() { cancelledIds.clear() }
}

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

    init { reconnectActiveQueue() }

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
            var requests: List<OneTimeWorkRequest> = emptyList()
            try {
                val settings = settingsTab.settings.first()
                val ytdlpDetails = settings.ytdlpDetails
                val wifiConstraint = settings.wifi.toWorkConstraints()

                SequentialCancelStore.clear()
                requests = urls.mapIndexed { index, url ->
                    OneTimeWorkRequestBuilder<DownloadWorker>()
                        .addTag("destroy-all-workers")
                        .addTag("$SEQ_INDEX_TAG_PREFIX$index")
                        .addTag("$SEQ_URL_TAG_PREFIX$url")
                        .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                        .setInputData(workDataOf(SEQUENTIAL_URL to url))
                        .setConstraints(wifiConstraint)
                        .build()
                }

                val initialItems = requests.mapIndexed { index, request ->
                    SequentialItem(id = request.id, url = urls[index])
                }
                allIDs = requests.map { it.id }
                _state.value = SequentialDownloadQueueState(
                    phase = SequentialStatus.SeqDownload,
                    items = initialItems
                )

                var continuation = workManager.beginUniqueWork(
                    SEQUENTIAL_WORK_NAME,
                    ExistingWorkPolicy.REPLACE,
                    requests.first()
                )
                for (request in requests.drop(1)) {
                    continuation = continuation.then(request)
                }
                continuation.enqueue()

                observeQueue(trackedIds = allIDs.toSet(), ytdlpDetails = ytdlpDetails)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("DownloadAdmission", "Failed to enqueue id=$requests", e)
                _state.update { it.copy(phase = SequentialStatus.SeqDone) }
            }
        }
    }

    private fun reconnectActiveQueue() {
        downloaderJob = viewModelScope.launch {
            try {
                val existing = workManager.getWorkInfosForUniqueWorkFlow(SEQUENTIAL_WORK_NAME).first()
                val hasActive = existing.any {
                    it.state == WorkInfo.State.ENQUEUED ||
                         it.state == WorkInfo.State.RUNNING ||
                         it.state == WorkInfo.State.BLOCKED
                }
                if (!hasActive) return@launch

                val ordered = existing.sortedBy { info ->
                    info.tags.firstOrNull { it.startsWith(SEQ_INDEX_TAG_PREFIX) }
                        ?.removePrefix(SEQ_INDEX_TAG_PREFIX)
                        ?.toIntOrNull()
                        ?: Int.MAX_VALUE
                }
                val items = ordered.map { info ->
                    val url = info.tags.firstOrNull { it.startsWith(SEQ_URL_TAG_PREFIX) }
                        ?.removePrefix(SEQ_URL_TAG_PREFIX)
                        .orEmpty()
                    SequentialItem(id = info.id, url = url)
                }
                allIDs = items.map { it.id }
                _state.value = SequentialDownloadQueueState(
                    phase = SequentialStatus.SeqDownload,
                    items = items
                )
                val ytdlpDetails = settingsTab.settings.first().ytdlpDetails
                observeQueue(trackedIds = allIDs.toSet(), ytdlpDetails = ytdlpDetails)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("SequentialViewModel", "Failed to reconnect active queue", e)
            }
        }
    }

    private suspend fun observeQueue(trackedIds: Set<UUID>, ytdlpDetails: Boolean) {
        val metadataById = mutableMapOf<UUID, DownloadMetadata>()
        val lastLogById = mutableMapOf<UUID, String>()

        workManager.getWorkInfosForUniqueWorkFlow(SEQUENTIAL_WORK_NAME)
            .takeWhile { workInfos ->
                val relevant = workInfos.filter { it.id in trackedIds }
                if (relevant.isEmpty()) return@takeWhile true

                for (workInfo in relevant) {
                    applyWorkInfo(
                        workInfo = workInfo,
                        ytdlpDetails = ytdlpDetails,
                        metadataById = metadataById,
                        lastLogById = lastLogById
                    )
                }

                val allFinished = relevant.size == trackedIds.size && relevant.all { it.state.isFinished }
                if (allFinished) {
                    _state.update { it.copy(phase = SequentialStatus.SeqDone) }
                }
                !allFinished
            }
            .collect()
    }

    private fun applyWorkInfo(
        workInfo: WorkInfo,
        ytdlpDetails: Boolean,
        metadataById: MutableMap<UUID, DownloadMetadata>,
        lastLogById: MutableMap<UUID, String>
    ) {
        val id = workInfo.id
        when (workInfo.state) {
            WorkInfo.State.RUNNING -> {
                if (metadataById[id] == null) {
                    workInfo.progress.getString("metadataJson")?.let { json ->
                        parseYtdlpMetadataJson(json)?.let { metadataById[id] = it }
                    }
                }
                val currentMetadata = metadataById[id]
                val progress = workInfo.progress.getFloat("progress", 0f)
                val logChunk = workInfo.progress.getString("text")
                val newLogChunk = logChunk?.takeIf {
                    ytdlpDetails && it.isNotBlank() && it != lastLogById[id]
                }
                if (newLogChunk != null) {
                    lastLogById[id] = newLogChunk
                }

                updateItem(id) { item ->
                    if (item.status == SequentialItemStatus.Cancelled) return@updateItem item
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

            WorkInfo.State.SUCCEEDED -> {
                val cancelled = workInfo.outputData.getBoolean("cancelled", false)
                val error = workInfo.outputData.getString("error")
                when {
                    cancelled -> {
                        updateItem(id) { item ->
                            item.copy(status = SequentialItemStatus.Cancelled)
                        }
                    }

                    error != null -> {
                        updateItem(id) { item ->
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
                    }

                    else -> {
                        val metadata = metadataById[id] ?: workInfo.outputData.getString("metadataJson")
                            ?.let { parseYtdlpMetadataJson(it) }
                        updateItem(id) { item ->
                            item.copy(
                                status = SequentialItemStatus.Completed,
                                progress = 100f,
                                metadata = metadata ?: item.metadata
                            )
                        }
                    }
                }
            }

            WorkInfo.State.FAILED -> {
                val error = workInfo.outputData.getString("error") ?: "Download failed"
                updateItem(id) { item ->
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
            }

            WorkInfo.State.CANCELLED -> {
                updateItem(id) { item ->
                    item.copy(status = SequentialItemStatus.Cancelled)
                }
            }

            else -> {}
        }
    }

    fun allDestroyer() {
        SequentialCancelStore.clear()
        workManager.cancelUniqueWork(SEQUENTIAL_WORK_NAME)
        workManager.cancelAllWorkByTag("destroy-all-workers")
        downloaderJob?.cancel()
        _downloadUrl.value = listOf(SequentialItem())
        _selectedLogItemId.value = null
        _state.value = SequentialDownloadQueueState(phase = SequentialStatus.SeqIdle)
    }

    fun singleProcessDestroyer(index: Int) {
        val requestId = allIDs.getOrNull(index) ?: return
        SequentialCancelStore.markCancelled(requestId)
        updateItem(requestId) { item ->
            item.copy(status = SequentialItemStatus.Cancelled)
        }
        YoutubeDL.destroyProcessById(requestId)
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
