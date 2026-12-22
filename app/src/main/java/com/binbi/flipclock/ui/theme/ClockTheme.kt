package com.binbi.flipclock.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * A complete visual palette for the flip clock. Every color the clock draws comes from here,
 * so a theme is a single value that can be swapped at runtime. Cards are flat; the seam across
 * them is a gap that shows the [background].
 */
@Immutable
data class ClockTheme(
    val id: String,
    val displayName: String,
    val background: Color,
    val card: Color,
    val digit: Color,
    val date: Color,
    val signature: Color,
    /** Used for the AM/PM indicator and the settings affordance. */
    val accent: Color,
    /** Around a preview of the theme, where the backdrop may be the same colour. */
    val outline: Color,
)
