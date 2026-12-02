package org.foss.downmuxer.ffmpeg.ui.ffmpegStateCards

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import org.foss.downmuxer.components.generalComponents.LoggingScreen
import org.foss.downmuxer.ffmpeg.logic.FFmpegViewModel

@Composable
fun FFmpegLogs(
    navController: NavHostController,
    ffmpegViewModel: FFmpegViewModel
) {
    val logs by ffmpegViewModel.ffmpegLogs.collectAsStateWithLifecycle()

    LoggingScreen(
        loggingTitle = "FFmpeg Logs",
        logs = logs,
        navController = navController
    )
}