package org.foss.downmuxer.ytdlp.ui.quickDownloads

import androidx.compose.animation.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.DownloadSession
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.DownloadStatus

@Composable
fun QuickDownloadsStateMachine(
    state: DownloadStatus,
    session: DownloadSession,
    navController: NavController
) {

    val context = LocalContext.current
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
        label = "DownloaderCardTransition",
        contentKey = { it::class }
    ) { targetState ->
        when (targetState) {
            is DownloadStatus.Idle -> Unit
            is DownloadStatus.UserArgs -> Unit
            is DownloadStatus.QuickDownload -> Unit

            is DownloadStatus.LoadingMetadata -> {
                QuickDownloadsMetadata()
            }

            is DownloadStatus.Downloading -> {
                QuickDownloading(
                    progress = targetState.downloadProgress,
                    onCancel = { session.cancelButton(context) }
                )
            }

            is DownloadStatus.Completed -> {
                FinalQuickDownload(
                    onCancel = { session.cancelButton(context) }
                )
            }

            is DownloadStatus.Error -> {
                QuickdownloadError(
                    onCancel = { session.cancelButton(context) },
                    navController = navController
                )
            }
        }
    }
}
