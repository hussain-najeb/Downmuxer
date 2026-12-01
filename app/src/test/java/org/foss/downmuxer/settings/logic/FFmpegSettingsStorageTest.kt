package org.foss.downmuxer.settings.logic

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.foss.downmuxer.dataStore.DataStoreFFmpegSettings
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import java.util.*


class FFmpegSettingsStorageTest {
    @field:TempDir
    lateinit var tempDir: Path

    private data class Fixture(val repositoryOfTheProdCode: DataStoreFFmpegSettings)

    private fun TestScope.newFixture(): Fixture {
        val file = tempDir.resolve("${UUID.randomUUID()}.preferences_pb").toFile()
        val store = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { file },
        )
        return Fixture(repositoryOfTheProdCode = DataStoreFFmpegSettings(store))
    }

    @Test
    fun `test for production settings`() = runTest {
        val setting = newFixture().repositoryOfTheProdCode

        setting.setAudioBitrate("192k")
        setting.setNormalizeAudio(true)
        setting.setMonoDownmix(true)
        setting.setEnableVideoCompression(true)
        setting.setVideoResolution("720")
        setting.setVideoCrf(21)
        setting.setUseHardwareEncoder(true)
        setting.setThreadLimit(2)

        val current = setting.settings.first()
        assertEquals("192k", current.audioBitrate)
        assertTrue(current.normalizeAudio)
        assertTrue(current.monoDownmix)
        assertTrue(current.enableVideoCompression)
        assertEquals("720", current.videoResolution)
        assertEquals(21, current.videoCrf)
        assertTrue(current.useHardwareEncoder)
        assertEquals(2, current.threadLimit)
    }

    @Test
    fun `defaults match shipped settings`() = runTest {
        val setting = newFixture().repositoryOfTheProdCode

        val current = setting.settings.first()
        assertEquals("", current.audioBitrate)
        assertFalse(current.normalizeAudio)
        assertFalse(current.monoDownmix)
        assertFalse(current.enableVideoCompression)
        assertEquals("", current.videoResolution)
        assertEquals(23, current.videoCrf)
        assertFalse(current.useHardwareEncoder)
        assertEquals(0, current.threadLimit)
    }

    @Test
    fun `clearing settings restores defaults`() = runTest {
        val setting = newFixture().repositoryOfTheProdCode

        setting.setAudioBitrate("192k")
        setting.setNormalizeAudio(true)
        setting.setMonoDownmix(true)
        setting.setEnableVideoCompression(true)
        setting.setVideoResolution("720")
        setting.setVideoCrf(21)
        setting.setUseHardwareEncoder(true)
        setting.setThreadLimit(2)

        setting.resetFFmpeg()

        val current = setting.settings.first()
        assertEquals("", current.audioBitrate)
        assertFalse(current.normalizeAudio)
        assertFalse(current.monoDownmix)
        assertFalse(current.enableVideoCompression)
        assertEquals("", current.videoResolution)
        assertEquals(23, current.videoCrf)
        assertFalse(current.useHardwareEncoder)
        assertEquals(0, current.threadLimit)
    }

    @Test
    fun `reset snapshot restores settings atomically`() = runTest {
        val setting = newFixture().repositoryOfTheProdCode

        setting.setAudioBitrate("192k")
        setting.setNormalizeAudio(true)
        setting.setMonoDownmix(true)
        setting.setEnableVideoCompression(true)
        setting.setVideoResolution("720")
        setting.setVideoCrf(21)
        setting.setUseHardwareEncoder(false)
        setting.setThreadLimit(2)

        val snapshot = setting.resetFFmpeg()
        setting.restoreFFmpeg(snapshot)

        val current = setting.settings.first()
        assertEquals("192k", current.audioBitrate)
        assertTrue(current.normalizeAudio)
        assertTrue(current.monoDownmix)
        assertTrue(current.enableVideoCompression)
        assertEquals("720", current.videoResolution)
        assertEquals(21, current.videoCrf)
        assertFalse(current.useHardwareEncoder)
        assertEquals(2, current.threadLimit)
    }
}
