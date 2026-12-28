package org.foss.downmuxer.ytdlp.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.net.toUri
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import org.foss.downmuxer.R
import org.foss.downmuxer.components.buttons.StandardButton
import org.foss.downmuxer.components.generalComponents.AppSnackBar
import org.foss.downmuxer.ui.theme.DownmuxerColors
import org.foss.downmuxer.utils.openMedia
import org.foss.downmuxer.utils.openUrl
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.resolutionFormatting
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.sizeFormatting
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.videoTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoModalSheet(
    onDismissRequest: () -> Unit,
    thumbnail: String? = null,
    imageDescription: String,
    title: String,
    uploader: String,
    duration: Int,
    format: String,
    size: Long,
    resolution: String,
    extractor: String,
    url: String,
    uri: String
) {

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()


    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(
            SheetValue.Hidden,
            SheetValue.Expanded
        )
    )

    ModalBottomSheet(
        modifier = Modifier
            .fillMaxWidth(),
        onDismissRequest = onDismissRequest,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = DownmuxerColors.white
            )
        },
        sheetState = sheetState,
        containerColor = DownmuxerColors.darkPurple,
        contentColor = DownmuxerColors.white,
        contentWindowInsets = { WindowInsets(0) },
        properties = ModalBottomSheetProperties(
            isAppearanceLightStatusBars = false,
            isAppearanceLightNavigationBars = false
        ),
    ) {
        val view = LocalView.current
        SideEffect {
            val window = (view as? DialogWindowProvider)?.window ?: (view.parent as? DialogWindowProvider)?.window
            window?.apply {
                isNavigationBarContrastEnforced = false
                @Suppress("DEPRECATION")
                navigationBarColor = DownmuxerColors.systemNavBar.toArgb()
            }
        }
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(
                        text = "More Info?",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.W500,
                        color = DownmuxerColors.white,
                        modifier = Modifier.padding(bottom = 25.dp)
                    )
                }
                Row {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp)
                            .size(190.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        AsyncImage(
                            model = thumbnail,
                            contentDescription = imageDescription,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, DownmuxerColors.white, RoundedCornerShape(12.dp)),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            StandardButton(
                                modifier = Modifier,
                                image = R.drawable.vlc,
                                onClick = {
                                    if (!context.openMedia(uri.toUri())) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                "Couldn't open selected media",
                                                duration = SnackbarDuration.Short
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .padding(start = 10.dp, top = 30.dp)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Column {

                        Text(
                            text = "Title: $title",
                            fontSize = 20.sp,
                            color = DownmuxerColors.white,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 8.dp)
                        )

                        Text(
                            text = "Uploader: $uploader",
                            fontSize = 20.sp,
                            color = DownmuxerColors.white,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 8.dp)
                        )

                        Text(
                            text = "Format: $format",
                            fontSize = 20.sp,
                            color = DownmuxerColors.white,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 6.dp)

                        )

                        Text(
                            text = "Duration: ${videoTime(duration)}",
                            fontSize = 20.sp,
                            color = DownmuxerColors.white,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 6.dp)
                        )

                        Text(
                            text = "Size: ${sizeFormatting(size)}",
                            fontSize = 20.sp,
                            color = DownmuxerColors.white,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 6.dp)
                        )

                        val resolutionLabel = resolutionFormatting(resolution)
                        Text(
                            text = when {
                                resolutionLabel == null -> "Resolution: Unknown"
                                resolutionLabel.equals("audio only", ignoreCase = true) -> resolutionLabel
                                else -> "Resolution: $resolutionLabel"
                            },
                            fontSize = 20.sp,
                            color = DownmuxerColors.white,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 6.dp)
                        )

                        Text(
                            text = "Extractor: $extractor",
                            fontSize = 20.sp,
                            color = if (extractor.contains(
                                    "youtube",
                                    ignoreCase = true
                                )
                            ) DownmuxerColors.errDark else DownmuxerColors.white,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(bottom = 7.dp, start = 6.dp, top = 6.dp)
                        )

                        Spacer(modifier = Modifier.height(7.dp))

                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(15.dp),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        StandardButton(
                            modifier = Modifier,
                            image = R.drawable.open_link,
                            onClick = {
                                context.openUrl(url)
                            }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                AppSnackBar(snackbarHostState)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DownmuxerColors.systemNavBar)
                .windowInsetsBottomHeight(WindowInsets.navigationBars)
        )
    }
}