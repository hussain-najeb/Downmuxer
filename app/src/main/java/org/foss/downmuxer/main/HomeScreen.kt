package org.foss.downmuxer.main


import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import org.foss.downmuxer.R
import org.foss.downmuxer.components.generalComponents.AppSnackBar
import org.foss.downmuxer.components.generalComponents.MainAppCard
import org.foss.downmuxer.ffmpeg.logic.FFmpegStatus
import org.foss.downmuxer.ffmpeg.logic.FFmpegViewModel
import org.foss.downmuxer.settings.logic.DownloaderSettingsViewModel
import org.foss.downmuxer.ui.theme.DownmuxerColors
import org.foss.downmuxer.utils.MainScreens
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.DownloadStatus
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.DownloaderViewModel
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.ScreenInfo
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.SequentialStatus
import org.foss.downmuxer.ytdlp.logic.sequentialDownloader.SequentialViewModel
import org.foss.downmuxer.ytdlp.ui.quickDownloads.QuickDownloadsStateMachine

@Composable
fun HomeScreen(
    navController: NavHostController,
    downloaderSettingsViewModel: DownloaderSettingsViewModel,
    ffmpegViewModel: FFmpegViewModel,
    downloaderViewModel: DownloaderViewModel,
    sequentialViewModel: SequentialViewModel
) {
    val clipboard = LocalClipboard.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()

    val quickSession = downloaderViewModel.quick
    val mainSession = downloaderViewModel.main
    val quickState by quickSession.state.collectAsStateWithLifecycle()
    val mainState by mainSession.state.collectAsStateWithLifecycle()
    val seqState by sequentialViewModel.state.collectAsStateWithLifecycle()
    val ffmpegState by ffmpegViewModel.state.collectAsStateWithLifecycle()

    val otherDownloadActive =
        mainState is DownloadStatus.LoadingMetadata ||
            mainState is DownloadStatus.Downloading ||
            seqState.phase == SequentialStatus.SeqDownload
    val enabled = (quickState is DownloadStatus.Idle || quickState is DownloadStatus.Error) && !otherDownloadActive
    val settings by downloaderSettingsViewModel.settings.collectAsStateWithLifecycle()
    val quickDownloads = settings.quickDownloads && !otherDownloadActive
    val speed = (quickState as? DownloadStatus.Downloading)?.downloadProgress ?: 0f
    val iconRotate by animateFloatAsState(
        targetValue = speed,
        animationSpec = tween(),
        label = "Downmuxer Icon Rotation"
    )

    val screens = listOf(
        ScreenInfo(
            screen = MainScreens.Downloader,
            title = "Downloader",
            description = "A modern implementation of ytdlp to android with powerful additions.",
            image = R.drawable.download_side_bar,
            buttonIcon = if (quickDownloads) R.drawable.speed else null,
            iconModifier = Modifier.rotate(iconRotate),
            onClick = {
                if (quickDownloads) {
                    scope.launch {
                        val clipData = clipboard.getClipEntry()?.clipData
                        val text = if (clipData != null && clipData.itemCount > 0) {
                            clipData.getItemAt(0)?.text?.toString()
                        } else {
                            null
                        }
                        if (!text.isNullOrBlank()) {
                            quickSession.updateUrl(text.trim())
                            quickSession.quickDownloads()
                            quickSession.startingDownload()
                        } else {
                            snackbarHostState.showSnackbar(
                                message = "Empty clipboard",
                                duration = SnackbarDuration.Short
                            )
                        }
                    }
                }
            },
            trailingContent = {
                QuickDownloadsStateMachine(
                    quickState,
                    quickSession,
                    navController = navController
                )
            },
            enabled = enabled,
            backColor = DownmuxerColors.downmuxerErrorCardColor
        ),
        ScreenInfo(
            screen = MainScreens.Converter,
            title = "Converter",
            description = "A hardware accelerated, powerful conversion tab based on FFmpeg",
            image = R.drawable.ffmpeg,
            onClick = null,
            enabled = true,
            backColor = DownmuxerColors.ffCoreGreen
        ),
        ScreenInfo(
            screen = MainScreens.Settings,
            title = "Preferences",
            description = "An extensive Preferences tab for all your options",
            image = R.drawable.prefs,
            onClick = null,
            enabled = true,
            backColor = DownmuxerColors.deepBlue
        ),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DownmuxerColors.background)
            .padding(top = 60.dp)
            .verticalScroll(scroll),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Surface(
            modifier = Modifier.padding(bottom = 5.dp),
            shape = RoundedCornerShape(8.dp),
            color = DownmuxerColors.mutedBlue
        ) {
            Text(
                text = "Home",
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.W500,
                fontSize = 22.sp,
                color = Color.White,
                modifier = Modifier.padding(10.dp)
            )
        }

        screens.forEach { screen ->
            MainAppCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 5.dp, end = 5.dp, bottom = 2.dp, top = 2.dp),
                iconModifier = screen.iconModifier,
                title = screen.title,
                description = screen.description,
                backColor = screen.backColor,
                image = screen.image,
                buttonImage = screen.buttonIcon,
                buttonOnClick = screen.onClick,
                route = screen.screen,
                enabled = screen.enabled,
                trailingContent = screen.trailingContent,
                navController = navController
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .clipToBounds(),
        contentAlignment = Alignment.BottomStart
    ) {
        val ffState = ffmpegState is FFmpegStatus.Converting
        val ytState = mainState is DownloadStatus.Downloading ||
            quickState is DownloadStatus.Downloading ||
            seqState.phase == SequentialStatus.SeqDownload
        HomeCanv(ffColor = ffState, ytColor = ytState)
    } // looks good enough

    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentAlignment = Alignment.BottomCenter
    ) {
        AppSnackBar(snackbarHostState)
    }

}
