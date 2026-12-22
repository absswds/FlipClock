package com.binbi.flipclock.dream

import android.service.dreams.DreamService
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.binbi.flipclock.FlipClockApplication
import com.binbi.flipclock.clock.ClockScreen
import com.binbi.flipclock.clock.ClockViewModel
import com.binbi.flipclock.core.time.ClockTimeProvider
import com.binbi.flipclock.ui.theme.ClockMaterialTheme
import com.binbi.flipclock.ui.theme.rememberClockLook
import kotlinx.coroutines.delay

/** The clock as the system's screen saver, for a phone on its dock at night. */
class FlipClockDream : DreamService(), LifecycleOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        savedStateController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        // Compose looks for its owners at the root of the window.
        window.decorView.setViewTreeLifecycleOwner(this)
        window.decorView.setViewTreeSavedStateRegistryOwner(this)
        setContentView(ComposeView(this).apply { setContent { DreamClock() } })
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED
    }

    override fun onDreamingStopped() {
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
        super.onDreamingStopped()
    }

    override fun onDestroy() {
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        super.onDestroy()
    }

    @Composable
    private fun DreamClock() {
        val settings = remember { FlipClockApplication.from(this).settings.settings }.collectAsState(null).value ?: return
        val now = remember { ClockTimeProvider().timeFlow() }.collectAsState(null).value ?: return
        val look = rememberClockLook(settings.themeId)

        // A few dp every minute, so nothing burns in.
        var step by remember { mutableIntStateOf(0) }
        LaunchedEffect(Unit) {
            while (true) {
                delay(60_000L)
                step = (step + 1) % BurnInPath.size
            }
        }
        ClockMaterialTheme(look) {
            ClockScreen(
                state = ClockViewModel.buildState(now, settings).copy(theme = look.clock),
                onSettingsClick = {},
                burnInOffset = BurnInPath[step].let { (x, y) -> x.dp to y.dp },
            )
        }
    }

    private companion object {
        val BurnInPath = listOf(0 to 0, 6 to 4, 0 to 8, -6 to 4, -6 to -4, 0 to -8, 6 to -4)
    }
}
