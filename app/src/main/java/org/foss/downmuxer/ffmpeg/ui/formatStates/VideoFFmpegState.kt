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
fun VideoConversionState(ffmpegViewModel: FFmpegViewModel, onBack: () -> Unit) {
    val inputUri by ffmpegViewModel.inputUri.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    LaunchedEffect(inputUri) {
        ffmpegViewModel.updateInputKind()
    }

    val videoOption = buildList {
        add(
            InfoListClass(
                title = "Back",
                description = "Choose a different media kind",
                image = R.drawable.back_arrow,
                onClick = onBack,
                position = TilePosition.TOP
            )
        )
        if (ffmpegViewModel.isVideoTargetSupported(FFmpegTargetFormat.MP4)) {
            add(
                InfoListClass(
                    title = "MP4",
                    description = "Best over all format for video and size",
                    image = R.drawable.mp4,
                    onClick = {
                        inputUri?.let { uri ->
                            ffmpegViewModel.startingConversion(
                                inputUri = uri,
                                targetFormat = FFmpegTargetFormat.MP4
                            )
                        }
                    },
                    position = TilePosition.MIDDLE
                )
            )
        }
        add(
            InfoListClass(
                title = "MKV",
                description = "MKV is a video container that holds movies, tv shows, and all their audio tracks together",
                image = R.drawable.mkv,
                onClick = {
                    inputUri?.let { uri ->
                        ffmpegViewModel.startingConversion(
                            inputUri = uri,
                            targetFormat = FFmpegTargetFormat.MKV
                        )
                    }
                },
                position = TilePosition.MIDDLE
            )
        )
        if (ffmpegViewModel.isVideoTargetSupported(FFmpegTargetFormat.MOV)) {
            add(
                InfoListClass(
                    title = "MOV",
                    description = "MOV is Apple’s equivalent to MKV, it is a video container",
                    image = R.drawable.mov,
                    onClick = {
                        inputUri?.let { uri ->
                            ffmpegViewModel.startingConversion(
                                inputUri = uri,
                                targetFormat = FFmpegTargetFormat.MOV
                            )
                        }
                    },
                    position = TilePosition.MIDDLE
                )
            )
        }
        if (ffmpegViewModel.isVideoTargetSupported(FFmpegTargetFormat.AVI)) {
            add(
                InfoListClass(
                    title = "AVI",
                    description = "AVI is Microsoft's old-school equivalent to MKV and MOV, it is a video container from 1992",
                    image = R.drawable.avi,
                    onClick = {
                        inputUri?.let { uri ->
                            ffmpegViewModel.startingConversion(
                                inputUri = uri,
                                targetFormat = FFmpegTargetFormat.AVI
                            )
                        }
                    },
                    position = TilePosition.MIDDLE
                )
            )
        }
        if (ffmpegViewModel.isVideoTargetSupported(FFmpegTargetFormat.WEBM)) {
            add(
                InfoListClass(
                    title = "WEBM",
                    description = "WEBM is a modern, royalty-free video container created by Google specifically for the web",
                    image = R.drawable.webm,
                    onClick = {
                        inputUri?.let { uri ->
                            ffmpegViewModel.startingConversion(
                                inputUri = uri,
                                targetFormat = FFmpegTargetFormat.WEBM
                            )
                        }
                    },
                    position = TilePosition.BOTTOM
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
        videoOption.forEach { option ->
            FFmpegTiles(
                title = option.title,
                description = option.description ?: "",
                image = option.image,
                onClick = option.onClick,
                shape = option.position.TileShaper()
            )
        }
    }
}