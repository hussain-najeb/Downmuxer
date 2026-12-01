package org.foss.downmuxer.components.downloaderComponents

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import org.foss.downmuxer.components.generalComponents.LoggingScreen
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.DownloaderViewModel

@Composable
fun DownloaderLogs(
    navController: NavHostController,
    isQuick: Boolean = false
) {
    val downloaderViewModel: DownloaderViewModel =
        viewModel(viewModelStoreOwner = LocalActivity.current as ComponentActivity)
    val session = if (isQuick) downloaderViewModel.quick else downloaderViewModel.main

    LoggingScreen(
        loggingTitle = if (isQuick) "Quick Downloader Logs" else "Downloader Logs",
        logs = session.downloaderLogs.ifBlank { "No logs were recorded for this download" },
        navController = navController
    )
}
