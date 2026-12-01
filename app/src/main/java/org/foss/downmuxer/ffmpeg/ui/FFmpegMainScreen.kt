package org.foss.downmuxer.ffmpeg.ui

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import org.foss.downmuxer.components.generalComponents.LargeTopBarScaffold
import org.foss.downmuxer.ffmpeg.logic.FFmpegViewModel
import org.foss.downmuxer.ui.theme.DownmuxerColors

@Composable
fun ConverterScreen(
    navController: NavController,
    ffmpegViewModel: FFmpegViewModel = viewModel(viewModelStoreOwner = LocalActivity.current as ComponentActivity)
) {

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
                ffmpegViewModel.state,
                navController = navController,
                ffmpegViewModel = ffmpegViewModel
            )
        }
    }
}
