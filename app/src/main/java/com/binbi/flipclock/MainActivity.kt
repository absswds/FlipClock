package com.binbi.flipclock

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat

/**
 * Hosts the whole Compose app, edge to edge, and keeps the screen on (bedside/standby use).
 * Notifications, shortcuts and widgets open it at a certain page, see [intent].
 */
class MainActivity : ComponentActivity() {

    private var requested by mutableStateOf<AppDestination?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // Otherwise the window changes size whenever the status bar comes or goes.
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        // After a rotation the app is already where the user left it.
        if (savedInstanceState == null) requested = intent.destination

        setContent {
            FlipClockApp(requested = requested, onRequestHandled = { requested = null })
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        requested = intent.destination
    }

    companion object {
        private const val EXTRA_DESTINATION = "destination"

        fun intent(context: Context, destination: AppDestination): Intent =
            Intent(context, MainActivity::class.java)
                .setAction(Intent.ACTION_VIEW)
                .putExtra(EXTRA_DESTINATION, destination.name)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        private val Intent.destination: AppDestination?
            get() = if (action == NotificationManager.ACTION_AUTOMATIC_ZEN_RULE) {
                // From our rule in the Do Not Disturb settings.
                AppDestination.Pomodoro
            } else {
                getStringExtra(EXTRA_DESTINATION)?.let { name -> AppDestination.entries.firstOrNull { it.name == name } }
            }
    }
}
