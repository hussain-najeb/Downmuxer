package org.foss.downmuxer.ffmpeg.ui.formatStates

import androidx.compose.foundation.layout.Column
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
import org.foss.downmuxer.R
import org.foss.downmuxer.components.ffmpegComponents.FFmpegTiles
import org.foss.downmuxer.ffmpeg.logic.FFmpegTargetFormat
import org.foss.downmuxer.ffmpeg.logic.FFmpegViewModel
import org.foss.downmuxer.settings.logic.InfoListClass
import org.foss.downmuxer.settings.logic.TilePosition

@Composable
fun AudioConversionState(ffmpegViewModel: FFmpegViewModel, onBack: () -> Unit) {
    val inputUri by ffmpegViewModel.inputUri.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    LaunchedEffect(inputUri) {
        ffmpegViewModel.updateInputKind()
    }

    val audioOptions = listOf(
        InfoListClass(
            title = "Back",
            description = "Choose a different media kind",
            image = R.drawable.back_arrow,
            onClick = onBack,
            position = TilePosition.TOP
        ),
        InfoListClass(
            title = "MP3",
            description = "Best compatible format",
            image = R.drawable.mp3,
            onClick = {
                inputUri?.let { uri ->
                    ffmpegViewModel.startingConversion(uri, FFmpegTargetFormat.MP3)
                }
            },
            position = TilePosition.MIDDLE
        ),
        InfoListClass(
            title = "FLAC",
            description = "Flac is a lossless audio format with a big files size",
            image = R.drawable.flac,
            onClick = {
                inputUri?.let { uri ->
                    ffmpegViewModel.startingConversion(
                        inputUri = uri,
                        targetFormat = FFmpegTargetFormat.FLAC
                    )
                }
            },
            position = TilePosition.MIDDLE
        ),
        InfoListClass(
            title = "WAV",
            description = "A WAV file gives the highest possible audio quality, but a MASSIVE file size",
            image = R.drawable.wav,
            onClick = {
                inputUri?.let { uri ->
                    ffmpegViewModel.startingConversion(
                        inputUri = uri,
                        targetFormat = FFmpegTargetFormat.WAV
                    )
                }
            },
            position = TilePosition.MIDDLE
        ),
        InfoListClass(
            title = "OGG",
            description = "OGG is a lower quality format, with a much lower file size",
            image = R.drawable.ogg,
            onClick = {
                inputUri?.let { uri ->
                    ffmpegViewModel.startingConversion(
                        inputUri = uri,
                        targetFormat = FFmpegTargetFormat.OGG
                    )
                }
            },
            position = TilePosition.MIDDLE
        ),
        InfoListClass(
            title = "M4A",
            description = "M4A is a modern, high-efficiency format that is smaller than WAV and FLAC and better quality than OGG",
            image = R.drawable.m4p,
            onClick = {
                inputUri?.let { uri ->
                    ffmpegViewModel.startingConversion(
                        inputUri = uri,
                        targetFormat = FFmpegTargetFormat.M4A
                    )
                }
            },
            position = TilePosition.BOTTOM
        ),
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 15.dp)
            .verticalScroll(scrollState)
    ) {
        audioOptions.forEach { option ->
            FFmpegTiles(
                title = option.title,
                description = option.description,
                image = option.image,
                onClick = option.onClick,
                shape = option.position.TileShaper()
            )
        }
    }
}