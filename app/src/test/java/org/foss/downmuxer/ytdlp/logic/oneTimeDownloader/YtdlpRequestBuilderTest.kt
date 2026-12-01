package org.foss.downmuxer.ytdlp.logic.oneTimeDownloader

import org.foss.downmuxer.settings.logic.DownloaderArgsClass
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import org.junit.jupiter.params.provider.ValueSource
// going to be honest, just trust the process, this was gem 4 neon who actually wrote these, i have little to
// no interest in writing tests, that's why i believe in the process, just test em raw with an emu either way.
class YtdlpRequestBuilderTest {

    private val testUrl = "https://example.com/watch?v=abc123"
    private val testOutputPath = "/tmp/downloads/%(title)s.%(ext)s"
    private val testNativeLibDir = "/data/app/lib/arm64"

    private fun build(
        settings: DownloaderArgsClass = DownloaderArgsClass(),
        mode: DownloadMode = DownloadMode.ManualVideo(VideoQuality.Q144),
        url: String = testUrl,
    ) = buildYtdlpRequest(
        url = url,
        outputPath = testOutputPath,
        nativeLibDir = testNativeLibDir,
        settings = settings,
        mode = mode,
    )

    @Test
    fun alwaysIncludesBaselineFlagsOutputPathAndUrl() {
        val request = build(
            settings = DownloaderArgsClass(
                quickJS = false,
                fingerprinting = false,
                sponsorBlock = false,
                embedThumbnail = false,
                ytdlpDetails = false,
                externalDownloaders = ExternalDownloaders.Disabled,
            )
        )

        assertTrue(request.hasOption("--no-simulate"))
        assertTrue(request.hasOption("--progress"))
        assertTrue(request.hasOption("-i"))
        assertTrue(request.hasOption("--embed-metadata"))
        assertEquals(testOutputPath, request.getOption("-o"))
        assertTrue(request.getOption("--print")?.startsWith("before_dl:$DOWNMUXER_METADATA_MARKER") == true)
        assertTrue(testUrl in request.buildCommand())
    }

    @Test
    fun quickJsAndFingerprintingToggleCorrectly() {
        val enabled = build(DownloaderArgsClass(quickJS = true, fingerprinting = true))
        assertEquals("quickjs:$testNativeLibDir/libqjs-cli.so", enabled.getOption("--js-runtimes"))
        assertEquals("chrome", enabled.getOption("--impersonate"))

        val disabled = build(DownloaderArgsClass(quickJS = false, fingerprinting = false))
        assertFalse(disabled.hasOption("--js-runtimes"))
        assertFalse(disabled.hasOption("--impersonate"))
    }

    @Test
    fun ipvConnectionEmitsExpectedFlag() {
        val ipv4 = build(DownloaderArgsClass(ipvConnection = IpvConnection.Ipv4))
        assertTrue(ipv4.hasOption("--force-ipv4"))
        assertFalse(ipv4.hasOption("--force-ipv6"))

        val ipv6 = build(DownloaderArgsClass(ipvConnection = IpvConnection.Ipv6))
        assertTrue(ipv6.hasOption("--force-ipv6"))
        assertFalse(ipv6.hasOption("--force-ipv4"))

        val disabled = build(DownloaderArgsClass(ipvConnection = IpvConnection.Disabled))
        assertFalse(disabled.hasOption("--force-ipv4"))
        assertFalse(disabled.hasOption("--force-ipv6"))
    }

    @Test
    fun sleepRequestAndRetryOptionsRespectThresholds() {
        val atThreshold = build(
            DownloaderArgsClass(
                sleepRequest = 0,
                fragRetries = 10,
                retries = 10,
            )
        )
        assertFalse(atThreshold.hasOption("--sleep-requests"))
        assertFalse(atThreshold.hasOption("--fragment-retries"))
        assertFalse(atThreshold.hasOption("--retries"))

        val aboveThreshold = build(
            DownloaderArgsClass(
                sleepRequest = 3,
                fragRetries = 15,
                retries = 20,
            )
        )
        assertEquals("3", aboveThreshold.getOption("--sleep-requests"))
        assertEquals("15", aboveThreshold.getOption("--fragment-retries"))
        assertEquals("20", aboveThreshold.getOption("--retries"))
    }

    @Test
    fun sponsorBlockRequiresBothToggleAndNonEmptyCategories() {
        val categories = linkedSetOf("sponsor", "selfpromo", "intro")

        val enabled = build(
            DownloaderArgsClass(sponsorBlock = true, sponsorBlockCategories = categories)
        )
        assertEquals("sponsor,selfpromo,intro", enabled.getOption("--sponsorblock-remove"))

        val disabled = build(
            DownloaderArgsClass(sponsorBlock = false, sponsorBlockCategories = categories)
        )
        assertFalse(disabled.hasOption("--sponsorblock-remove"))

        val emptyCategories = build(
            DownloaderArgsClass(sponsorBlock = true, sponsorBlockCategories = emptySet())
        )
        assertFalse(emptyCategories.hasOption("--sponsorblock-remove"))
    }

    @Test
    fun aria2AlwaysOverridesExternalDownloaders() {
        val request = build(
            settings = DownloaderArgsClass(
                aria2NextMode = Aria2NextMode.Always,
                externalDownloaders = ExternalDownloaders.FFmpegAsExternal,
            ),
            mode = DownloadMode.ManualVideo(VideoQuality.UHD4K),
        )

        assertEquals("libaria2c.so", request.getOption("--downloader"))
        assertEquals(
            "aria2c:--summary-interval=1 -x 12 -s 12 -k 1M",
            request.getOption("--external-downloader-args"),
        )
        assertFalse(request.hasOption("--hls-prefer-ffmpeg"))
        assertFalse(request.hasOption("--concurrent-fragments"))
    }

    @Test
    fun aria2EdgeCaseOnlySkipsManual4kAndUsesAria2Otherwise() {
        val settings = DownloaderArgsClass(
            aria2NextMode = Aria2NextMode.EdgeCaseOnly,
            externalDownloaders = ExternalDownloaders.YtdlpNativeDownloader,
        )

        val manual4k = build(settings = settings, mode = DownloadMode.ManualVideo(VideoQuality.UHD4K))
        assertFalse(manual4k.hasOption("--downloader"))
        assertFalse(manual4k.hasOption("--external-downloader-args"))
        assertEquals("8", manual4k.getOption("--concurrent-fragments"))

        val manual1440 = build(settings = settings, mode = DownloadMode.ManualVideo(VideoQuality.Q1440))
        assertEquals("libaria2c.so", manual1440.getOption("--downloader"))
        assertFalse(manual1440.hasOption("--concurrent-fragments"))

        val manualAudio = build(settings = settings, mode = DownloadMode.ManualAudio(AudioQuality.BEST))
        assertEquals("libaria2c.so", manualAudio.getOption("--downloader"))

        val quick = build(settings = settings, mode = DownloadMode.Quick)
        assertEquals("libaria2c.so", quick.getOption("--downloader"))

        val sequential = build(settings = settings, mode = DownloadMode.Sequential)
        assertEquals("libaria2c.so", sequential.getOption("--downloader"))
    }

    @Test
    fun externalDownloadersApplyWhenAria2IsDisabled() {
        val ffmpeg = build(
            DownloaderArgsClass(
                aria2NextMode = Aria2NextMode.Disabled,
                externalDownloaders = ExternalDownloaders.FFmpegAsExternal,
            )
        )
        assertTrue(ffmpeg.hasOption("--hls-prefer-ffmpeg"))
        assertFalse(ffmpeg.hasOption("--concurrent-fragments"))
        assertFalse(ffmpeg.hasOption("--downloader"))

        val native = build(
            DownloaderArgsClass(
                aria2NextMode = Aria2NextMode.Disabled,
                externalDownloaders = ExternalDownloaders.YtdlpNativeDownloader,
            )
        )
        assertEquals("8", native.getOption("--concurrent-fragments"))
        assertFalse(native.hasOption("--hls-prefer-ffmpeg"))

        val disabled = build(
            DownloaderArgsClass(
                aria2NextMode = Aria2NextMode.Disabled,
                externalDownloaders = ExternalDownloaders.Disabled,
            )
        )
        assertFalse(disabled.hasOption("--hls-prefer-ffmpeg"))
        assertFalse(disabled.hasOption("--concurrent-fragments"))
        assertFalse(disabled.hasOption("--downloader"))
    }

    @ParameterizedTest
    @EnumSource(ThumbnailFormat::class, names = ["Png", "Jpeg", "WebP"])
    fun embedThumbnailEmitsConvertAndEmbedForSupportedVideoContainers(thumbFormat: ThumbnailFormat) {
        val request = build(
            DownloaderArgsClass(
                embedThumbnail = true,
                thumbnailFormat = thumbFormat,
                videoFormat = VideoFormat.Mp4Format,
            )
        )

        assertEquals(thumbFormat.thumbnailFormat, request.getOption("--convert-thumbnails"))
        assertTrue(request.hasOption("--embed-thumbnail"))
    }

    @Test
    fun embedThumbnailIsSkippedWhenDisabledOrUnsupportedContainer() {
        val disabled = build(DownloaderArgsClass(embedThumbnail = false, thumbnailFormat = ThumbnailFormat.Png))
        assertFalse(disabled.hasOption("--embed-thumbnail"))
        assertFalse(disabled.hasOption("--convert-thumbnails"))

        val off = build(DownloaderArgsClass(embedThumbnail = true, thumbnailFormat = ThumbnailFormat.Off))
        assertFalse(off.hasOption("--embed-thumbnail"))
        assertFalse(off.hasOption("--convert-thumbnails"))

        val avi = build(
            DownloaderArgsClass(
                embedThumbnail = true,
                thumbnailFormat = ThumbnailFormat.Png,
                videoFormat = VideoFormat.AviFormat,
            )
        )
        assertFalse(avi.hasOption("--embed-thumbnail"))

        val webm = build(
            DownloaderArgsClass(
                embedThumbnail = true,
                thumbnailFormat = ThumbnailFormat.Png,
                videoFormat = VideoFormat.WebMFormat,
            )
        )
        assertFalse(webm.hasOption("--embed-thumbnail"))
    }

    @ParameterizedTest
    @ValueSource(booleans = [true, false])
    fun playlistAndVerboseFlagsReflectSettings(enabled: Boolean) {
        val request = build(
            DownloaderArgsClass(
                playlistStatus = enabled,
                ytdlpDetails = enabled,
            )
        )

        assertEquals(enabled, request.hasOption("--yes-playlist"))
        assertEquals(!enabled, request.hasOption("--no-playlist"))
        assertEquals(enabled, request.hasOption("-v"))
    }

    @ParameterizedTest
    @EnumSource(AudioQuality::class)
    fun manualAudioModeEmitsAudioExtractionFlags(quality: AudioQuality) {
        val request = build(
            settings = DownloaderArgsClass(audioFormat = AudioFormat.FlacFormat, videoComp = true),
            mode = DownloadMode.ManualAudio(quality),
        )

        assertTrue(request.hasOption("-x"))
        assertEquals("flac", request.getOption("--audio-format"))
        assertEquals(quality.audioQuality, request.getOption("--audio-quality"))
        assertFalse(request.hasOption("-f"))
        assertFalse(request.hasOption("--recode-video"))
        assertFalse(request.hasOption("--merge-output-format"))
    }

    @ParameterizedTest
    @EnumSource(VideoQuality::class)
    fun manualVideoModeEmitsFormatSelectorAndOptionalRecode(quality: VideoQuality) {
        val noRecode = build(
            settings = DownloaderArgsClass(videoComp = false, videoFormat = VideoFormat.Mkv),
            mode = DownloadMode.ManualVideo(quality),
        )
        assertEquals(quality.videoQuality, noRecode.getOption("-f"))
        assertFalse(noRecode.hasOption("-x"))
        assertFalse(noRecode.hasOption("--recode-video"))

        val withRecode = build(
            settings = DownloaderArgsClass(videoComp = true, videoFormat = VideoFormat.Mkv),
            mode = DownloadMode.ManualVideo(quality),
        )
        assertEquals(quality.videoQuality, withRecode.getOption("-f"))
        assertEquals("mkv", withRecode.getOption("--recode-video"))
    }

    @Test
    fun quickDownloadModeHandlesAudioAndVideoFormats() {
        val quickAudio = build(
            settings = DownloaderArgsClass(
                quickFormat = QuickDownloadFormats.QuickAudio,
                quickAudio = QuickAudioQuality.High,
            ),
            mode = DownloadMode.Quick,
        )
        assertTrue(quickAudio.hasOption("-x"))
        assertEquals("mp3", quickAudio.getOption("--audio-format"))
        assertEquals(QuickAudioQuality.High.quickDownloadAudioQuality, quickAudio.getOption("--audio-quality"))
        assertFalse(quickAudio.hasOption("-f"))

        val quickVideo = build(
            settings = DownloaderArgsClass(
                quickFormat = QuickDownloadFormats.QuickVideo,
                quickVideo = QuickVideoQuality.HD720,
                videoComp = true,
            ),
            mode = DownloadMode.Quick,
        )
        assertEquals(QuickVideoQuality.HD720.quickDownloadVideoQuality, quickVideo.getOption("-f"))
        assertEquals("mp4", quickVideo.getOption("--merge-output-format"))
        assertFalse(quickVideo.hasOption("-x"))
        assertFalse(quickVideo.hasOption("--recode-video"))
    }

    @ParameterizedTest
    @EnumSource(SeqVideoQuality::class)
    fun sequentialVideoModeUsesConfiguredQualityAndMergeFormat(quality: SeqVideoQuality) {
        val request = build(
            settings = DownloaderArgsClass(
                seqFormat = SeqFormat.SeqVideo,
                seqVideo = quality,
            ),
            mode = DownloadMode.Sequential,
        )

        assertEquals(quality.seqVideoQuality, request.getOption("-f"))
        assertEquals("mp4", request.getOption("--merge-output-format"))
        assertFalse(request.hasOption("-x"))
    }

    @ParameterizedTest
    @EnumSource(SeqAudioQuality::class)
    fun sequentialAudioModeExtractsAudioWithConfiguredQuality(quality: SeqAudioQuality) {
        val request = build(
            settings = DownloaderArgsClass(
                seqFormat = SeqFormat.SeqAudio,
                seqAudio = quality,
            ),
            mode = DownloadMode.Sequential,
        )

        assertTrue(request.hasOption("-x"))
        assertEquals("mp3", request.getOption("--audio-format"))
        assertEquals(quality.seqAudioQuality, request.getOption("--audio-quality"))
        assertFalse(request.hasOption("-f"))
    }
}
