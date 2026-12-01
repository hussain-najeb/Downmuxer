package org.foss.downmuxer.ytdlp.logic.oneTimeDownloader

import android.content.Context
import android.os.Environment
import org.foss.downmuxer.settings.logic.DownloaderArgsClass
import org.foss.downmuxer.utils.CopiedFile
import org.foss.youtube.next.YoutubeDLRequest
import java.io.File
import java.util.*

/*
TODO. I probably need BG-Utils with deno JS runtime with ytdlp PO solver in the main lib, could be a PR and some change, just chuck in the whole thing
THEMOSTCOMPLETEYTDLPCLIENTINTHEWORLD
 */


const val DOWNMUXER_METADATA_MARKER = "DOWNMUXER_METADATA_JSON:"

suspend fun downloaderLogic(
    context: Context,
    url: String,
    taskId: UUID,
    settings: DownloaderArgsClass,
    mode: DownloadMode,
    onUpdate: (Float, String) -> Unit
): List<CopiedFile> {
    val baseDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
    val downloadDir = File(baseDir, taskId.toString()).apply { mkdirs() }
    val outputPath = "${downloadDir.absolutePath}/%(title)s.%(ext)s"

    val request = buildYtdlpRequest(
        url = url,
        outputPath = outputPath,
        nativeLibDir = context.applicationInfo.nativeLibraryDir,
        settings = settings,
        mode = mode
    )

    try {
        return execution(downloadDir, request, taskId, onUpdate, context)
    } finally {
        downloadDir.deleteRecursively()
    }
}

fun buildYtdlpRequest(
    url: String,
    outputPath: String,
    nativeLibDir: String,
    settings: DownloaderArgsClass,
    mode: DownloadMode
): YoutubeDLRequest {
    val request = YoutubeDLRequest(url)

    request.addOption("--no-simulate")
    request.addOption(
        "--print",
        "before_dl:$DOWNMUXER_METADATA_MARKER%(.{id,extractor_key,title,thumbnail,duration,uploader,filesize,filesize_approx,resolution,abr,ext,webpage_url})j"
    )
    request.addOption("--progress")

    if (settings.quickJS) {
        request.addOption(
            "--js-runtimes",
            "quickjs:$nativeLibDir/libqjs-cli.so"
        )
    }

    if (settings.fingerprinting) {
        request.addOption("--impersonate", "chrome")
    }

    when (settings.ipvConnection) {
        IpvConnection.Ipv6 -> request.addOption("--force-ipv6")
        IpvConnection.Ipv4 -> request.addOption("--force-ipv4")
        IpvConnection.Disabled -> Unit
    }

    if (settings.sleepRequest > 0) {
        request.addOption("--sleep-requests", settings.sleepRequest)
    }

    if (settings.fragRetries > 10) {
        request.addOption("--fragment-retries", argument = settings.fragRetries)
    }

    if (settings.retries > 10) {
        request.addOption("--retries", settings.retries)
    }

    if (settings.sponsorBlock && settings.sponsorBlockCategories.isNotEmpty()) {
        request.addOption("--sponsorblock-remove", settings.sponsorBlockCategories.joinToString(","))
    }

    val shouldUseAria2 = when (settings.aria2NextMode) {
        Aria2NextMode.Always -> true
        Aria2NextMode.EdgeCaseOnly -> (mode as? DownloadMode.ManualVideo)?.quality != VideoQuality.UHD4K
        Aria2NextMode.Disabled -> false
    }

    val aria2Argument = "aria2c:--summary-interval=1 -x 12 -s 12 -k 1M"

    if (shouldUseAria2) {
        request.addOption("--downloader", "libaria2c.so")
        request.addOption("--external-downloader-args", aria2Argument)
    }

    when {
        shouldUseAria2 -> Unit
        settings.externalDownloaders == ExternalDownloaders.FFmpegAsExternal -> {
            request.addOption("--hls-prefer-ffmpeg")
        }

        settings.externalDownloaders == ExternalDownloaders.YtdlpNativeDownloader -> {
            request.addOption("--concurrent-fragments", 8)
        }

        else -> Unit
    }

    if (settings.embedThumbnail &&
        settings.thumbnailFormat != ThumbnailFormat.Off &&
        settings.videoFormat != VideoFormat.AviFormat &&
        settings.videoFormat != VideoFormat.WebMFormat
    ) {
        request.addOption("--convert-thumbnails", argument = settings.thumbnailFormat.thumbnailFormat)
        request.addOption("--embed-thumbnail")
    }

    if (settings.playlistStatus) request.addOption("--yes-playlist") else request.addOption("--no-playlist")

    when (mode) {
        is DownloadMode.ManualAudio -> {
            request.addOption("-x")
            request.addOption("--audio-format", settings.audioFormat.audioFormats)
            request.addOption("--audio-quality", mode.quality.audioQuality)
        }

        is DownloadMode.ManualVideo -> {
            request.addOption("-f", mode.quality.videoQuality)
            if (settings.videoComp) {
                request.addOption("--recode-video", settings.videoFormat.videoFormat)
            }
        }

        DownloadMode.Quick -> when (settings.quickFormat) {
            QuickDownloadFormats.QuickAudio -> {
                request.addOption("-x")
                request.addOption("--audio-format", settings.quickFormat.quickDownloadFormats)
                request.addOption("--audio-quality", settings.quickAudio.quickDownloadAudioQuality)
            }

            QuickDownloadFormats.QuickVideo -> {
                request.addOption("-f", settings.quickVideo.quickDownloadVideoQuality)
                request.addOption("--merge-output-format", settings.quickFormat.quickDownloadFormats)
            }
        }

        DownloadMode.Sequential -> when (settings.seqFormat) {
            SeqFormat.SeqAudio -> {
                request.addOption("-x")
                request.addOption("--audio-format", settings.seqFormat.seqFormat)
                request.addOption("--audio-quality", settings.seqAudio.seqAudioQuality)
            }

            SeqFormat.SeqVideo -> {
                request.addOption("-f", settings.seqVideo.seqVideoQuality)
                request.addOption("--merge-output-format", settings.seqFormat.seqFormat)
            }
        }
    }

    if (settings.ytdlpDetails) {
        request.addOption("-v")
    }
    request.addOption("-i")
    request.addOption("--embed-metadata")
    request.addOption("-o", outputPath)

    return request
}
