package org.foss.downmuxer.ytdlp.ui.history


import android.view.WindowManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import org.foss.downmuxer.components.buttons.IconTextButton
import org.foss.downmuxer.ui.theme.DownmuxerColors

@Composable
fun DeleteDatabaseDialog(
    deletedItem: () -> Unit,
    onDismissRequest: () -> Unit,
    allPrompt: Boolean
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            decorFitsSystemWindows = false
        )
    ) {
        val view = LocalView.current
        val dialogWindow = (view.parent as? DialogWindowProvider)?.window
        SideEffect {
            dialogWindow?.apply {
                addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                setDimAmount(0.6f)
                // this is so verbose and annoying, there are three (i think) of this in the codebase
                // that do the same thing only for the nav bar thing not to go an ugly white
                // just remember that this could have been better (and without xml!)
                isNavigationBarContrastEnforced = false
                @Suppress("DEPRECATION")
                navigationBarColor = DownmuxerColors.systemNavBar.toArgb()
                WindowCompat.getInsetsController(this, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }

        Surface(
            modifier = Modifier
                .height(230.dp)
                .fillMaxWidth()
                .padding(8.dp),
            shape = RoundedCornerShape(12.dp),
            color = DownmuxerColors.darkPurple,
        ) {
            Column(
                modifier = Modifier.padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(
                        text = if (allPrompt) "Delete Items?" else "Delete Item",
                        fontSize = 22.sp,
                        fontStyle = FontStyle.Normal,
                        fontWeight = FontWeight.SemiBold,
                        color = DownmuxerColors.white
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(
                        text = if (allPrompt) "Are you sure you want to delete all items from the history entry?" else "Are you sure you want to delete this item from the history entry?",
                        fontSize = 16.sp,
                        fontStyle = FontStyle.Normal,
                        color = DownmuxerColors.offWhiteTextColor
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    IconTextButton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(5.dp),
                        inActiveColor = DownmuxerColors.downmuxerTextError,
                        text = "Delete",
                        onClick = deletedItem,
                    )
                    IconTextButton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(5.dp),
                        text = "Cancel",
                        onClick = onDismissRequest
                    )
                }
            }
        }
    }
}