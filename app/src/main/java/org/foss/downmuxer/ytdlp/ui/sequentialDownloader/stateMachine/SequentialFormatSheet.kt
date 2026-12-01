package org.foss.downmuxer.ytdlp.ui.sequentialDownloader.stateMachine

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.foss.downmuxer.components.downloaderComponents.FormatTiles
import org.foss.downmuxer.settings.logic.DownloaderSettingsViewModel
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.SeqAudioQuality
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.SeqVideoQuality

@Composable
fun SeqVideoButtons(downloaderSettingsViewModel: DownloaderSettingsViewModel) {
    val settings by downloaderSettingsViewModel.settings.collectAsStateWithLifecycle()
    val video = settings.seqVideo
    val options = listOf(
        "4K" to SeqVideoQuality.UHD4K,
        "1440p" to SeqVideoQuality.Q1440,
        "1080p" to SeqVideoQuality.HD1080,
        "720p" to SeqVideoQuality.HD720,
        "480p" to SeqVideoQuality.SD480,
        "360p" to SeqVideoQuality.Q360,
        "240p" to SeqVideoQuality.Q240,
        "144p" to SeqVideoQuality.Q144
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {
        options.chunked(2).forEach { rowItems ->
            Row(modifier = Modifier.fillMaxWidth()) {
                rowItems.forEach { (title, quality) ->
                    FormatTiles(
                        title = title,
                        modifier = Modifier.weight(1f),
                        selected = video == quality,
                        onClick = { downloaderSettingsViewModel.setSeqVideo(quality) }
                    )
                }
            }
        }
    }
}

@Composable
fun SeqAudioButtons(downloaderSettingsViewModel: DownloaderSettingsViewModel) {
    val settings by downloaderSettingsViewModel.settings.collectAsStateWithLifecycle()
    val audio = settings.seqAudio
    val options = listOf(
        "Best" to SeqAudioQuality.Best,
        "High" to SeqAudioQuality.High,
        "Medium" to SeqAudioQuality.Medium,
        "Low" to SeqAudioQuality.Low
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {
        options.chunked(2).forEach { rowItems ->
            Row(modifier = Modifier.fillMaxWidth()) {
                rowItems.forEach { (title, quality) ->
                    FormatTiles(
                        title = title,
                        modifier = Modifier.weight(1f),
                        selected = audio == quality,
                        onClick = { downloaderSettingsViewModel.setSeqAudio(quality) }
                    )
                }
            }
        }
    }
}