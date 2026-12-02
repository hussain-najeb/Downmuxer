package org.foss.downmuxer.components.downloaderComponents

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import org.foss.downmuxer.components.generalComponents.LoggingScreen
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.DownloaderViewModel

@Composable
fun DownloaderLogs(
    navController: NavHostController,
    downloaderViewModel: DownloaderViewModel,
    isQuick: Boolean = false
) {
    val session = if (isQuick) downloaderViewModel.quick else downloaderViewModel.main
    val logs by session.downloaderLogs.collectAsStateWithLifecycle()

    LoggingScreen(
        loggingTitle = if (isQuick) "Quick Downloader Logs" else "Downloader Logs",
        logs = logs.ifBlank { "No logs were recorded for this download" },
        navController = navController
    )
}
