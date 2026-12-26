package org.foss.downmuxer.settings.logic

import org.foss.downmuxer.dataStore.DEFAULT_SPONSOR_BLOCK_CATEGORIES
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.*

data class DownloaderArgsClass (
    val downloaderBellState: Boolean = false,
    val sleepRequest: Int = 0,
    val fragRetries: Int = 10,
    val retries: Int = 10,
    val embedThumbnail: Boolean = true,
    val quickJS: Boolean = true,
    val fingerprinting: Boolean = true,
    val aria2NextMode: Aria2NextMode = Aria2NextMode.Disabled,
    val thumbnailFormat: ThumbnailFormat = ThumbnailFormat.Png,
    val audioFormat: AudioFormat = AudioFormat.Mp3Format,
    val videoFormat: VideoFormat = VideoFormat.Mp4Format,
    val videoComp: Boolean = false,
    val externalDownloaders: ExternalDownloaders = ExternalDownloaders.YtdlpNativeDownloader,
    val history: Boolean = true,
    val ytdlpDetails: Boolean = true,
    val sponsorBlock: Boolean = true,
    val playlistStatus: Boolean = false,
    val sponsorBlockCategories: Set<String> = DEFAULT_SPONSOR_BLOCK_CATEGORIES,
    val updateReminder: Boolean = true,
    val ytdlpChannel: YtdlpChannel = YtdlpChannel.Nightly,
    val wifi: Connectivity = Connectivity.Any,
    val ipvConnection: IpvConnection = IpvConnection.Disabled,
    val quickDownloads: Boolean = true,
    val quickFormat: QuickDownloadFormats = QuickDownloadFormats.QuickVideo,
    val quickVideo: QuickVideoQuality = QuickVideoQuality.HD1080,
    val quickAudio: QuickAudioQuality = QuickAudioQuality.Best,
    val seqFormat: SeqFormat = SeqFormat.SeqVideo,
    val seqAudio: SeqAudioQuality = SeqAudioQuality.Best,
    val seqVideo: SeqVideoQuality = SeqVideoQuality.HD720,
)