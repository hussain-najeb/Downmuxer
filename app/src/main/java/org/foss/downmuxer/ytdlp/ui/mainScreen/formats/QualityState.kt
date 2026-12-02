package org.foss.downmuxer.ytdlp.ui.mainScreen.formats

import androidx.compose.animation.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.DownloadSession
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.FormatKind


@Composable
fun QualityState(session: DownloadSession) {

    var pickedFormat by remember { mutableStateOf(FormatKind.Idle) }
    val spatialSpec = MaterialTheme.motionScheme

    AnimatedContent(
        targetState = pickedFormat,
        transitionSpec = {
            (slideInVertically(
                animationSpec = spatialSpec.slowSpatialSpec(),
                initialOffsetY = { -it }) + fadeIn(
                initialAlpha = 0.1f
            )
                 ).togetherWith(
                    exit = slideOutVertically(
                        animationSpec = spatialSpec.slowSpatialSpec(),
                        targetOffsetY = { -it }) + fadeOut(targetAlpha = 0.1f)
                )
        },
        label = "DownloaderQualityCardTransition",
        contentKey = { it }
    ) { targetState ->
        when (targetState) {
            FormatKind.Idle -> IdleQualityChoices(
                onPick = { pickedFormat = it },
                onCancel = session::cancelButton
            )

            FormatKind.Audio -> AudioQualityChoices(
                onBack = { pickedFormat = FormatKind.Idle },
                onQualitySelected = { quality ->
                    session.startingDownload(audio = quality, video = null)
                }
            )

            FormatKind.Video -> VideoQualityChoices(
                onBack = { pickedFormat = FormatKind.Idle },
                onQualitySelected = { quality ->
                    session.startingDownload(video = quality, audio = null)
                }
            )
        }
    }
}
