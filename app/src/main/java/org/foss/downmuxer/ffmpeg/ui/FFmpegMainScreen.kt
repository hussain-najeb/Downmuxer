package org.foss.downmuxer.ffmpeg.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import org.foss.downmuxer.components.generalComponents.LargeTopBarScaffold
import org.foss.downmuxer.ffmpeg.logic.FFmpegViewModel
import org.foss.downmuxer.ui.theme.DownmuxerColors

@Composable
fun ConverterScreen(
    navController: NavController,
    ffmpegViewModel: FFmpegViewModel
) {
    val state by ffmpegViewModel.state.collectAsStateWithLifecycle()

    LargeTopBarScaffold(
        title = "Converter",
        onBack = navController::popBackStack
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .background(DownmuxerColors.background)
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            FFmepgState(
                state = state,
                navController = navController,
                ffmpegViewModel = ffmpegViewModel
            )
        }
    }
}
