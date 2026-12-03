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
fun VideoConversionState(ffmpegViewModel: FFmpegViewModel, onBack: () -> Unit) {
    val inputUri by ffmpegViewModel.inputUri.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    LaunchedEffect(inputUri) {
        ffmpegViewModel.updateInputKind()
    }

    val videoOption = buildList {
        if (ffmpegViewModel.isVideoTargetSupported(FFmpegTargetFormat.MP4)) {
            add(
                InfoListClass(
                    title = "MP4",
                    onClick = {
                        inputUri?.let { uri ->
                            ffmpegViewModel.startingConversion(
                                inputUri = uri,
                                targetFormat = FFmpegTargetFormat.MP4
                            )
                        }
                    },
                )
            )
        }
        add(
            InfoListClass(
                title = "MKV",
                onClick = {
                    inputUri?.let { uri ->
                        ffmpegViewModel.startingConversion(
                            inputUri = uri,
                            targetFormat = FFmpegTargetFormat.MKV
                        )
                    }
                },
            )
        )
        if (ffmpegViewModel.isVideoTargetSupported(FFmpegTargetFormat.MOV)) {
            add(
                InfoListClass(
                    title = "MOV",
                    onClick = {
                        inputUri?.let { uri ->
                            ffmpegViewModel.startingConversion(
                                inputUri = uri,
                                targetFormat = FFmpegTargetFormat.MOV
                            )
                        }
                    },
                )
            )
        }
        if (ffmpegViewModel.isVideoTargetSupported(FFmpegTargetFormat.AVI)) {
            add(
                InfoListClass(
                    title = "AVI",
                    onClick = {
                        inputUri?.let { uri ->
                            ffmpegViewModel.startingConversion(
                                inputUri = uri,
                                targetFormat = FFmpegTargetFormat.AVI
                            )
                        }
                    },
                )
            )
        }
        if (ffmpegViewModel.isVideoTargetSupported(FFmpegTargetFormat.WEBM)) {
            add(
                InfoListClass(
                    title = "WEBM",
                    onClick = {
                        inputUri?.let { uri ->
                            ffmpegViewModel.startingConversion(
                                inputUri = uri,
                                targetFormat = FFmpegTargetFormat.WEBM
                            )
                        }
                    },
                )
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 15.dp)
            .verticalScroll(scrollState)
    ) {
        videoOption.chunked(2).forEach { rowItems ->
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