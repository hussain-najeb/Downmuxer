package org.foss.downmuxer.ffmpeg.ui.ffmpegStateCards

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.foss.downmuxer.components.ffmpegComponents.FFmpegCard
import org.foss.downmuxer.ffmpeg.logic.FFmpegViewModel
import org.foss.downmuxer.ffmpeg.ui.MediaThumbnailImage
import org.foss.downmuxer.ffmpeg.ui.formatStates.FormatList
import org.foss.downmuxer.ui.theme.DownmuxerColors

@Composable
fun MidConversionProcess(
    ffmpegViewModel: FFmpegViewModel
) {
    val inputUri by ffmpegViewModel.inputUri.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        FFmpegCard(
            modifier = Modifier
                .padding(15.dp)
        ) {
            if (inputUri != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    MediaThumbnailImage(
                        uri = inputUri,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DownmuxerColors.downmuxerSurface)
                            .aspectRatio(16f / 9f)
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp)
        ) {
            FormatList(ffmpegViewModel)
        }
    }
}