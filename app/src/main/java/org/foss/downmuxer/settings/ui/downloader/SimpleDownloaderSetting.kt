package org.foss.downmuxer.settings.ui.downloader

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import org.foss.downmuxer.R
import org.foss.downmuxer.components.generalComponents.AppSnackBar
import org.foss.downmuxer.components.generalComponents.MediumTopBarScaffold
import org.foss.downmuxer.components.generalComponents.ModularSegmentedButtons
import org.foss.downmuxer.components.settingsComponents.SettingsSwitch
import org.foss.downmuxer.components.settingsComponents.TileOptions
import org.foss.downmuxer.settings.logic.DownloaderSettingsViewModel
import org.foss.downmuxer.settings.logic.InfoListClass
import org.foss.downmuxer.settings.logic.TilePosition
import org.foss.downmuxer.ui.theme.DownmuxerColors
import org.foss.downmuxer.utils.rememberNotificationPermissionRequest
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.YtdlpChannel


@Composable
fun SimpleDownloaderPage(
    navController: NavHostController,
    downloaderSettingsViewModel: DownloaderSettingsViewModel,
    onSyncNotificationState: (Boolean) -> Unit
) {
    // DataStore vals
    val settings by downloaderSettingsViewModel.settings.collectAsStateWithLifecycle()
    val ytdlpDetails = settings.ytdlpDetails
    val history = settings.history
    val bellState = settings.downloaderBellState
    val updateReminder = settings.updateReminder
    val updateChannel = settings.ytdlpChannel
    val currentVersionName by downloaderSettingsViewModel.currentVersionName.collectAsStateWithLifecycle()
    val isCheckingForUpdate by downloaderSettingsViewModel.isCheckingForUpdate.collectAsStateWithLifecycle()
    val ytdlpUpdateStatus by downloaderSettingsViewModel.ytdlpUpdateStatus.collectAsStateWithLifecycle()

    // Miscellaneous vals/funs
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val highlight = SpanStyle(color = DownmuxerColors.warmBlue, fontStyle = FontStyle.Italic)
    val normalText = SpanStyle(color = DownmuxerColors.white)


    val requestNotificationPermission = rememberNotificationPermissionRequest(
        onSyncNotificationState = onSyncNotificationState,
        onGranted = {
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = "Notifications enabled",
                    duration = SnackbarDuration.Short
                )
            }
        },
        onPermissionDenied = {
            downloaderSettingsViewModel.setDownloaderBellState(false)
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = "Permission denied",
                    duration = SnackbarDuration.Short
                )
            }
        }
    )

    val simpleDownloaderSettings = listOf(
        InfoListClass(
            title = "Update yt-dlp",
            description = if (isCheckingForUpdate) ytdlpUpdateStatus ?: "Checking for update..." else "Current version is $currentVersionName",
            icon = Icons.Default.Update,
            dialogAppearance = true,
            dialogTitle = "Updating yt-dlp",
            dialogImage = R.drawable.update_icon,
            specialDescription = buildAnnotatedString {
                withStyle(normalText) { append("Manually fetch a newer ") }
                withStyle(highlight) { append("yt-dlp") }
                withStyle(normalText) { append(" Python zipapp directly from GitHub (outside F-Droid verification) for site fixes and extractor updates. Pick ") }
                withStyle(highlight) { append("Stable") }
                withStyle(normalText) { append(", ") }
                withStyle(highlight) { append("Nightly") }
                withStyle(normalText) { append(", or ") }
                withStyle(highlight) { append("Master") }
                withStyle(normalText) { append(" below to update.") }
            },
            dialogContent = {
                ModularSegmentedButtons(
                    enabled = !isCheckingForUpdate,
                    optionsList = listOf(
                        YtdlpChannel.Stable to "Stable",
                        YtdlpChannel.Nightly to "Nightly",
                        YtdlpChannel.Master to "Master"
                    ),
                    selectedOption = updateChannel,
                    onSelected = downloaderSettingsViewModel::checkYtdlpUpdate
                )
            },
            position = TilePosition.TOP,
            content = {
                if (isCheckingForUpdate) {
                    LoadingIndicator(color = DownmuxerColors.white)
                }
            }
        ),
        InfoListClass(
            title = "Update reminder",
            description = if (updateReminder) "Show the yt-dlp update banner" else "Hide the yt-dlp update banner",
            liner = true,
            image = R.drawable.update_icon,
            onClick = { downloaderSettingsViewModel.setUpdateReminder(!updateReminder) },
            content = {
                SettingsSwitch(
                    checked = updateReminder,
                    onCheckedChange = downloaderSettingsViewModel::setUpdateReminder
                )
            },
            position = TilePosition.MIDDLE
        ),
        InfoListClass(
            title = "Notifications",
            description = if (bellState) "Notification enabled" else "Press to enable notifications ",
            image = if (bellState) R.drawable.bell_on else R.drawable.bell_off,
            onClick = requestNotificationPermission,
            position = TilePosition.MIDDLE
        ),
        InfoListClass(
            title = "History",
            description = "Enable/Disable history",
            liner = true,
            image = if (history) R.drawable.history_on else R.drawable.history_off,
            content = {
                SettingsSwitch(
                    checked = history,
                    onCheckedChange = downloaderSettingsViewModel::setHistory
                )
            },
            position = TilePosition.MIDDLE
        ),
        InfoListClass(
            title = if (ytdlpDetails) "Shown Logs" else "Hidden Logs",
            liner = true,
            description = if (ytdlpDetails) "Shown the downloader Logs" else "Hidden the downloader Logs",
            image = if (ytdlpDetails) R.drawable.eye_open else R.drawable.eye_closed,
            dialogAppearance = true,
            dialogTitle = "Logging",
            dialogImage = R.drawable.log,
            specialDescription = buildAnnotatedString {
                withStyle(normalText) { append("This is the flag for enabling the ") }
                withStyle(highlight) { append("yt-dlp") }
                withStyle(normalText) { append(" logs, for better inspection of what happens under-the-hood.") }
            },
            content = {
                SettingsSwitch(
                    checked = ytdlpDetails,
                    onCheckedChange = downloaderSettingsViewModel::setYtdlpDetails
                )
            },
            position = TilePosition.BOTTOM
        ),
    )


    MediumTopBarScaffold(
        title = "Downloader Settings",
        onBack = navController::popBackStack,
        snackbarHost = { AppSnackBar(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DownmuxerColors.background)
                .verticalScroll(rememberScrollState())
                .padding(paddingValues),
        ) {
            Text(
                text = "General",
                modifier = Modifier.padding(
                    start = 16.dp, top = 20.dp, bottom = 8.dp
                ),
                fontSize = 18.sp,
                color = DownmuxerColors.downmuxerActiveButton,
                style = MaterialTheme.typography.labelLarge,
            )

            simpleDownloaderSettings.forEach { setting ->
                TileOptions(
                    title = setting.title,
                    description = setting.description,
                    activeColor = setting.activeColor,
                    contentColor = setting.contentColor,
                    shape = setting.position.TileShaper(),
                    icon = setting.icon,
                    image = setting.image,
                    content = setting.content,
                    trailingContent = setting.trailingContent,
                    onClick = {
                        setting.onClick?.invoke()
                        setting.route?.let { navController.navigate(it) }
                    },
                    dialogShow = setting.dialogAppearance,
                    dialogTitle = setting.dialogTitle,
                    dialogDescription = setting.dialogDescription,
                    dialogImage = setting.dialogImage,
                    dialogContent = setting.dialogContent,
                    specialDescription = setting.specialDescription,
                    liner = setting.liner
                )
            }

            Text(
                text = "Advanced",
                modifier = Modifier.padding(
                    start = 16.dp, top = 20.dp, bottom = 8.dp
                ),
                fontSize = 18.sp,
                color = DownmuxerColors.downmuxerActiveButton,
                style = MaterialTheme.typography.labelLarge,
            )

            AdvancedDownloaderSettings(
                downloaderSettingsViewModel = downloaderSettingsViewModel,
                navController = navController,
                snackbarHostState = snackbarHostState
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
