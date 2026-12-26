package org.foss.downmuxer.ytdlp.ui.mainScreen

import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import org.foss.downmuxer.R
import org.foss.downmuxer.components.buttons.CancelButton
import org.foss.downmuxer.components.buttons.StandardButton
import org.foss.downmuxer.components.generalComponents.AppSnackBar
import org.foss.downmuxer.components.generalComponents.LargeTopBarScaffold
import org.foss.downmuxer.components.settingsComponents.TileOptions
import org.foss.downmuxer.settings.logic.DownloaderSettingsViewModel
import org.foss.downmuxer.settings.logic.TilePosition
import org.foss.downmuxer.ui.theme.DownmuxerColors
import org.foss.downmuxer.utils.Miscellaneous
import org.foss.downmuxer.utils.SettingsScreens
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.DownloadStatus
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.DownloaderViewModel
import org.foss.downmuxer.ytdlp.ui.mainScreen.downloaderStates.DownloaderCards

@Composable
fun DownloadContent(
    navController: NavController,
    downloaderSettings: DownloaderSettingsViewModel,
    downloaderViewModel: DownloaderViewModel
) {
    val settings by downloaderSettings.settings.collectAsStateWithLifecycle()
    val videoConversionWarning = settings.videoComp
    val showUpdateReminder = settings.updateReminder
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val session = downloaderViewModel.main
    val sessionState by session.state.collectAsStateWithLifecycle()
    val downloadUrl by session.downloadUrl.collectAsStateWithLifecycle()
    val doingTask =
        sessionState is DownloadStatus.LoadingMetadata ||
            sessionState is DownloadStatus.Downloading ||
            sessionState is DownloadStatus.UserArgs ||
            sessionState is DownloadStatus.Completed ||
            sessionState is DownloadStatus.Error

    val isError = sessionState is DownloadStatus.Error
    val clipboard = LocalClipboard.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val submitUrl = {
        keyboardController?.hide()
        if (downloadUrl.isBlank()) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = "Please enter a URL", duration = SnackbarDuration.Short
                )
            }
        } else {
            session.userPickedArgs()
        }
    }

    LargeTopBarScaffold(
        title = "Downloader",
        onBack = navController::popBackStack,
        firstButton = { navController.navigate(Miscellaneous.DownloaderHistory) },
        firstImage = R.drawable.history,
        snackbarHost = { AppSnackBar(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DownmuxerColors.background),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxSize()
                    .imePadding()
                    .background(DownmuxerColors.background)
            ) {

                Spacer(modifier = Modifier.height(6.dp))

                DownloadUpdateButton(
                    navController = navController,
                    showUpdateReminder = showUpdateReminder,
                    onDismiss = { downloaderSettings.setUpdateReminder(false) }
                )

                if (videoConversionWarning) Text(
                    text = "Video Conversion is on, don't cancel the download if it looks stuck, ffmpeg is doing magic.",
                    color = DownmuxerColors.white,
                    fontSize = 16.sp,
                    fontStyle = FontStyle.Italic,
                    fontFamily = FontFamily.Default,
                    modifier = Modifier.padding(5.dp)
                )

                Connections() // Just some stuff with the various connection types

                DownloaderCards(
                    sessionState,
                    session,
                    navController = navController,
                    snackbarHostState = snackbarHostState,
                    settingsViewModel = downloaderSettings
                )

                Spacer(modifier = Modifier.padding(top = 16.dp))

                if (!doingTask) Box(modifier = Modifier.wrapContentSize()) {
                    OutlinedTextField(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 15.dp, end = 15.dp),
                        value = downloadUrl,
                        isError = isError,
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DownmuxerColors.downmuxerGenericBorder,
                            unfocusedBorderColor = DownmuxerColors.downmuxerHelperBorder,
                            focusedLabelColor = DownmuxerColors.gray,
                            cursorColor = DownmuxerColors.white,
                            focusedTextColor = DownmuxerColors.white,
                            unfocusedTextColor = DownmuxerColors.white,
                            errorTextColor = DownmuxerColors.downmuxerLightErrorTextColor,
                            errorBorderColor = DownmuxerColors.downmuxerHelperBorder,
                            errorLabelColor = DownmuxerColors.downmuxerLightErrorTextColor,
                            errorCursorColor = DownmuxerColors.downmuxerLightErrorTextColor,
                            errorContainerColor = DownmuxerColors.darkPurple,
                            unfocusedContainerColor = DownmuxerColors.warmPurple,
                            focusedContainerColor = DownmuxerColors.darkPurple
                        ),
                        onValueChange = session::updateUrl,
                        placeholder = {
                            Text(
                                text = "Type URL Here",
                                fontFamily = FontFamily.Default,
                                textAlign = TextAlign.Start,
                                color = DownmuxerColors.offWhiteTextColor,
                                modifier = Modifier.padding(start = 9.dp, bottom = 5.dp)
                            )
                        },
                        trailingIcon = {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = downloadUrl.isNotEmpty(),
                                enter = slideInVertically(tween(70)) + fadeIn(tween(100)),
                                exit = slideOutVertically(tween(70)) + fadeOut(tween(100))
                            ) {
                                CancelButton(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .padding(end = 2.dp),
                                    transparency = true,
                                    onClick = { session.updateUrl("") }
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.None,
                            autoCorrectEnabled = false,
                            keyboardType = KeyboardType.Uri,
                            imeAction = ImeAction.Go
                        ),
                        keyboardActions = KeyboardActions(
                            onGo = { submitUrl() }
                        ),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.BottomEnd
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.End
                ) {
                    // ClipBoard Button
                    if (!doingTask) StandardButton(
                        image = R.drawable.copy,
                        modifier = Modifier.padding(15.dp),
                        onClick = {
                            scope.launch {
                                val clipData = clipboard.getClipEntry()?.clipData
                                val text = if (clipData != null && clipData.itemCount > 0) {
                                    clipData.getItemAt(0)?.text?.toString()
                                } else {
                                    null
                                }
                                if (!text.isNullOrBlank()) {
                                    session.updateUrl(text.trim())
                                } else {
                                    snackbarHostState.showSnackbar(
                                        message = "Empty clipboard",
                                        duration = SnackbarDuration.Short
                                    )
                                }
                            }
                        }
                    )

                    // Download Button
                    if (!doingTask) StandardButton(
                        modifier = Modifier.padding(15.dp),
                        image = R.drawable.download_side_bar,
                        activeColor = DownmuxerColors.downmuxerErrorCardColor,
                        activeIconColor = DownmuxerColors.white,
                        onClick = { submitUrl() }
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.BottomStart
                ) {
                    // SeqDownload Button
                    if (!doingTask) StandardButton(
                        modifier = Modifier.padding(15.dp),
                        image = R.drawable.sequence,
                        onClick = {
                            navController.navigate(Miscellaneous.SequentialDownloader)
                        }
                    )
                }
            }
        }
    }
}


@Composable
private fun Connections() {
    val context = LocalContext.current
    val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
    val network = connectivityManager.activeNetwork
    val capabilities = connectivityManager.getNetworkCapabilities(network)
    val hasValidatedInternet = capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
    val connectedToCellular = capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
    val connectedToVPN = capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
    val connectedToEthernet = capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true
    val connectedToAriDrop = capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI_AWARE) == true
    val connectedToUsb = capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_USB) == true


    val networkDescriptions = when {
        capabilities == null -> "You aren't connected to a network, please connect to use the downloader."
        !hasValidatedInternet -> "You don't seem to have internet access, please connect to a sufficient network"
        connectedToVPN -> "Using Cloudflare DNS?"
        connectedToCellular -> "Cellular? Really?"
        connectedToEthernet -> "Wow, Ethernet? How did you do that?"
        connectedToAriDrop -> "Interesting choice for a network connection"
        connectedToUsb -> "Network over Usb? Interesting"
        else -> null
    }
    if (networkDescriptions != null) {
        Text(
            text = networkDescriptions,
            color = DownmuxerColors.offWhiteTextColor,
            fontSize = 13.sp,
            fontStyle = FontStyle.Italic,
            fontFamily = FontFamily.Default,
            modifier = Modifier.padding(10.dp)
        )
    }
}

@Composable
private fun DownloadUpdateButton(
    navController: NavController,
    showUpdateReminder: Boolean,
    onDismiss: () -> Unit
) {
    Box(Modifier.fillMaxWidth()) {
        if (showUpdateReminder) TileOptions(
            title = "Update yt-dlp",
            description = "Tap to manually update yt-dlp in settings for the latest site fixes, or dismiss.",
            activeColor = DownmuxerColors.white,
            image = R.drawable.update_icon,
            contentColor = DownmuxerColors.downriver,
            onClick = {
                navController.navigate(SettingsScreens.SimpleDownloader)
            },
            shape = TilePosition.SOLO.TileShaper(),
            content = {
                IconButton(onClick = onDismiss) {
                    Icon(
                        painter = painterResource(id = R.drawable.close),
                        contentDescription = "Dismiss update prompt"
                    )
                }
            }
        )
    }
}