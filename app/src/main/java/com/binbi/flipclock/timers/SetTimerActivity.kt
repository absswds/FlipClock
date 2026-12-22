package com.binbi.flipclock.timers

import android.app.Activity
import android.os.Bundle
import android.provider.AlarmClock
import com.binbi.flipclock.AppDestination
import com.binbi.flipclock.FlipClockApplication
import com.binbi.flipclock.MainActivity

/** Lets the assistant and other apps set a timer, see [AlarmClock.ACTION_SET_TIMER]. Never visible. */
class SetTimerActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val seconds = intent.getIntExtra(AlarmClock.EXTRA_LENGTH, 0)
        val starts = intent.action == AlarmClock.ACTION_SET_TIMER && seconds in 1..MAX_SECONDS
        if (starts) FlipClockApplication.from(this).timers.startTimer(seconds * 1_000L)
        // Without a length there is still something to choose.
        if (!starts || !intent.getBooleanExtra(AlarmClock.EXTRA_SKIP_UI, false)) {
            startActivity(MainActivity.intent(this, AppDestination.Timer))
        }
        finish()
    }

    private companion object {
        const val MAX_SECONDS = 24 * 60 * 60
    }
}
