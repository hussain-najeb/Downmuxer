package org.foss.downmuxer.settings.logic

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.foss.downmuxer.dataStore.DEFAULT_SPONSOR_BLOCK_CATEGORIES
import org.foss.downmuxer.dataStore.DataStoreDownloaderSettings
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.Aria2NextMode
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.Connectivity
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.ExternalDownloaders
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import java.nio.file.Path
import java.util.*


class DownloaderSettingsTest {
    @field:TempDir
    lateinit var tempDir: Path

    private data class Fixture(val repositoryOfTheProdCode: DataStoreDownloaderSettings)

    private fun TestScope.newFixture(): Fixture {
        val file = tempDir.resolve("${UUID.randomUUID()}.preferences_pb").toFile()
        val store = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { file }
        )
        return Fixture(repositoryOfTheProdCode = DataStoreDownloaderSettings(store))
    }

    @Test
    fun `test for production settings`() = runTest {
        val setting = newFixture().repositoryOfTheProdCode


        val categories = setOf("something something categories", "Something Something categories")

        setting.setPlaylistStatus(false)
        setting.setSponsorBlockCategories(categories)
        setting.setSponsorBlock(false)
        setting.setYtdlpDetails(false)
        setting.setFingerprinting(false)
        setting.setQuickJS(false)
        setting.setEmbedThumbnail(false)
        setting.setSleepRequest(1)
        setting.setDownloaderBellState(false)

        val current = setting.settings.first()
        assertFalse(current.playlistStatus)
        assertEquals(categories, current.sponsorBlockCategories)
        assertFalse(current.sponsorBlock)
        assertFalse(current.ytdlpDetails)
        assertFalse(current.fingerprinting)
        assertFalse(current.quickJS)
        assertFalse(current.embedThumbnail)
        assertEquals(1, current.sleepRequest)
        assertFalse(current.downloaderBellState)
    }

    @ParameterizedTest
    @EnumSource(ExternalDownloaders::class)
    fun `test external downloaders and aria2 enums`(externalDownloaders: ExternalDownloaders) = runTest {
        val setting = newFixture().repositoryOfTheProdCode

        setting.setExternalDownloader(externalDownloaders)
        val current = setting.settings.first()
        assertEquals(externalDownloaders, current.externalDownloaders)

        assertEquals(Aria2NextMode.Disabled, current.aria2NextMode)

    }

    @ParameterizedTest
    @EnumSource(Aria2NextMode::class)
    fun `text aria2 enums with external downloaders`(aria2cMode: Aria2NextMode) = runTest {
        val setting = newFixture().repositoryOfTheProdCode

        setting.setExternalDownloader(ExternalDownloaders.FFmpegAsExternal)
        setting.setAria2NextMode(aria2cMode)

        val current = setting.settings.first()
        assertEquals(aria2cMode, current.aria2NextMode)

        val externalDownloaderTests =
            if (aria2cMode == Aria2NextMode.Disabled) ExternalDownloaders.FFmpegAsExternal else ExternalDownloaders.Disabled

        assertEquals(externalDownloaderTests, current.externalDownloaders)
    }

    @Test
    fun `clearing settings restores defaults`() = runTest {
        val setting = newFixture().repositoryOfTheProdCode

        setting.setDownloaderBellState(false)
        setting.setSleepRequest(10)
        setting.setExternalDownloader(ExternalDownloaders.FFmpegAsExternal)
        setting.setYtdlpDetails(false)
        setting.setEmbedThumbnail(false)
        setting.setPlaylistStatus(false)
        setting.setSponsorBlock(false)
        setting.setSponsorBlockCategories(setOf("custom-category"))
        setting.setQuickJS(false)
        setting.setFingerprinting(false)


        setting.resetYtdlp()


        val current = setting.settings.first()
        assertFalse(current.downloaderBellState)
        assertEquals(0, current.sleepRequest)
        assertEquals(Aria2NextMode.Disabled, current.aria2NextMode)
        assertEquals(ExternalDownloaders.YtdlpNativeDownloader, current.externalDownloaders)
        assertTrue(current.ytdlpDetails)
        assertTrue(current.embedThumbnail)
        assertFalse(current.playlistStatus)
        assertTrue(current.sponsorBlock)
        assertEquals(DEFAULT_SPONSOR_BLOCK_CATEGORIES, current.sponsorBlockCategories)
        assertTrue(current.quickJS)
        assertTrue(current.fingerprinting)
    }

    @Test
    fun `reset snapshot restores settings atomically`() = runTest {
        val setting = newFixture().repositoryOfTheProdCode
        val categories = setOf("sponsor", "music_offtopic")

        setting.setSleepRequest(10)
        setting.setAria2NextMode(Aria2NextMode.EdgeCaseOnly)
        setting.setYtdlpDetails(false)
        setting.setEmbedThumbnail(false)
        setting.setPlaylistStatus(true)
        setting.setSponsorBlock(false)
        setting.setSponsorBlockCategories(categories)
        setting.setQuickJS(false)
        setting.setFingerprinting(false)
        setting.setWifi(Connectivity.Wifi)

        val snapshot = setting.resetYtdlp()
        setting.restoreYtdlp(snapshot)

        val current = setting.settings.first()
        assertEquals(10, current.sleepRequest)
        assertEquals(Aria2NextMode.EdgeCaseOnly, current.aria2NextMode)
        assertEquals(ExternalDownloaders.Disabled, current.externalDownloaders)
        assertFalse(current.ytdlpDetails)
        assertFalse(current.embedThumbnail)
        assertTrue(current.playlistStatus)
        assertFalse(current.sponsorBlock)
        assertEquals(categories, current.sponsorBlockCategories)
        assertFalse(current.quickJS)
        assertFalse(current.fingerprinting)
        assertEquals(
            Connectivity.Wifi,
            current.wifi
        )
    }

    @Test
    fun `testing the turned off state of eternal downloader`() = runTest {
        val setting = newFixture().repositoryOfTheProdCode

        setting.setAria2NextMode(Aria2NextMode.EdgeCaseOnly)
        setting.setExternalDownloader(ExternalDownloaders.Disabled)

        assertEquals(Aria2NextMode.EdgeCaseOnly, setting.settings.first().aria2NextMode)
    }


}
