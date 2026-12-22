package com.binbi.flipclock

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WatchLater
import androidx.compose.ui.graphics.vector.ImageVector

/** [key] names the label. The shortcuts in res/xml/shortcuts.xml use the names of the entries. */
enum class AppDestination(val key: String, val icon: ImageVector, val selectedIcon: ImageVector) {
    Clock("clock", Icons.Outlined.Schedule, Icons.Rounded.WatchLater),
    Timer("timer", Icons.Outlined.HourglassEmpty, Icons.Rounded.HourglassBottom),
    Stopwatch("stopwatch", Icons.Outlined.Timer, Icons.Rounded.Timer),
    Countdown("countdown", Icons.Outlined.Event, Icons.Rounded.Event),
    Pomodoro("focus", Icons.Outlined.SelfImprovement, Icons.Rounded.SelfImprovement),
    Settings("settings", Icons.Outlined.Settings, Icons.Rounded.Settings);

    companion object {
        /** Settings opens on top of these. */
        val tabs: List<AppDestination> = entries - Settings
    }
}
