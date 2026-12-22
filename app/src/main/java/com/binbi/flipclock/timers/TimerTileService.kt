package com.binbi.flipclock.timers

import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.binbi.flipclock.FlipClockApplication
import com.binbi.flipclock.R
import com.binbi.flipclock.core.settings.labelFor
import com.binbi.flipclock.productivity.formatDuration

/** Quick settings tile that starts and pauses the timer, and shows the time left. */
class TimerTileService : TileService() {

    private val handler = Handler(Looper.getMainLooper())
    private val update = object : Runnable {
        override fun run() {
            show()
            handler.postDelayed(this, 1_000L)
        }
    }

    // Only while the panel is open.
    override fun onStartListening() {
        handler.removeCallbacks(update)
        update.run()
    }

    override fun onStopListening() = handler.removeCallbacks(update)

    override fun onClick() {
        FlipClockApplication.from(this).timers.toggleTimer()
        show()
    }

    private fun show() {
        val app = FlipClockApplication.from(this)
        app.timers.tick()
        val timer = app.timers.state.value.timer
        qsTile?.apply {
            state = if (timer.isRunning) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            label = labelFor(app.notifier.language, "timer")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                subtitle = formatDuration(timer.remainingMillis, showHours = timer.remainingMillis >= 3_600_000L)
            }
            updateTile()
        }
    }

    companion object {
        val canAsk: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

        fun askToAdd(context: Context, label: String) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
            context.getSystemService(StatusBarManager::class.java).requestAddTileService(
                ComponentName(context, TimerTileService::class.java),
                label,
                Icon.createWithResource(context, R.drawable.ic_flip_card),
                context.mainExecutor,
            ) {}
        }
    }
}
