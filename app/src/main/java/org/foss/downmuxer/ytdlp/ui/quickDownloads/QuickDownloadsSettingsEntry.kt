package org.foss.downmuxer.ytdlp.ui.quickDownloads

import androidx.compose.animation.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.foss.downmuxer.components.generalComponents.ModularSegmentedButtons
import org.foss.downmuxer.settings.logic.DownloaderSettingsViewModel
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.QuickAudioQuality
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.QuickDownloadFormats
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.QuickVideoQuality


@Composable
fun QuickDownloadSettingQuality(
    downloaderSettingsViewModel: DownloaderSettingsViewModel
) {
    val settings by downloaderSettingsViewModel.settings.collectAsStateWithLifecycle()
    val formatPick = settings.quickFormat
    val spatialSpec = MaterialTheme.motionScheme

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        ModularSegmentedButtons(
            optionsList = listOf(
                QuickDownloadFormats.QuickVideo to "Video",
                QuickDownloadFormats.QuickAudio to "Audio"
            ),
            selectedOption = formatPick,
            onSelected = downloaderSettingsViewModel::setQuickFormat
        )

        Spacer(modifier = Modifier.height(10.dp))

        AnimatedContent(
            targetState = formatPick,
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
                QuickDownloadFormats.QuickVideo -> {
                    QuickVideo(downloaderSettingsViewModel)
                }

                QuickDownloadFormats.QuickAudio -> {
                    QuickAudio(downloaderSettingsViewModel)
                }
            }
        }
    }
}

@Composable
fun QuickVideo(
    downloaderSettingsViewModel: DownloaderSettingsViewModel
) {
    val settings by downloaderSettingsViewModel.settings.collectAsStateWithLifecycle()
    val video = settings.quickVideo
    ModularSegmentedButtons(
        optionsList = listOf(
            QuickVideoQuality.HD1080 to "1080",
            QuickVideoQuality.HD720 to "720",
            QuickVideoQuality.SD480 to "480",
            QuickVideoQuality.Q360 to "360",
            QuickVideoQuality.Q240 to "240",
            QuickVideoQuality.Q144 to "144"
        ),
        selectedOption = video,
        onSelected = downloaderSettingsViewModel::setQuickVideo
    )
}

@Composable
fun QuickAudio(
    downloaderSettingsViewModel: DownloaderSettingsViewModel
) {
    val settings by downloaderSettingsViewModel.settings.collectAsStateWithLifecycle()
    val audio = settings.quickAudio
    ModularSegmentedButtons(
        optionsList = listOf(
            QuickAudioQuality.Best to "Best",
            QuickAudioQuality.High to "High",
            QuickAudioQuality.Medium to "Medium",
            QuickAudioQuality.Low to "Low"
        ),
        selectedOption = audio,
        onSelected = downloaderSettingsViewModel::setQuickAudio
    )
}