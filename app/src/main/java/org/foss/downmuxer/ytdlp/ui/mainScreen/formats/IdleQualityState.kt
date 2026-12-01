package org.foss.downmuxer.ytdlp.ui.mainScreen.formats

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.foss.downmuxer.components.downloaderComponents.FormatTiles
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.FormatKind


@Composable
fun IdleQualityChoices(onPick: (FormatKind) -> Unit, onCancel: () -> Unit) {
    val formatOptions = listOf(
        "Audio" to { onPick(FormatKind.Audio) },
        "Video" to { onPick(FormatKind.Video) }
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        formatOptions.chunked(2).forEach { rowItems ->
            Row(modifier = Modifier.fillMaxWidth()) {
                rowItems.forEach { (title, onClick) ->
                    FormatTiles(
                        title = title,
                        modifier = Modifier.weight(1f),
                        onClick = onClick
                    )
                }
            }
        }
        FormatTiles(
            title = "Cancel",
            modifier = Modifier.fillMaxWidth(),
            onClick = onCancel
        )
    }
}