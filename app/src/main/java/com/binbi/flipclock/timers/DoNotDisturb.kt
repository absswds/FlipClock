package com.binbi.flipclock.timers

import android.app.AutomaticZenRule
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Build
import android.service.notification.Condition
import android.service.notification.ZenPolicy
import androidx.annotation.RequiresApi
import com.binbi.flipclock.MainActivity
import com.binbi.flipclock.R
import com.binbi.flipclock.core.settings.labelFor
import com.binbi.flipclock.core.settings.resolveAppLanguage
import com.binbi.flipclock.productivity.PomodoroMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Paused, or on a break, is not focusing. */
val SavedTimers.isFocusing: Boolean
    get() = pomodoro.mode == PomodoroMode.FOCUS && pomodoro.timer.isRunning

/**
 * Keeps the phone quiet while a focus session runs, if the user wants that.
 *
 * It does so with a rule of its own in the system's Do Not Disturb settings. The system adds that
 * to what the user has turned on, so ending the rule never ends a Do Not Disturb that isn't ours.
 */
class DoNotDisturb(private val context: Context) {

    private val prefs = context.getSharedPreferences("do_not_disturb", Context.MODE_PRIVATE)
    private val manager = context.getSystemService(NotificationManager::class.java)

    private val _isOn = MutableStateFlow(false)

    /** Wanted by the user, and allowed. */
    val isOn: StateFlow<Boolean> = _isOn.asStateFlow()

    /** Only the user can give it, in the system's settings. */
    val hasAccess: Boolean get() = manager.isNotificationPolicyAccessGranted

    fun setWanted(wanted: Boolean, timers: SavedTimers) {
        prefs.edit().putBoolean(WANTED, wanted).apply()
        follow(timers)
    }

    /** Makes the rule match the focus session. */
    fun follow(timers: SavedTimers) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        val hasAccess = hasAccess
        _isOn.value = hasAccess && prefs.getBoolean(WANTED, false)
        if (hasAccess) setActive(_isOn.value && timers.isFocusing)
    }

    /** After a restart of the device the rule may have lost its state. */
    fun followAfterRestart(timers: SavedTimers) {
        prefs.edit().remove(ACTIVE).apply()
        follow(timers)
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun setActive(active: Boolean) {
        // The user can delete the rule.
        val existing = prefs.getString(RULE, null)?.takeIf { manager.getAutomaticZenRule(it) != null }
        // Only on a change, or it would undo what the user does in the meantime.
        val isUpToDate = prefs.contains(ACTIVE) && prefs.getBoolean(ACTIVE, false) == active
        if (isUpToDate && (existing != null || !active)) return

        val rule = existing ?: if (active) addRule() else null
        if (rule != null) {
            manager.setAutomaticZenRuleState(
                rule,
                Condition(conditionId, "", if (active) Condition.STATE_TRUE else Condition.STATE_FALSE),
            )
        }
        prefs.edit().putString(RULE, rule).putBoolean(ACTIVE, active).apply()
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun addRule(): String = manager.addAutomaticZenRule(
        AutomaticZenRule(
            "${context.getString(R.string.app_name)} ${labelFor(resolveAppLanguage("auto"), "focus")}",
            null,
            ComponentName(context, MainActivity::class.java),
            conditionId,
            // A timer has to be heard. Everything else is as in the user's own Do Not Disturb settings.
            ZenPolicy.Builder().allowAlarms(true).build(),
            NotificationManager.INTERRUPTION_FILTER_PRIORITY,
            true,
        ),
    )

    private val conditionId: Uri get() = Condition.newId(context).appendPath("focus").build()

    companion object {
        /** Before Android 10 an app could only change Do Not Disturb as a whole. */
        val isSupported: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

        private const val WANTED = "wanted"
        private const val ACTIVE = "active"
        private const val RULE = "rule"
    }
}
