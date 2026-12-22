package com.binbi.flipclock.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.res.Configuration
import android.widget.RemoteViews
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import com.binbi.flipclock.AppDestination
import com.binbi.flipclock.FlipClockApplication
import com.binbi.flipclock.MainActivity
import com.binbi.flipclock.R
import com.binbi.flipclock.core.settings.AppLanguage
import com.binbi.flipclock.core.settings.UserSettings
import com.binbi.flipclock.core.settings.labelFor
import com.binbi.flipclock.core.settings.resolveAppLanguage
import com.binbi.flipclock.core.time.TimeFormat
import com.binbi.flipclock.productivity.CountdownCalculator
import com.binbi.flipclock.productivity.CountdownSelection
import com.binbi.flipclock.productivity.ProductivitySettings
import com.binbi.flipclock.productivity.countdownTitle
import com.binbi.flipclock.productivity.dayUnit
import com.binbi.flipclock.ui.theme.ClockTheme
import com.binbi.flipclock.ui.theme.clockLook
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDateTime

/** Hours and minutes on two flip cards. The system moves the time along. */
class ClockWidget : FlipWidget() {
    override suspend fun build(context: Context): RemoteViews =
        clockWidgetViews(context, FlipClockApplication.from(context).settings.settings.first())
}

/** The days left until the countdown that is chosen in the app. */
class CountdownWidget : FlipWidget() {
    override suspend fun build(context: Context): RemoteViews {
        val app = FlipClockApplication.from(context)
        return countdownWidgetViews(context, app.settings.settings.first(), app.productivity.settings.first(), LocalDateTime.now())
    }
}

abstract class FlipWidget : AppWidgetProvider() {

    protected abstract suspend fun build(context: Context): RemoteViews

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                manager.updateAppWidget(ids, build(context))
            } finally {
                pending.finish()
            }
        }
    }
}

/** Redraws all widgets, after a change in the app. */
suspend fun updateWidgets(context: Context, settings: UserSettings, productivity: ProductivitySettings) {
    val manager = AppWidgetManager.getInstance(context) ?: return
    val clocks = manager.getAppWidgetIds(ComponentName(context, ClockWidget::class.java))
    if (clocks.isNotEmpty()) manager.updateAppWidget(clocks, clockWidgetViews(context, settings))
    val countdowns = manager.getAppWidgetIds(ComponentName(context, CountdownWidget::class.java))
    if (countdowns.isNotEmpty()) {
        manager.updateAppWidget(countdowns, countdownWidgetViews(context, settings, productivity, LocalDateTime.now()))
    }
}

fun canPinWidgets(context: Context): Boolean =
    AppWidgetManager.getInstance(context)?.isRequestPinAppWidgetSupported == true

fun pinWidget(context: Context, widget: Class<out FlipWidget>) {
    AppWidgetManager.getInstance(context)?.requestPinAppWidget(ComponentName(context, widget), null, null)
}

fun clockWidgetViews(context: Context, settings: UserSettings): RemoteViews {
    val theme = widgetTheme(context, settings)
    return RemoteViews(context.packageName, R.layout.widget_clock).apply {
        setOnClickPendingIntent(R.id.root, open(context, AppDestination.Clock))
        colorCard(theme, R.id.hour_top, R.id.hour_bottom, R.id.hour_hinge)
        colorCard(theme, R.id.minute_top, R.id.minute_bottom, R.id.minute_hinge)
        showTime(R.id.hour, if (settings.timeFormat == TimeFormat.H24) "HH" else "h", settings.timezone, theme)
        showTime(R.id.minute, "mm", settings.timezone, theme)
    }
}

fun countdownWidgetViews(
    context: Context,
    settings: UserSettings,
    productivity: ProductivitySettings,
    now: LocalDateTime,
): RemoteViews {
    val theme = widgetTheme(context, settings)
    val language: AppLanguage = resolveAppLanguage(settings.language)
    val target = CountdownSelection.of(productivity, now).selected
    return RemoteViews(context.packageName, R.layout.widget_countdown).apply {
        setOnClickPendingIntent(R.id.root, open(context, AppDestination.Countdown))
        tint(R.id.background, theme.background)
        colorCard(theme, R.id.days_top, R.id.days_bottom, R.id.days_hinge)
        setTextColor(R.id.days, theme.digit.toArgb())
        setTextColor(R.id.title, theme.digit.toArgb())
        setTextColor(R.id.unit, theme.date.toArgb())
        if (target == null) {
            setTextViewText(R.id.title, labelFor(language, "no_target"))
            setTextViewText(R.id.days, "–")
            setTextViewText(R.id.unit, "")
        } else {
            // The same number as in the app, but a bare 0 on the day before would look like it is over.
            val remaining = CountdownCalculator.remaining(now, target.date.atStartOfDay())
            val days = remaining.days
            setTextViewText(R.id.title, countdownTitle(target, language))
            setTextViewText(R.id.days, if (days == 0L && remaining.isFuture) "<1" else days.toString())
            setTextViewText(R.id.unit, dayUnit(days, language))
        }
    }
}

private fun widgetTheme(context: Context, settings: UserSettings): ClockTheme {
    val night = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
    return clockLook(context, settings.themeId, isDark = night == Configuration.UI_MODE_NIGHT_YES).clock
}

private fun RemoteViews.showTime(id: Int, format: String, timezone: String, theme: ClockTheme) {
    // The app has its own choice between 12 and 24 hours, so both are the same.
    setCharSequence(id, "setFormat12Hour", format)
    setCharSequence(id, "setFormat24Hour", format)
    setString(id, "setTimeZone", timezone.takeIf { it != "auto" })
    setTextColor(id, theme.digit.toArgb())
}

private fun RemoteViews.colorCard(theme: ClockTheme, top: Int, bottom: Int, hinge: Int) {
    tint(top, theme.cardTop)
    tint(bottom, theme.cardBottom)
    // Colouring a view this way leaves nothing see-through, so mix it here.
    tint(hinge, theme.hinge.compositeOver(theme.cardBottom))
}

private fun RemoteViews.tint(id: Int, color: Color) = setInt(id, "setColorFilter", color.toArgb())

private fun open(context: Context, destination: AppDestination): PendingIntent = PendingIntent.getActivity(
    context,
    destination.ordinal,
    MainActivity.intent(context, destination),
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
)
