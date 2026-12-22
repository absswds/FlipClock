package com.binbi.flipclock.ui.theme

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle

/** Follows the wallpaper colours and the system's dark mode. */
const val DYNAMIC_THEME_ID = "dynamic"

val supportsDynamicTheme: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/** A clock theme with the matching Material colours for everything around the flip cards. */
@Immutable
data class ClockLook(val clock: ClockTheme, val colors: ColorScheme) {
    val isLight: Boolean get() = clock.background.luminance() > 0.5f
}

fun clockLook(context: Context, themeId: String, isDark: Boolean): ClockLook {
    if (themeId == DYNAMIC_THEME_ID && supportsDynamicTheme) return dynamicLook(context, isDark)
    val clock = ClockThemePresets.byId(themeId)
    return ClockLook(
        clock = clock,
        colors = when (clock.id) {
            "classic_black" -> ClassicBlackColors
            "pure_black" -> PureBlackColors
            else -> PaperDeskColors
        },
    )
}

@Composable
fun rememberClockLook(themeId: String): ClockLook {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    return remember(themeId, isDark, context) { clockLook(context, themeId, isDark) }
}

/** Material 3 in the clock's colours. */
@Composable
fun ClockMaterialTheme(look: ClockLook, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = look.colors) {
        // The clock face is not laid out for the line height of Material's default text style.
        CompositionLocalProvider(LocalTextStyle provides TextStyle.Default, content = content)
    }
}

@RequiresApi(Build.VERSION_CODES.S)
private fun dynamicLook(context: Context, isDark: Boolean): ClockLook {
    val colors = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    val digit = colors.onPrimaryContainer
    return ClockLook(
        clock = ClockTheme(
            id = DYNAMIC_THEME_ID,
            displayName = "Material You",
            background = colors.background,
            cardTop = colors.primaryContainer,
            cardBottom = lerp(colors.primaryContainer, if (isDark) Color.Black else digit, 0.08f),
            cardEdge = lerp(colors.primaryContainer, digit, 0.14f),
            cardEdgeShadow = digit.copy(alpha = 0.10f),
            digit = digit,
            hinge = if (isDark) colors.background else digit.copy(alpha = 0.24f),
            hingeShadow = digit.copy(alpha = if (isDark) 0f else 0.12f),
            bevel = Color.White.copy(alpha = if (isDark) 0.10f else 0.6f),
            topHighlight = Color.White.copy(alpha = if (isDark) 0.06f else 0.35f),
            date = colors.onSurfaceVariant,
            signature = colors.onSurfaceVariant,
            accent = colors.primary,
        ),
        colors = colors,
    )
}

// The tertiary colour is the red of a clock's second hand, in every fixed theme.

private val PaperDeskColors = lightColorScheme(
    primary = Color(0xFF7B5A35),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF1D9BB),
    onPrimaryContainer = Color(0xFF2B1A05),
    secondary = Color(0xFF6B5D4E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE6D3BA),
    onSecondaryContainer = Color(0xFF2A1D0E),
    tertiary = Color(0xFFCF3A22),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDAD2),
    onTertiaryContainer = Color(0xFF3E0600),
    background = Color(0xFFF4ECDF),
    onBackground = Color(0xFF2D241B),
    surface = Color(0xFFF4ECDF),
    onSurface = Color(0xFF2D241B),
    surfaceVariant = Color(0xFFE6DAC8),
    onSurfaceVariant = Color(0xFF65594B),
    surfaceTint = Color(0xFF7B5A35),
    surfaceBright = Color(0xFFFBF5EB),
    surfaceDim = Color(0xFFDDD3C3),
    surfaceContainerLowest = Color(0xFFFFFCF6),
    surfaceContainerLow = Color(0xFFFAF4EA),
    surfaceContainer = Color(0xFFECE2D2),
    surfaceContainerHigh = Color(0xFFF8F1E6),
    surfaceContainerHighest = Color(0xFFE2D6C3),
    outline = Color(0xFF8C7C68),
    outlineVariant = Color(0xFFD7C9B6),
    inverseSurface = Color(0xFF37302A),
    inverseOnSurface = Color(0xFFFAF0E4),
    inversePrimary = Color(0xFFEBC08F),
)

private val ClassicBlackColors = darkColorScheme(
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF1A1A1C),
    primaryContainer = Color(0xFF3F3F42),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFFC8C8CE),
    onSecondary = Color(0xFF1A1A1C),
    secondaryContainer = Color(0xFF38383C),
    onSecondaryContainer = Color(0xFFF4F4F5),
    tertiary = Color(0xFFFF5A3C),
    onTertiary = Color(0xFF2E0700),
    tertiaryContainer = Color(0xFF7A1F0C),
    onTertiaryContainer = Color(0xFFFFDAD2),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF4F4F5),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFF4F4F5),
    surfaceVariant = Color(0xFF2A2A2E),
    onSurfaceVariant = Color(0xFFC4C4CA),
    surfaceTint = Color(0xFFFFFFFF),
    surfaceBright = Color(0xFF38383C),
    surfaceDim = Color(0xFF000000),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF131315),
    surfaceContainer = Color(0xFF17171A),
    surfaceContainerHigh = Color(0xFF212125),
    surfaceContainerHighest = Color(0xFF2B2B30),
    outline = Color(0xFF8E8E95),
    outlineVariant = Color(0xFF3A3A3F),
    inverseSurface = Color(0xFFE6E6EA),
    inverseOnSurface = Color(0xFF1A1A1C),
    inversePrimary = Color(0xFF3F3F42),
)

/** Dimmer all over, for a dark room. */
private val PureBlackColors = ClassicBlackColors.copy(
    primary = Color(0xFFC9C9D0),
    primaryContainer = Color(0xFF26262A),
    onPrimaryContainer = Color(0xFFDADAE0),
    secondaryContainer = Color(0xFF26262A),
    onSecondaryContainer = Color(0xFFDADAE0),
    tertiary = Color(0xFFC2452F),
    onBackground = Color(0xFFDADAE0),
    onSurface = Color(0xFFDADAE0),
    onSurfaceVariant = Color(0xFF94949C),
    surfaceContainerLow = Color(0xFF0C0C0E),
    surfaceContainer = Color(0xFF101012),
    surfaceContainerHigh = Color(0xFF18181B),
    surfaceContainerHighest = Color(0xFF222226),
    outline = Color(0xFF6E6E76),
    outlineVariant = Color(0xFF2A2A2E),
)
