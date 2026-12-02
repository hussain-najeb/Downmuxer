package org.foss.downmuxer.ytdlp.ui.sequentialDownloader

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import org.foss.downmuxer.R
import org.foss.downmuxer.components.downloaderComponents.SequentialModalSheet
import org.foss.downmuxer.components.generalComponents.LargeTopBarScaffold
import org.foss.downmuxer.components.generalComponents.SettingAlertDialog
import org.foss.downmuxer.settings.logic.DownloaderSettingsViewModel
import org.foss.downmuxer.ui.theme.DownmuxerColors
import org.foss.downmuxer.ytdlp.logic.sequentialDownloader.SequentialViewModel
import org.foss.downmuxer.ytdlp.ui.sequentialDownloader.stateMachine.SequentialStateMachine

@Composable
fun SequentialContent(
    navController: NavController,
    sequentialViewModel: SequentialViewModel,
    downloaderSettingsViewModel: DownloaderSettingsViewModel
) {
    val state by sequentialViewModel.state.collectAsStateWithLifecycle()
    val showModalSheet by sequentialViewModel.showModalSheet.collectAsStateWithLifecycle()

    var dialogDismiss by remember { mutableStateOf(false) }
    val normalText = SpanStyle(color = DownmuxerColors.white)

    LargeTopBarScaffold(
        title = "Sequential Downloads",
        onBack = navController::popBackStack,
        firstButton = { dialogDismiss = !dialogDismiss },
        firstImage = R.drawable.info,
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding)
        ) {
            SequentialStateMachine(
                state = state,
                sequentialViewModel = sequentialViewModel,
                navController = navController
            )
        }
    }

    if (dialogDismiss) SettingAlertDialog(
        onDismissRequest = { dialogDismiss = false },
        title = "Sequentially?",
        settingImage = R.drawable.sequence,
        specialDescription = buildAnnotatedString {
            withStyle(normalText) { append("Add a URL for each text field, each entry will be downloaded in the chosen sequence one at a time.\n\nConsider the arguments tab, yes, they also apply, and the general downloader settings as well.\n\nThis tab was designed to work in the background, just press the download button and forget about the tab, each video will be downloaded without intervention.") }
        }
    )

    if (showModalSheet) SequentialModalSheet(
        onDismissRequest = sequentialViewModel::hideDeleteDialog,
        downloaderSettingsViewModel = downloaderSettingsViewModel
    )
}