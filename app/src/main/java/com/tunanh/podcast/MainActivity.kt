package com.tunanh.podcast

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.tunanh.podcast.core.audio.EXTRA_PODCAST_ID
import com.tunanh.podcast.presentation.common.LocalImageLoader
import com.tunanh.podcast.presentation.design.PodcastTheme
import com.tunanh.podcast.presentation.nav.AppNav

class MainActivity : ComponentActivity() {
    private val startDetailId = mutableStateOf<String?>(null)
    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            android.util.Log.w("MainActivity", "Notification permission denied")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as App).container
        startDetailId.value = intent?.getStringExtra(EXTRA_PODCAST_ID)
        requestNotificationIfNeeded()
        if (window.decorView.isAttachedToWindow) {
            hideNavigationBars()
        } else {
            window.decorView.post {
                hideNavigationBars()
            }
        }
        setContent {
            PodcastTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    CompositionLocalProvider(LocalImageLoader provides container.imageLoader) {
                        AppNav(
                            container = container,
                            startDetailId = startDetailId.value,
                            onConsumeStartDetail = { startDetailId.value = null }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        startDetailId.value = intent.getStringExtra(EXTRA_PODCAST_ID)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        hideNavigationBars()
    }

    private fun hideNavigationBars() {
        try {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val controller = WindowInsetsControllerCompat(window, window.decorView)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.navigationBars())
        } catch (e: Exception) {
            // Fallback for Android 15 compatibility issues
            // Log the error but don't crash the app
            android.util.Log.w("MainActivity", "Failed to hide system bars: ${e.message}")
        }
    }

    private fun requestNotificationIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val permission = Manifest.permission.POST_NOTIFICATIONS
        val granted = ContextCompat.checkSelfPermission(this, permission) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
        if (!granted) {
            requestNotificationPermission.launch(permission)
        }
    }
}
