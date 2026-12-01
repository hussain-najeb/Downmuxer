package org.foss.downmuxer.ffmpeg.ui.ffmpegStateCards

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import org.foss.downmuxer.R
import org.foss.downmuxer.components.buttons.IconTextButton
import org.foss.downmuxer.components.ffmpegComponents.FFmpegCard
import org.foss.downmuxer.ffmpeg.logic.FFmpegViewModel
import org.foss.downmuxer.ffmpeg.ui.MediaThumbnailImage
import org.foss.downmuxer.ui.theme.DownmuxerColors
import org.foss.downmuxer.utils.Miscellaneous
import org.foss.downmuxer.utils.openMedia


private enum class ProgressState { InProgress, Done }


@Composable
fun ConversionCard(
    progress: Float? = null,
    pickedFileUri: Uri?,
    ffmpegViewModel: FFmpegViewModel,
    outputUri: Uri? = null,
    navController: NavController
) {
    val context = LocalContext.current

    val conversionState = progress?.let {
        if (it >= 100f) ProgressState.Done else ProgressState.InProgress
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        FFmpegCard(
            modifier = Modifier.padding(15.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                MediaThumbnailImage(
                    uri = pickedFileUri,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DownmuxerColors.downmuxerSurface)
                        .aspectRatio(16f / 9f)
                )
                progress?.let {
                    when (conversionState) {
                        ProgressState.InProgress -> Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(50.dp)
                                .background(
                                    color = DownmuxerColors.warmPurple.copy(alpha = 0.70f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                        ) {
                            CircularWavyProgressIndicator(
                                progress = { progress / 100f },
                                color = DownmuxerColors.downmuxerGenericBorder,
                                trackColor = DownmuxerColors.downmuxerTertiaryBorder,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .align(Alignment.CenterHorizontally)
                            )
                        }

                        ProgressState.Done -> {
                            Column(
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    IconTextButton(
                                        text = "Play",
                                        image = R.drawable.play,
                                        onClick = { outputUri?.let { context.openMedia(it) } }
                                    )
                                }
                            }
                        }

                        null -> Unit
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .padding(15.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconTextButton(
                modifier = Modifier
                    .align(Alignment.CenterVertically),
                text = if (conversionState == ProgressState.Done) "Return" else "Cancel",
                activeColor = DownmuxerColors.downmuxerErrorCardColor,
                activeIconColor = DownmuxerColors.white,
                image = if (conversionState == ProgressState.Done) R.drawable.undo else R.drawable.close,
                onClick = { ffmpegViewModel.cancelButton(context) }
            )

            IconTextButton(
                modifier = Modifier
                    .align(Alignment.CenterVertically),
                image = R.drawable.log,
                text = "View Logs",
                onClick = { navController.navigate(Miscellaneous.FFmpegLog) }
            )
        }
    }
}
