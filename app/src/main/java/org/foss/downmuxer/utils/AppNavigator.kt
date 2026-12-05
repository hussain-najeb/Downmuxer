package org.foss.downmuxer.utils

import android.content.Intent
import android.net.Uri
import android.util.Patterns
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.core.content.IntentCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import org.foss.downmuxer.components.downloaderComponents.DownloaderLogs
import org.foss.downmuxer.ffmpeg.logic.FFmpegViewModel
import org.foss.downmuxer.ffmpeg.ui.ConverterScreen
import org.foss.downmuxer.ffmpeg.ui.ffmpegStateCards.FFmpegLogs
import org.foss.downmuxer.main.HomeScreen
import org.foss.downmuxer.settings.logic.DownloaderSettingsViewModel
import org.foss.downmuxer.settings.logic.FFmpegSettingsViewModel
import org.foss.downmuxer.settings.ui.SettingsScreen
import org.foss.downmuxer.settings.ui.aboutPage.AboutPage
import org.foss.downmuxer.settings.ui.aboutPage.LibraryPage
import org.foss.downmuxer.settings.ui.converter.SimpleFFmpegSetting
import org.foss.downmuxer.settings.ui.downloader.SimpleDownloaderPage
import org.foss.downmuxer.ytdlp.logic.oneTimeDownloader.DownloaderViewModel
import org.foss.downmuxer.ytdlp.logic.sequentialDownloader.SequentialViewModel
import org.foss.downmuxer.ytdlp.ui.history.History
import org.foss.downmuxer.ytdlp.ui.mainScreen.DownloadContent
import org.foss.downmuxer.ytdlp.ui.mainScreen.DownloaderArgs
import org.foss.downmuxer.ytdlp.ui.sequentialDownloader.SeqLogs
import org.foss.downmuxer.ytdlp.ui.sequentialDownloader.SequentialContent


sealed interface AppRoute

sealed interface MainScreens : AppRoute {
    @Serializable data object Home : MainScreens
    @Serializable data object Settings : MainScreens
    @Serializable data object Downloader : MainScreens
    @Serializable data object Converter : MainScreens
}

sealed interface SettingsScreens : AppRoute {
    @Serializable data object SimpleDownloader : SettingsScreens
    @Serializable data object SimpleFFmpeg : SettingsScreens
    @Serializable data object AboutAppPage : SettingsScreens
    @Serializable data object LibraryPage : SettingsScreens
}

sealed interface Miscellaneous : AppRoute {
    @Serializable data object FFmpegLog : Miscellaneous
    @Serializable data class DownloaderLogs(val isQuick: Boolean = false) : Miscellaneous
    @Serializable data object DownloaderHistory : Miscellaneous
    @Serializable data object DownloaderArgs : Miscellaneous
    @Serializable data object SequentialDownloader : Miscellaneous
    @Serializable data object DownloaderSeqLogs : Miscellaneous
}


@Composable
fun DownmuxerAppMainScreen(
    incomingIntent: Intent? = null,
    onIntentConsumed: () -> Unit = {}
) {
    val navController = rememberNavController()
    val downloaderViewModel: DownloaderViewModel = viewModel()
    val sequentialViewModel: SequentialViewModel = viewModel()
    val downloaderSettingsViewModel: DownloaderSettingsViewModel = viewModel()
    val ffmpegViewModel: FFmpegViewModel = viewModel()
    val ffmpegSettingsViewModel: FFmpegSettingsViewModel = viewModel()

    val syncNotificationBellState: (Boolean) -> Unit = { enabled ->
        downloaderSettingsViewModel.setDownloaderBellState(enabled)
        ffmpegSettingsViewModel.setFFmpegBellState(enabled)
    }

    LaunchedEffect(incomingIntent) {
        val intent = incomingIntent ?: return@LaunchedEffect
        when (val action = intent.toIncomingAction()) {
            is IncomingAction.SharedUrl -> {
                downloaderViewModel.main.applySharedUrl(action.url)
                navController.navigate(MainScreens.Downloader) { launchSingleTop = true }
            }

            is IncomingAction.SharedMedia -> {
                ffmpegViewModel.applySharedMedia(action.uri)
                navController.navigate(MainScreens.Converter) { launchSingleTop = true }
            }

            is IncomingAction.DeepLink -> {
                val alreadyOnTarget = when (action.intent.data?.host) {
                    "downloader" -> navController.currentDestination?.hasRoute<MainScreens.Downloader>() == true
                    "converter" -> navController.currentDestination?.hasRoute<MainScreens.Converter>() == true
                    else -> false
                }
                if (!alreadyOnTarget) {
                    navController.handleDeepLink(action.intent)
                }
            }

            null -> Unit
        }
        onIntentConsumed()
    }

    NavHost(
        navController = navController,
        startDestination = MainScreens.Home,
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300))
        }
    ) {
        // Main Screens
        composable<MainScreens.Home> {
            HomeScreen(
                navController = navController,
                downloaderSettingsViewModel = downloaderSettingsViewModel,
                ffmpegViewModel = ffmpegViewModel,
                downloaderViewModel = downloaderViewModel,
                sequentialViewModel = sequentialViewModel
            )
        }
        composable<MainScreens.Settings> { SettingsScreen(navController) }
        composable<MainScreens.Downloader>(
            deepLinks = listOf(navDeepLink { uriPattern = "downmuxer://downloader" })
        ) {
            DownloadContent(
                navController = navController,
                downloaderSettings = downloaderSettingsViewModel,
                downloaderViewModel = downloaderViewModel
            )
        }
        composable<MainScreens.Converter>(
            deepLinks = listOf(navDeepLink { uriPattern = "downmuxer://converter" })
        ) {
            ConverterScreen(
                navController = navController,
                ffmpegViewModel = ffmpegViewModel
            )
        }

        // Settings Screens
        composable<SettingsScreens.SimpleDownloader> {
            SimpleDownloaderPage(
                navController = navController,
                downloaderSettingsViewModel = downloaderSettingsViewModel,
                onSyncNotificationState = syncNotificationBellState
            )
        }
        composable<SettingsScreens.SimpleFFmpeg> {
            SimpleFFmpegSetting(
                navController = navController,
                ffmpegSettingsViewModel = ffmpegSettingsViewModel,
                onSyncNotificationState = syncNotificationBellState
            )
        }
        composable<SettingsScreens.AboutAppPage> { AboutPage(navController) }
        composable<SettingsScreens.LibraryPage> { LibraryPage(navController) }

        // FFmpeg
        composable<Miscellaneous.FFmpegLog> {
            FFmpegLogs(
                navController = navController,
                ffmpegViewModel = ffmpegViewModel
            )
        }

        // yt-dlp
        composable<Miscellaneous.DownloaderLogs> { backStackEntry ->
            val route = backStackEntry.toRoute<Miscellaneous.DownloaderLogs>()
            DownloaderLogs(
                navController = navController,
                downloaderViewModel = downloaderViewModel,
                isQuick = route.isQuick
            )
        }
        composable<Miscellaneous.DownloaderArgs> {
            DownloaderArgs(
                navController = navController,
                downloaderSettingsViewModel = downloaderSettingsViewModel
            )
        }
        composable<Miscellaneous.DownloaderHistory> { History(navController) }
        composable<Miscellaneous.SequentialDownloader> {
            SequentialContent(
                navController = navController,
                sequentialViewModel = sequentialViewModel,
                downloaderSettingsViewModel = downloaderSettingsViewModel
            )
        }
        composable<Miscellaneous.DownloaderSeqLogs> {
            SeqLogs(
                navController = navController,
                sequentialViewModel = sequentialViewModel
            )
        }
    }
}

private sealed interface IncomingAction {
    data class SharedUrl(val url: String) : IncomingAction
    data class SharedMedia(val uri: Uri) : IncomingAction
    data class DeepLink(val intent: Intent) : IncomingAction
}

private fun Intent.toIncomingAction(): IncomingAction? = when (action) {
    Intent.ACTION_SEND -> when {
        type == "text/plain" -> getStringExtra(Intent.EXTRA_TEXT)
            ?.takeIf { it.isNotBlank() }
            ?.let { IncomingAction.SharedUrl(extractSharedUrl(it)) }

        type?.let { it.startsWith("video/") || it.startsWith("audio/") || it.startsWith("image/") } == true -> (
            IntentCompat.getParcelableExtra(this, Intent.EXTRA_STREAM, Uri::class.java)
                ?: clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.uri
            )?.let(IncomingAction::SharedMedia)

        else -> null
    }

    Intent.ACTION_VIEW -> IncomingAction.DeepLink(this)
    else -> null
}

private fun extractSharedUrl(text: String): String {
    val matcher = Patterns.WEB_URL.matcher(text)
    return if (matcher.find()) matcher.group() else text.trim()
}