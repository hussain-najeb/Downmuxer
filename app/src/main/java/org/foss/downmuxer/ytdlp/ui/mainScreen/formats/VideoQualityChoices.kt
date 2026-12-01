package org.foss.downmuxer.ytdlp.ui.mainScreen.formats

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.foss.downmuxer.components.downloaderComponents.FormatTiles
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.VideoQuality


@Composable
fun VideoQualityChoices(
    onQualitySelected: (VideoQuality) -> Unit,
    onBack: () -> Unit
) {
    val videoListOptions = listOf(
        "4K" to VideoQuality.UHD4K,
        "1440p" to VideoQuality.Q1440,
        "1080p" to VideoQuality.HD1080,
        "720p" to VideoQuality.HD720,
        "480p" to VideoQuality.SD480,
        "360p" to VideoQuality.Q360,
        "240p" to VideoQuality.Q240,
        "144p" to VideoQuality.Q144
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) { // yes, i was surprised a gem like "chunked" exists!
        videoListOptions.chunked(2).forEach { rowItems ->
            Row(modifier = Modifier.fillMaxWidth()) {
                rowItems.forEach { (title, quality) ->
                    FormatTiles(
                        title = title,
                        modifier = Modifier.weight(1f),
                        onClick = { onQualitySelected(quality) }
                    )
                }
            }
        }
        FormatTiles(
            title = "Back",
            modifier = Modifier.fillMaxWidth(),
            onClick = onBack
        )
    }
}