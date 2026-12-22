package com.binbi.flipclock

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import com.binbi.flipclock.core.settings.SettingsRepository
import com.binbi.flipclock.core.settings.resolveAppLanguage
import com.binbi.flipclock.productivity.AndroidChimePlayer
import com.binbi.flipclock.productivity.ProductivityRepository
import com.binbi.flipclock.timers.DoNotDisturb
import com.binbi.flipclock.timers.PrefsTimerStorage
import com.binbi.flipclock.timers.SavedTimers
import com.binbi.flipclock.timers.TimerCenter
import com.binbi.flipclock.timers.TimerEffects
import com.binbi.flipclock.timers.TimerNotifier
import com.binbi.flipclock.widget.updateWidgets
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/** Holds what the app, its widgets, the tile and the alarms share. */
class FlipClockApplication : Application(), Application.ActivityLifecycleCallbacks {

    val settings by lazy { SettingsRepository(this) }
    val productivity by lazy { ProductivityRepository(this) }
    val notifier by lazy { TimerNotifier(this, AndroidChimePlayer) }
    val doNotDisturb by lazy { DoNotDisturb(this) }
    val timers by lazy {
        TimerCenter(
            PrefsTimerStorage(this),
            object : TimerEffects by notifier {
                override fun onChanged(timers: SavedTimers) {
                    // First, so that the end of a focus session isn't held back.
                    doNotDisturb.follow(timers)
                    notifier.onChanged(timers)
                }
            },
        )
    }

    private val scope = MainScope()
    private var startedActivities = 0

    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(this)
        scope.launch {
            settings.settings.combine(productivity.settings, ::Pair).distinctUntilChanged().collect { (user, tools) ->
                notifier.language = resolveAppLanguage(user.language)
                updateWidgets(this@FlipClockApplication, user, tools)
            }
        }
    }

    override fun onActivityStarted(activity: Activity) {
        startedActivities++
        notifier.setAppVisible(true, timers.state.value)
    }

    override fun onActivityStopped(activity: Activity) {
        startedActivities--
        if (startedActivities == 0 && !activity.isChangingConfigurations) notifier.setAppVisible(false, timers.state.value)
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    /** Back from the system's settings, where the access may have changed. */
    override fun onActivityResumed(activity: Activity) = doNotDisturb.follow(timers.state.value)

    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit

    companion object {
        fun from(context: Context): FlipClockApplication = context.applicationContext as FlipClockApplication
    }
}
