package org.foss.downmuxer.ytdlp.ui.mainScreen.formats

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.foss.downmuxer.components.downloaderComponents.FormatTiles
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.AudioQuality

@Composable
fun AudioQualityChoices(
    onBack: () -> Unit,
    onQualitySelected: (AudioQuality) -> Unit
) {
    val audioListOptions = listOf(
        "Best" to AudioQuality.BEST,
        "High" to AudioQuality.HIGH,
        "Medium" to AudioQuality.MEDIUM,
        "Low" to AudioQuality.LOW
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        audioListOptions.chunked(2).forEach { rowItems ->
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

@Preview(showBackground = true, backgroundColor = 0xFF181825)
@Composable
fun Test4() {
    Column(
        modifier = Modifier
            .padding(10.dp)
            .fillMaxSize()
    ) {
        AudioQualityChoices(
            onBack = {},
            onQualitySelected = { quality ->
                println("Quality is $quality")
            }
        )
    }
}