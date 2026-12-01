package org.foss.downmuxer.components.downloaderComponents

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import org.foss.downmuxer.R
import org.foss.downmuxer.components.buttons.CancelButton
import org.foss.downmuxer.components.buttons.IconTextButton
import org.foss.downmuxer.ui.theme.DownmuxerColors
import org.foss.downmuxer.ytdlp.logic.sequentialDownloader.SequentialViewModel
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun SeqMetadataCard(
    modifier: Modifier,
    onCancelRequest: () -> Unit
) {

    val sequentialViewModel: SequentialViewModel = viewModel()

    val context = LocalContext.current

    val message = listOf(
        "HTTP 200?...",
        "Downloading Metadata...",
    )

    var loadingMessage by remember { mutableStateOf(message.random()) }
    val shuffledMessages = (message.shuffled())
    var index by remember { mutableIntStateOf(0) }
    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .height(100.dp),
            color = DownmuxerColors.darkPurple,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, DownmuxerColors.warmPurple),
            tonalElevation = 12.dp,
            shadowElevation = 12.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Surface(
                    modifier = Modifier
                        .aspectRatio(4f / 3f)
                        .align(Alignment.CenterVertically),
                    shape = RoundedCornerShape(topEnd = 6.dp, bottomEnd = 6.dp),
                    color = DownmuxerColors.downmuxerSurface
                ) {
                    Box(
                        modifier = Modifier,
                        contentAlignment = Alignment.Center
                    ) {
                        LoadingIndicator(
                            modifier = Modifier.size(60.dp),
                            color = DownmuxerColors.skyBlue
                        )
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DownmuxerColors.darkPurple,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                            .weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        LaunchedEffect(Unit) {
                            while (true) {
                                delay(4500.milliseconds)
                                index = (index + 1) % shuffledMessages.size
                                loadingMessage = shuffledMessages[index]
                            }
                        }
                        Text(
                            text = loadingMessage,
                            fontFamily = FontFamily.Default,
                            maxLines = 2,
                            minLines = 1,
                            fontStyle = FontStyle.Italic,
                            color = DownmuxerColors.offWhiteTextColor,
                            fontSize = 13.sp,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        CancelButton(
                            modifier = Modifier.padding(2.dp),
                            transparency = true,
                            onClick = onCancelRequest,
                        )
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize(),
            contentAlignment = Alignment.BottomEnd
        ) {
            IconTextButton(
                modifier = Modifier,
                image = R.drawable.cancel_buttons,
                text = "Cancel Queue",
                onClick = {
                    sequentialViewModel.allDestroyer(context)
                }
            )
        }
    }
}
