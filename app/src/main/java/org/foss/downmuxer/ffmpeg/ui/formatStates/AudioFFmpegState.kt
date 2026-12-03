package org.foss.downmuxer.ffmpeg.ui.formatStates

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.foss.downmuxer.components.downloaderComponents.FormatTiles
import org.foss.downmuxer.ffmpeg.logic.FFmpegTargetFormat
import org.foss.downmuxer.ffmpeg.logic.FFmpegViewModel
import org.foss.downmuxer.settings.logic.InfoListClass

@Composable
fun AudioConversionState(ffmpegViewModel: FFmpegViewModel, onBack: () -> Unit) {
    val inputUri by ffmpegViewModel.inputUri.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    LaunchedEffect(inputUri) {
        ffmpegViewModel.updateInputKind()
    }

    val audioOptions = listOf(
        InfoListClass(
            title = "MP3",
            onClick = {
                inputUri?.let { uri ->
                    ffmpegViewModel.startingConversion(uri, FFmpegTargetFormat.MP3)
                }
            },
        ),
        InfoListClass(
            title = "FLAC",
            onClick = {
                inputUri?.let { uri ->
                    ffmpegViewModel.startingConversion(
                        inputUri = uri,
                        targetFormat = FFmpegTargetFormat.FLAC
                    )
                }
            },
        ),
        InfoListClass(
            title = "WAV",
            onClick = {
                inputUri?.let { uri ->
                    ffmpegViewModel.startingConversion(
                        inputUri = uri,
                        targetFormat = FFmpegTargetFormat.WAV
                    )
                }
            },
        ),
        InfoListClass(
            title = "OGG",
            onClick = {
                inputUri?.let { uri ->
                    ffmpegViewModel.startingConversion(
                        inputUri = uri,
                        targetFormat = FFmpegTargetFormat.OGG
                    )
                }
            },
        ),
        InfoListClass(
            title = "M4A",
            onClick = {
                inputUri?.let { uri ->
                    ffmpegViewModel.startingConversion(
                        inputUri = uri,
                        targetFormat = FFmpegTargetFormat.M4A
                    )
                }
            },
        ),
        InfoListClass(
            title = "Opus",
            onClick = {
                inputUri?.let { uri ->
                    ffmpegViewModel.startingConversion(
                        inputUri = uri,
                        targetFormat = FFmpegTargetFormat.OPUS
                    )
                }
            },
        ),
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 15.dp)
            .verticalScroll(scrollState)
    ) {
        audioOptions.chunked(2).forEach { rowItems ->
            Row(modifier = Modifier.fillMaxWidth()) {
                rowItems.forEach { tile ->
                    FormatTiles(
                        title = tile.title,
                        modifier = Modifier.weight(1f),
                        onClick = { tile.onClick?.invoke() },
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