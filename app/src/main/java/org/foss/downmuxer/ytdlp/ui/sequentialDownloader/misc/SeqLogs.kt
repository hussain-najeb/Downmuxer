package org.foss.downmuxer.ytdlp.ui.sequentialDownloader

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import org.foss.downmuxer.components.generalComponents.LoggingScreen
import org.foss.downmuxer.ytdlp.logic.sequentialDownloader.SequentialViewModel

@Composable
fun SeqLogs(
    navController: NavController,
    sequentialViewModel: SequentialViewModel,
) {
    val state by sequentialViewModel.state.collectAsStateWithLifecycle()
    val selectedLogItemId by sequentialViewModel.selectedLogItemId.collectAsStateWithLifecycle()
    val item = state.items.firstOrNull { it.id == selectedLogItemId }
    val logs = item?.logs.orEmpty().ifBlank { "No logs were recorded for this download" }
    LoggingScreen(
        loggingTitle = "Logs",
        logs = logs,
        navController = navController
    )
}