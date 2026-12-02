package org.foss.downmuxer.ffmpeg.ui

import androidx.compose.animation.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import org.foss.downmuxer.ffmpeg.logic.FFmpegStatus
import org.foss.downmuxer.ffmpeg.logic.FFmpegViewModel
import org.foss.downmuxer.ffmpeg.ui.ffmpegStateCards.ConversionCard
import org.foss.downmuxer.ffmpeg.ui.ffmpegStateCards.FFmpegErrorMassage
import org.foss.downmuxer.ffmpeg.ui.ffmpegStateCards.IdleCard
import org.foss.downmuxer.ffmpeg.ui.ffmpegStateCards.MidConversionProcess


@Composable
fun FFmepgState(
    state: FFmpegStatus,
    ffmpegViewModel: FFmpegViewModel,
    navController: NavController
) {
    val spatialSpec = MaterialTheme.motionScheme

    AnimatedContent(
        targetState = state,
        transitionSpec = {
            (slideInVertically(
                animationSpec = spatialSpec.slowSpatialSpec(),
                initialOffsetY = { -it }
            ) + fadeIn(initialAlpha = 0.1f))
                .togetherWith(
                    exit = slideOutVertically(
                        animationSpec = spatialSpec.slowSpatialSpec(),
                        targetOffsetY = { -it }
                    ) + fadeOut(targetAlpha = 0.1f)
                )
        },
        label = "ffmpegCardTransition",
        contentKey = { it::class }
    ) { targetState ->
        when (targetState) {
            is FFmpegStatus.Idle -> {
                IdleCard(ffmpegViewModel = ffmpegViewModel)
            }

            is FFmpegStatus.MidConversion -> {
                MidConversionProcess(ffmpegViewModel = ffmpegViewModel)
            }

            is FFmpegStatus.Converting -> {
                ConversionCard(
                    targetState.progress,
                    pickedFileUri = targetState.inputUri,
                    navController = navController,
                    ffmpegViewModel = ffmpegViewModel
                )
            }

            is FFmpegStatus.Loaded -> {
                ConversionCard(
                    progress = 100f,
                    pickedFileUri = targetState.inputUri,
                    navController = navController,
                    ffmpegViewModel = ffmpegViewModel,
                    outputUri = targetState.outputFile
                )
            }

            is FFmpegStatus.Error -> {
                FFmpegErrorMassage(
                    errorMessage = targetState.flavourMessage,
                    rawError = targetState.rawError,
                    onCancel = ffmpegViewModel::cancelButton
                )
            }
        }
    }
}
