package org.foss.downmuxer.settings.ui


import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.navigation.NavHostController
import org.foss.downmuxer.R
import org.foss.downmuxer.components.generalComponents.LargeTopBarScaffold
import org.foss.downmuxer.components.settingsComponents.TileOptions
import org.foss.downmuxer.settings.logic.InfoListClass
import org.foss.downmuxer.settings.logic.TilePosition
import org.foss.downmuxer.ui.theme.DownmuxerColors
import org.foss.downmuxer.utils.SettingsScreens
import org.foss.downmuxer.utils.batteryMan


@Composable
fun SettingsScreen(
    navController: NavHostController
) {
    val context = LocalContext.current
    var isIgnoringBattery by remember { mutableStateOf(context.batteryMan()) }
    val batteryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        isIgnoringBattery = context.batteryMan()
    }


    val generalSettings = remember {
        listOf(
            InfoListClass(
                title = "Downloader Settings",
                description = "Changing the settings for yt-dlp",
                image = R.drawable.yt_dlp,
                route = SettingsScreens.SimpleDownloader,
                position = TilePosition.SOLO,
                activeColor = DownmuxerColors.downmuxerErrorCardColor,
                contentColor = DownmuxerColors.white
            ),
            InfoListClass(
                title = "Converter Settings",
                description = "Changing the settings for FFmpeg",
                image = R.drawable.ffmpeg,
                route = SettingsScreens.SimpleFFmpeg,
                position = TilePosition.SOLO,
                activeColor = DownmuxerColors.ffCoreGreen,
                contentColor = DownmuxerColors.white
            ),
            InfoListClass(
                title = "About",
                description = "About page of the app",
                icon = Icons.Default.Info,
                route = SettingsScreens.AboutAppPage,
                position = TilePosition.SOLO,
                activeColor = DownmuxerColors.white
            )
        )
    }

    LargeTopBarScaffold(
        title = "Settings",
        onBack = navController::popBackStack,
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(DownmuxerColors.background),
            contentPadding = paddingValues
        ) {
            item { Spacer(modifier = Modifier.height(10.dp)) }

            items(
                items = generalSettings,
                key = InfoListClass::title
            ) { settingsList ->
                TileOptions(
                    title = settingsList.title,
                    description = settingsList.description ?: "",
                    activeColor = settingsList.activeColor,
                    contentColor = settingsList.contentColor,
                    shape = settingsList.position.TileShaper(),
                    image = settingsList.image,
                    icon = settingsList.icon,
                    onClick = {
                        settingsList.onClick?.invoke()
                        settingsList.route?.let { navController.navigate(it) }
                    },
                    content = settingsList.content
                )
            }

            if (!isIgnoringBattery) {
                item(key = "power_optimization") {
                    TileOptions(
                        title = "Power Optimization",
                        description = "Press to turn battery optimization off for the background services to work well",
                        activeColor = DownmuxerColors.white,
                        contentColor = DownmuxerColors.downriver,
                        shape = TilePosition.SOLO.TileShaper(),
                        image = R.drawable.battery,
                        onClick = {
                            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                data = "package:${context.packageName}".toUri()
                            }
                            try {
                                batteryLauncher.launch(intent)
                            } catch (_: ActivityNotFoundException) {
                                batteryLauncher.launch(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                            }
                        }
                    )
                }
            }
        }
    }
}
