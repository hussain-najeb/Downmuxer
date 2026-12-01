package org.foss.downmuxer.ffmpeg.ui.ffmpegStateCards

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import org.foss.downmuxer.components.generalComponents.LoggingScreen
import org.foss.downmuxer.ffmpeg.logic.FFmpegViewModel

@Composable
fun FFmpegLogs(
    navController: NavHostController
) {
    val ffmpegViewModel: FFmpegViewModel = viewModel(viewModelStoreOwner = LocalActivity.current as ComponentActivity)

    LoggingScreen(
        loggingTitle = "FFmpeg Logs",
        logs = ffmpegViewModel.FFmpegLogs,
        navController = navController
    )
}