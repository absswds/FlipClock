package com.binbi.flipclock.timers

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.binbi.flipclock.AppDestination
import com.binbi.flipclock.MainActivity
import com.binbi.flipclock.R
import com.binbi.flipclock.core.settings.AppLanguage
import com.binbi.flipclock.core.settings.labelFor
import com.binbi.flipclock.core.settings.resolveAppLanguage
import com.binbi.flipclock.productivity.ChimePlayer
import com.binbi.flipclock.productivity.PomodoroMode
import com.binbi.flipclock.productivity.TimerState
import com.binbi.flipclock.productivity.formatDuration
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

private const val CHANNEL_RUNNING = "running"
private const val CHANNEL_FINISHED = "finished"

private const val ID_TIMER = 1
private const val ID_FOCUS = 2
private const val ID_STOPWATCH = 3
private const val ID_TIMER_DONE = 11
private const val ID_FOCUS_DONE = 12

/**
 * Sets an alarm for each running timer, and stands in for the app while it is out of sight: with
 * an ongoing notification that counts by itself, and an alert when time is up.
 */
class TimerNotifier(private val context: Context, private val chimePlayer: ChimePlayer) : TimerEffects {

    private val prefs = context.getSharedPreferences("notifier", Context.MODE_PRIVATE)
    private val manager = NotificationManagerCompat.from(context)

    /** The app's language, kept here because the app may not be running when a notification is due. */
    var language: AppLanguage = resolveAppLanguage(prefs.getString("language", null) ?: "auto")
        set(value) {
            if (value == field) return
            field = value
            prefs.edit().putString("language", value.id).apply()
            createChannels()
        }

    private var appVisible = false

    private val _finishedInApp = MutableSharedFlow<TimerKind>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    /** Timers that ended while the app was on screen. */
    val finishedInApp: SharedFlow<TimerKind> = _finishedInApp.asSharedFlow()

    init {
        createChannels()
    }

    fun setAppVisible(visible: Boolean, timers: SavedTimers) {
        appVisible = visible
        if (visible) listOf(ID_TIMER_DONE, ID_FOCUS_DONE).forEach(manager::cancel)
        showRunning(timers)
    }

    override fun onChanged(timers: SavedTimers) {
        setAlarm(TimerKind.TIMER, timers.timer.dueAtMillis)
        setAlarm(TimerKind.FOCUS, timers.pomodoro.timer.dueAtMillis)
        if (!timers.timer.isComplete) manager.cancel(ID_TIMER_DONE)
        if (!timers.pomodoro.showCompletionAlert) manager.cancel(ID_FOCUS_DONE)
        showRunning(timers)
    }

    override fun onFinished(kind: TimerKind, timers: SavedTimers) {
        if (appVisible) {
            chimePlayer.play()
            _finishedInApp.tryEmit(kind)
            return
        }
        if (!canNotify()) {
            // Without the permission a sound is all there is.
            chimePlayer.play()
            return
        }
        val builder = base(CHANNEL_FINISHED, if (kind == TimerKind.TIMER) AppDestination.Timer else AppDestination.Pomodoro)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setAutoCancel(true)
        when (kind) {
            TimerKind.TIMER -> notify(
                ID_TIMER_DONE,
                builder
                    .setContentTitle(label("time_up"))
                    .setContentText(formatDuration(timers.timer.durationMillis, showHours = timers.timer.durationMillis >= HOUR))
                    .addAction(0, label("restart"), action(TimerReceiver.TIMER_RESTART))
                    .addAction(0, label("add_minute"), action(TimerReceiver.TIMER_ADD_MINUTE)),
            )
            TimerKind.FOCUS -> notify(
                ID_FOCUS_DONE,
                builder
                    // The mode has already moved on to the next phase.
                    .setContentTitle(label(if (timers.pomodoro.mode == PomodoroMode.FOCUS) "break_done" else "focus_done"))
                    .setContentText(phase(timers.pomodoro.mode))
                    .addAction(0, label("start"), action(TimerReceiver.FOCUS_TOGGLE)),
            )
        }
    }

    private fun showRunning(timers: SavedTimers) {
        val timer = timers.timer
        val focus = timers.pomodoro.timer
        val stopwatch = timers.stopwatch

        if (!appVisible && timer.isActive) {
            notify(
                ID_TIMER,
                countdown(AppDestination.Timer, label("timer"), timer)
                    .addAction(0, label(if (timer.isRunning) "pause" else "resume"), action(TimerReceiver.TIMER_TOGGLE))
                    .addAction(0, label("add_minute"), action(TimerReceiver.TIMER_ADD_MINUTE))
                    .addAction(0, label("reset"), action(TimerReceiver.TIMER_RESET)),
            )
        } else {
            manager.cancel(ID_TIMER)
        }

        if (!appVisible && focus.isActive) {
            notify(
                ID_FOCUS,
                countdown(AppDestination.Pomodoro, phase(timers.pomodoro.mode), focus)
                    .addAction(0, label(if (focus.isRunning) "pause" else "resume"), action(TimerReceiver.FOCUS_TOGGLE))
                    .addAction(0, label("skip"), action(TimerReceiver.FOCUS_SKIP)),
            )
        } else {
            manager.cancel(ID_FOCUS)
        }

        val startedAt = stopwatch.startedAtMillis
        if (!appVisible && stopwatch.isRunning && startedAt != null) {
            notify(
                ID_STOPWATCH,
                ongoing(AppDestination.Stopwatch, label("stopwatch"))
                    .setUsesChronometer(true)
                    .setShowWhen(true)
                    .setWhen(startedAt - stopwatch.elapsedMillis)
                    .addAction(0, label("pause"), action(TimerReceiver.STOPWATCH_TOGGLE))
                    .addAction(0, label("lap"), action(TimerReceiver.STOPWATCH_LAP)),
            )
        } else {
            manager.cancel(ID_STOPWATCH)
        }
    }

    private fun countdown(destination: AppDestination, title: String, timer: TimerState): NotificationCompat.Builder {
        val dueAt = timer.dueAtMillis
        val builder = ongoing(destination, title)
        return if (dueAt == null) {
            builder.setShowWhen(false)
                .setContentText(formatDuration(timer.remainingMillis, showHours = timer.remainingMillis >= HOUR))
        } else {
            // The system counts this down, so the app doesn't have to stay awake for it.
            builder.setUsesChronometer(true).setChronometerCountDown(true).setShowWhen(true).setWhen(dueAt)
        }
    }

    private fun ongoing(destination: AppDestination, title: String) = base(CHANNEL_RUNNING, destination)
        .setContentTitle(title)
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .setSilent(true)
        .setCategory(NotificationCompat.CATEGORY_STOPWATCH)

    private fun base(channel: String, destination: AppDestination) = NotificationCompat.Builder(context, channel)
        .setSmallIcon(R.drawable.ic_flip_card)
        .setColor(ContextCompat.getColor(context, R.color.notification_accent))
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        .setContentIntent(
            PendingIntent.getActivity(
                context,
                destination.ordinal,
                MainActivity.intent(context, destination),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            ),
        )

    private fun notify(id: Int, builder: NotificationCompat.Builder) {
        if (canNotify()) {
            @Suppress("MissingPermission") // canNotify() checks it.
            manager.notify(id, builder.build())
        }
    }

    private fun canNotify(): Boolean = manager.areNotificationsEnabled() &&
        (
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            )

    private fun setAlarm(kind: TimerKind, dueAt: Long?) {
        val alarms = context.getSystemService(AlarmManager::class.java)
        val intent = action(if (kind == TimerKind.TIMER) TimerReceiver.TIMER_DUE else TimerReceiver.FOCUS_DUE)
        when {
            dueAt == null -> alarms.cancel(intent)
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms() ->
                alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, dueAt, intent)
            else -> alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, dueAt, intent)
        }
    }

    private fun action(name: String): PendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        Intent(context, TimerReceiver::class.java).setAction(name),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    /** Also renames them when the language changes. */
    private fun createChannels() {
        val running = NotificationChannel(CHANNEL_RUNNING, label("channel_running"), NotificationManager.IMPORTANCE_LOW)
        val finished = NotificationChannel(CHANNEL_FINISHED, label("time_up"), NotificationManager.IMPORTANCE_HIGH).apply {
            setSound(
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            enableVibration(true)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannels(listOf(running, finished))
    }

    private fun phase(mode: PomodoroMode): String = label(
        when (mode) {
            PomodoroMode.FOCUS -> "focus"
            PomodoroMode.SHORT_BREAK -> "short_break"
            PomodoroMode.LONG_BREAK -> "long_break"
        },
    )

    private fun label(key: String): String = labelFor(language, key)

    /** Running, or paused part of the way. */
    private val TimerState.isActive: Boolean
        get() = isRunning || (!isComplete && remainingMillis < durationMillis)

    private companion object {
        const val HOUR = 3_600_000L
    }
}
