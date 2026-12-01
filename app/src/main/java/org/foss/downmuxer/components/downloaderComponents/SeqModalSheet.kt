package org.foss.downmuxer.components.downloaderComponents

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogWindowProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.foss.downmuxer.settings.logic.DownloaderSettingsViewModel
import org.foss.downmuxer.ui.theme.DownmuxerColors
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.SeqFormat
import org.foss.downmuxer.ytdlp.ui.sequentialDownloader.stateMachine.SeqAudioButtons
import org.foss.downmuxer.ytdlp.ui.sequentialDownloader.stateMachine.SeqVideoButtons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SequentialModalSheet(
    onDismissRequest: () -> Unit,
    downloaderSettingsViewModel: DownloaderSettingsViewModel
) {
    val settings by downloaderSettingsViewModel.settings.collectAsStateWithLifecycle()
    val format = settings.seqFormat

    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(
            SheetValue.Hidden,
            SheetValue.Expanded
        )
    )
    val spatialSpec = MaterialTheme.motionScheme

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

        val options = listOf(
            "Video" to SeqFormat.SeqVideo,
            "Audio" to SeqFormat.SeqAudio
        )

        Column {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                Text(
                    text = "Bulk Configuration",
                    fontSize = 20.sp,
                    color = DownmuxerColors.white,
                    modifier = Modifier.padding(15.dp)
                )
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Configure in bulk. Select format, resolution, and audio quality you want for the entire queue.",
                    fontSize = 15.sp,
                    color = DownmuxerColors.white,
                    modifier = Modifier.padding(15.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                options.chunked(2).forEach { rowItems ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        rowItems.forEach { (title, quality) ->
                            FormatTiles(
                                title = title,
                                modifier = Modifier.weight(1f),
                                selected = format == quality,
                                onClick = { downloaderSettingsViewModel.setSeqFormat(quality) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            AnimatedContent(
                targetState = format,
                transitionSpec = {
                    (slideInVertically(
                        animationSpec = spatialSpec.slowSpatialSpec(),
                        initialOffsetY = { -it }
                    ) + fadeIn(initialAlpha = 0.1f))
                        .togetherWith(
                            exit = slideOutVertically(
                                animationSpec = spatialSpec.slowSpatialSpec(),
                                targetOffsetY = { -it }
                            ) + fadeOut(targetAlpha = 0.1f)
                        )
                },
                contentKey = { it::class }
            ) { targetState ->
                when (targetState) {
                    SeqFormat.SeqVideo -> {
                        SeqVideoButtons(downloaderSettingsViewModel)
                    }

                    SeqFormat.SeqAudio -> {
                        SeqAudioButtons(downloaderSettingsViewModel)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DownmuxerColors.systemNavBar)
                .windowInsetsBottomHeight(WindowInsets.navigationBars)
        )
    }
}