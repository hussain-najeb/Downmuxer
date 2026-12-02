package org.foss.downmuxer.ffmpeg.logic

import android.app.Application
import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.util.Log
import android.webkit.MimeTypeMap
import androidx.core.net.toUri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*


class FFmpegViewModel(application: Application) : AndroidViewModel(application) {

    private val workManager = WorkManager.getInstance(application)

    private val _inputUri = MutableStateFlow<Uri?>(null)
    val inputUri: StateFlow<Uri?> = _inputUri

    private val _ffmpegLogs = MutableStateFlow("")
    val ffmpegLogs: StateFlow<String> = _ffmpegLogs

    private val _state = MutableStateFlow<FFmpegStatus>(FFmpegStatus.Idle)
    val state: StateFlow<FFmpegStatus> = _state

    private var inputKind: MediaKind? = null
    private var inputVideoCodec: String? = null
    private var inputAudioCodec: String? = null
    private var activeProcess: UUID? = null
    private var ffmpegJob: Job? = null

    val flavourMessage = listOf(
        "Oh no, did you convert audio to video?",
        "This is always problematic",
        "Good luck solving it",
        "It's a skill issue"
    )

    private fun fail(flavourFailMessage: String, rawError: String) {
        _state.value = FFmpegStatus.Error(flavourFailMessage, rawError)
    }

    fun clearInputUri() {
        _inputUri.value = null
    }

    fun typeErrorClarification() {
        val context = getApplication<Application>()
        val uri = _inputUri.value
        val mime = uri?.let { context.contentResolver.getType(it) }
        val extension = uri?.let { MimeTypeMap.getFileExtensionFromUrl(it.toString()) }

        fail(
            flavourFailMessage = flavourMessage.random(),
            rawError = "This input is unsupported, check this info:\n" + "uri = $uri\n" + "mime = ${mime ?: "Unknown"}\n" + "extension = ${extension?.takeIf { it.isNotBlank() } ?: "Unknown"}"
        )
    }

    fun applySharedMedia(uri: Uri) {
        if (_state.value !is FFmpegStatus.Converting) {
            loadInputUri(uri)
        }
    }

    fun loadInputUri(uri: Uri) {
        val context = getApplication<Application>()
        _inputUri.value = uri
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (e: SecurityException) {
            Log.w("FFmpegViewModel", "Provider does not grant persistable URI permission for $uri", e)
        }
        updateInputKind()
        if (inputKind == null) {
            typeErrorClarification()
        } else {
            _state.value = FFmpegStatus.MidConversion(inputUri = uri)
        }
    }

    fun updateInputKind() {
        val context = getApplication<Application>()
        val uri = _inputUri.value
        inputKind = uri?.let { detectInputKind(context, it) }
        inputVideoCodec = null
        inputAudioCodec = null
        if (uri != null && inputKind == MediaKind.Video) {
            val extractor = MediaExtractor()
            try {
                extractor.setDataSource(context, uri, null)
                for (i in 0 until extractor.trackCount) {
                    val mime = extractor.getTrackFormat(i).getString(MediaFormat.KEY_MIME) ?: continue
                    when {
                        mime.startsWith("video/") && inputVideoCodec == null -> inputVideoCodec = mime
                        mime.startsWith("audio/") && inputAudioCodec == null -> inputAudioCodec = mime
                    }
                }
            } catch (e: Exception) {
                Log.e("downmuxer ffmpeg error update input kind", "failed for some reason", e)
            } finally {
                extractor.release()
            }
        }
    }

    private val videoRemuxAllowlist = mapOf(
        FFmpegTargetFormat.MP4 to setOf("video/avc", "video/hevc", "video/av01", "video/mp4v-es"),
        FFmpegTargetFormat.MOV to setOf("video/avc", "video/hevc", "video/mp4v-es"),
        FFmpegTargetFormat.AVI to setOf("video/avc", "video/mp4v-es"),
        FFmpegTargetFormat.WEBM to setOf("video/av01", "video/x-vnd.on2.vp8", "video/x-vnd.on2.vp9"),
    )

    private val audioRemuxAllowlist = mapOf(
        FFmpegTargetFormat.MOV to setOf("audio/mp4a-latm", "audio/raw"),
        FFmpegTargetFormat.AVI to setOf("audio/mpeg", "audio/raw"),
    )

    fun isVideoTargetSupported(target: FFmpegTargetFormat): Boolean {
        if (target.category != MediaKind.Video) return true

        val allowedVideo = videoRemuxAllowlist[target]
        val allowedAudio = audioRemuxAllowlist[target]

        val videoOk = inputVideoCodec == null || allowedVideo == null || inputVideoCodec in allowedVideo
        val audioOk = inputAudioCodec == null || allowedAudio == null || inputAudioCodec in allowedAudio
        return videoOk && audioOk
    }

    private fun isConversionAllowed(): Boolean {
        val input = inputKind ?: return false
        return when (input) {
            MediaKind.Audio -> true
            MediaKind.Video -> true
            MediaKind.Image -> true
            else -> false
        }
    }

    fun startingConversion(inputUri: Uri, targetFormat: FFmpegTargetFormat) {
        val context = getApplication<Application>()
        updateInputKind()
        if (!isConversionAllowed()) {
            fail(
                flavourFailMessage = flavourMessage.random(),
                rawError = "Cannot convert $inputKind input to ${targetFormat.descriptor}"
            )
            return
        }

        ffmpegJob = viewModelScope.launch {
            val originalName = getDisplayName(context, inputUri) ?: "Converted_to_${UUID.randomUUID()}"

            val inputData = workDataOf(
                "FFMPEG_URI_FILE" to inputUri.toString(),
                "TARGET_FORMAT" to targetFormat.name,
                "ORIGINAL_FILE_NAME" to originalName,
                "OUTPUT_MIME_TYPE" to targetFormat.mimeType,
            )

            val request = OneTimeWorkRequestBuilder<FFmpegWorker>()
                .setInputData(inputData)
                .build()

            workManager.enqueue(request)
            activeProcess = request.id

            _state.value = FFmpegStatus.Converting(0f, targetFormat, inputUri, _ffmpegLogs.value)

            workManager
                .getWorkInfoByIdFlow(request.id)
                .filterNotNull()
                .onEach { workInfo ->
                    when (workInfo.state) {
                        WorkInfo.State.RUNNING -> {
                            val progress = workInfo.progress.getFloat("progress", 0f)
                            val logs = workInfo.progress.getString("line")

                            if (!logs.isNullOrBlank()) {
                                _ffmpegLogs.update { it + "\n" + logs }
                            }
                            _state.value = FFmpegStatus.Converting(progress, targetFormat, inputUri, _ffmpegLogs.value)
                        }

                        WorkInfo.State.SUCCEEDED -> {
                            val outputFile = workInfo.outputData.getString("outputFile")?.toUri()
                            _state.value = FFmpegStatus.Loaded(targetFormat, inputUri, _ffmpegLogs.value, outputFile = outputFile)
                            activeProcess = null
                        }

                        WorkInfo.State.FAILED -> {
                            val rawError =
                                workInfo.outputData.getString("error") ?: "Unknown error (worker returned no data)"
                            fail(
                                flavourFailMessage = flavourMessage.random(),
                                rawError = rawError
                            )
                            activeProcess = null
                        }

                        WorkInfo.State.CANCELLED -> {
                            _state.value = FFmpegStatus.Idle
                            activeProcess = null
                        }

                        else -> {}
                    }
                }.first { it.state.isFinished }
        }
    }

    fun cancelButton() {
        activeProcess?.let { id ->
            workManager.cancelWorkById(id)
        }
        ffmpegJob?.cancel()
        ffmpegJob = null
        _state.value = FFmpegStatus.Idle
        _inputUri.value = null
        _ffmpegLogs.value = ""
        inputKind = null
        inputVideoCodec = null
        inputAudioCodec = null
        activeProcess = null
    }
}

private fun detectInputKind(context: Context, uri: Uri): MediaKind? {
    val mime = context.contentResolver.getType(uri)
    if (mime != null) {
        return when {
            mime.startsWith("video/") -> MediaKind.Video
            mime.startsWith("audio/") -> MediaKind.Audio
            mime.startsWith("image/") -> MediaKind.Image
            else -> null
        }
    }
    val ext = MimeTypeMap.getFileExtensionFromUrl(uri.toString()).lowercase()
    val guessedMime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: return null
    return when {
        guessedMime.startsWith("video/") -> MediaKind.Video
        guessedMime.startsWith("audio/") -> MediaKind.Audio
        guessedMime.startsWith("image/") -> MediaKind.Image
        else -> null
    }
}

private fun getDisplayName(context: Context, uri: Uri): String? {
    return context.contentResolver.query(
        uri,
        arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
        null, null, null
    )?.use { cursor ->
        if (cursor.moveToFirst()) {
            val inx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (inx >= 0) cursor.getString(inx) else null
        } else null
    }
}
