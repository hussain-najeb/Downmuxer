package org.foss.downmuxer.main

import android.content.ContentValues.TAG
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.lifecycleScope
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.video.VideoFrameDecoder
import kotlinx.coroutines.launch
import org.foss.downmuxer.ui.theme.DownmuxerColors
import org.foss.downmuxer.utils.DownmuxerAppMainScreen
import org.foss.youtube.next.YoutubeDL

class MainActivity : ComponentActivity() {
    private var incomingIntent by mutableStateOf<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(DownmuxerColors.systemNavBar.toArgb())
        )
        window.isNavigationBarContrastEnforced = false
        lifecycleScope.launch {
            try {
                YoutubeDL.initializeLib(applicationContext)
            } catch (e: Exception) {
                Log.e(TAG, "failed to initialize youtubedl-android-next", e)
            }
        }

        if (savedInstanceState == null && intent?.action == Intent.ACTION_SEND) {
            incomingIntent = intent
        }

        setContent {
            setSingletonImageLoaderFactory { context ->
                ImageLoader.Builder(context)
                    .components {
                        add(VideoFrameDecoder.Factory())
                    }
                    .build()
            }
            Box(modifier = Modifier.fillMaxSize()) {
                DownmuxerAppMainScreen(
                    incomingIntent = incomingIntent,
                    onIntentConsumed = { incomingIntent = null }
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(DownmuxerColors.systemNavBar)
                        .windowInsetsBottomHeight(WindowInsets.navigationBars)
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        incomingIntent = intent
    }
}
