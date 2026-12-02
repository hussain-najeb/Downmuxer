package org.foss.downmuxer.ytdlp.ui.mainScreen.downloaderStates

import androidx.compose.animation.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import org.foss.downmuxer.settings.logic.DownloaderSettingsViewModel
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.DownloadSession
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.DownloadStatus
import org.foss.downmuxer.ytdlp.ui.mainScreen.formats.QualityState

@Composable
fun DownloaderCards(
    state: DownloadStatus,
    session: DownloadSession,
    navController: NavController,
    snackbarHostState: SnackbarHostState,
    settingsViewModel: DownloaderSettingsViewModel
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
        label = "DownloaderCardTransition",
        contentKey = { it::class }
    ) { targetState ->
        when (targetState) {
            is DownloadStatus.Idle -> Unit

            is DownloadStatus.UserArgs -> {
                QualityState(session)
            }

            is DownloadStatus.QuickDownload -> Unit

            is DownloadStatus.LoadingMetadata -> {
                LoadingCard(
                    state = targetState,
                    onCancel = session::cancelButton
                )
            }

            is DownloadStatus.Downloading -> {
                targetState.metadata?.let { metadata ->
                    FinishedDownloadCard(
                        metadata = metadata,
                        status = state,
                        progress = targetState.downloadProgress,
                        onCancel = session::cancelButton,
                        navController = navController,
                        snackbarHostState = snackbarHostState,
                        settingsViewModel = settingsViewModel
                    )
                } ?: LoadingCard(
                    state = DownloadStatus.LoadingMetadata,
                    onCancel = session::cancelButton
                )
            }

            is DownloadStatus.Completed -> {
                FinishedDownloadCard(
                    targetState.metadata,
                    status = state,
                    progress = 100f,
                    onCancel = session::cancelButton,
                    navController = navController,
                    snackbarHostState = snackbarHostState,
                    settingsViewModel = settingsViewModel
                )
            }

            is DownloadStatus.Error -> {
                ErrorCard(
                    flavourMessage = targetState.errorMessage,
                    rawError = targetState.rawError,
                    onCancel = session::cancelButton
                )
            }
        }
    }
}
