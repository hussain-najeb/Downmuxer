package org.foss.downmuxer.settings.ui.aboutPage

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import org.foss.downmuxer.R
import org.foss.downmuxer.components.generalComponents.LargeTopBarScaffold
import org.foss.downmuxer.components.settingsComponents.TileOptions
import org.foss.downmuxer.settings.logic.InfoListClass
import org.foss.downmuxer.settings.logic.TilePosition
import org.foss.downmuxer.settings.logic.getAppVersionName
import org.foss.downmuxer.ui.theme.DownmuxerColors
import org.foss.downmuxer.utils.SettingsScreens
import org.foss.downmuxer.utils.openUrl

@Composable
fun AboutPage(navController: NavController) {
    val context = LocalContext.current
    val versionName = remember { context.getAppVersionName() }

    val aboutSettingLists = listOf(
        InfoListClass(
            title = "README Page",
            description = "Check Github Repo for more info",
            icon = Icons.Default.Description,
            onClick = {
                context.openUrl("https://github.com/hussain-najeb/Downmuxer")
            },
            position = TilePosition.SOLO
        ),
        InfoListClass(
            title = "App Version",
            description = "The current version of the app is $versionName",
            icon = Icons.Outlined.Info,
            position = TilePosition.SOLO
        ),
        InfoListClass(
            title = "Dependency And Library Versions",
            description = "Press to see all the versions of dependencies and libraries the app uses",
            image = R.drawable.library,
            onClick = { navController.navigate(SettingsScreens.LibraryPage) },
            position = TilePosition.SOLO
        )
    )


    LargeTopBarScaffold(
        title = "About Page",
        onBack = navController::popBackStack
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DownmuxerColors.background)
                .verticalScroll(rememberScrollState())
                .padding(paddingValues)
        ) {

            Spacer(modifier = Modifier.height(10.dp))

            aboutSettingLists.forEach { aboutList ->
                TileOptions(
                    title = aboutList.title,
                    description = aboutList.description,
                    activeColor = aboutList.activeColor,
                    contentColor = aboutList.contentColor,
                    shape = aboutList.position.TileShaper(),
                    icon = aboutList.icon,
                    image = aboutList.image,
                    onClick = {
                        aboutList.onClick?.invoke()
                        aboutList.route?.let { navController.navigate(it) }
                    },
                    content = aboutList.content,
                    liner = aboutList.liner,
                    trailingContent = aboutList.trailingContent
                )
            }
        }
    }
}