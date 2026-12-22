package com.binbi.flipclock.productivity

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.binbi.flipclock.ui.theme.ClockTheme
import kotlin.math.roundToInt

// Shared building blocks of the timer, stopwatch, countdown, focus and settings screens.
// Same design as web/src/components/ToolKit.tsx: one hero per screen, one red mark, no outlined boxes.

/** Colours for everything around the flip cards. */
@Immutable
data class ToolColors(
    val isLight: Boolean,
    val background: Color,
    /** The digits' colour, also used for main buttons and selected options. */
    val ink: Color,
    val text: Color,
    val textSoft: Color,
    val panel: Color,
    /** A faint fill, and a slightly stronger hairline. */
    val quiet: Color,
    val line: Color,
    /** The red of a clock's second hand. */
    val mark: Color,
)

fun toolColors(theme: ClockTheme): ToolColors {
    val isLight = theme.background.luminance() > 0.5f
    return ToolColors(
        isLight = isLight,
        background = theme.background,
        ink = theme.digit,
        text = if (isLight) Color(0xFF2D241B) else Color(0xFFF4F4F5),
        textSoft = theme.date,
        panel = if (isLight) theme.cardTop else Color(0xFF17171A),
        quiet = theme.digit.copy(alpha = 0.07f),
        line = theme.digit.copy(alpha = 0.12f),
        mark = when {
            isLight -> Color(0xFFCF3A22)
            // Dimmer on the night theme, which is meant for a dark room.
            theme.id == "pure_black" -> Color(0xFFC2452F)
            else -> Color(0xFFFF5A3C)
        },
    )
}

/** Gives dialogs, text fields and sliders the clock theme's colours. */
@Composable
fun ToolTheme(colors: ToolColors, content: @Composable () -> Unit) {
    val base = if (colors.isLight) lightColorScheme() else darkColorScheme()
    // MaterialTheme would also change the default text style, which the flip cards rely on.
    val textStyle = LocalTextStyle.current
    val quietPanel = colors.quiet.compositeOver(colors.panel)
    MaterialTheme(
        colorScheme = base.copy(
            primary = colors.ink,
            onPrimary = colors.background,
            primaryContainer = colors.ink,
            onPrimaryContainer = colors.background,
            secondaryContainer = colors.ink,
            onSecondaryContainer = colors.background,
            background = colors.background,
            onBackground = colors.text,
            surface = colors.panel,
            onSurface = colors.text,
            onSurfaceVariant = colors.textSoft,
            surfaceVariant = quietPanel,
            surfaceContainer = colors.panel,
            surfaceContainerHigh = colors.panel,
            surfaceContainerHighest = quietPanel,
            outline = colors.textSoft,
            outlineVariant = colors.line,
            error = colors.mark,
        ),
    ) {
        CompositionLocalProvider(LocalTextStyle provides textStyle, content = content)
    }
}

/** Space the screens leave free for the floating mode bar. */
val ModeBarSpace = 84.dp

/** The size of the screen a tool is laid out in. */
@Immutable
data class ToolSize(val width: Dp, val height: Dp) {
    /** A phone on its side. */
    val isShort: Boolean get() = height < 500.dp
    val isWide: Boolean get() = width >= 720.dp || (isShort && width >= 600.dp)
}

/** Centres its content, and scrolls when it doesn't fit. */
@Composable
fun ToolSurface(
    theme: ClockTheme,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.(ToolSize, ToolColors) -> Unit,
) {
    val colors = remember(theme) { toolColors(theme) }
    ToolTheme(colors) {
        BoxWithConstraints(
            modifier
                .fillMaxSize()
                .background(theme.background)
                .systemBarsPadding(),
        ) {
            val size = ToolSize(maxWidth, maxHeight)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(horizontal = 20.dp)
                    .padding(
                        top = if (size.isShort) 8.dp else 24.dp,
                        bottom = if (size.isShort) 64.dp else ModeBarSpace,
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    if (size.isShort) 8.dp else 32.dp,
                    Alignment.CenterVertically,
                ),
            ) {
                content(size, colors)
            }
        }
    }
}

/** Flip cards in a box of exactly their shape. [below] shares the cards' edges. */
@Composable
fun FlipStage(
    text: String,
    theme: ClockTheme,
    stageHeight: Dp,
    modifier: Modifier = Modifier,
    cardModifier: (Int) -> Modifier = { Modifier },
    below: @Composable ColumnScope.() -> Unit = {},
) {
    // Times read left to right in every language.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(modifier) {
            val ratio = flipAspectRatio(text)
            val width = minOf(maxWidth, stageHeight * ratio, 1000.dp)
            Column(Modifier.width(width)) {
                FlipDurationDisplay(text, theme, height = width / ratio, cardModifier = cardModifier)
                below()
            }
        }
    }
}

private const val TICKS = 60

@Immutable
data class RulerLabel(val at: Float, val text: String)

/** Makes the ruler's hand draggable over 0..60. */
data class RulerInput(
    val label: String,
    val value: Int,
    val step: Int,
    val min: Int,
    val onChange: (Int) -> Unit,
)

/** The value under a touch: [fraction] of the way along a scale of 0..60. */
fun rulerValueAt(fraction: Float, step: Int, min: Int): Int =
    ((fraction.coerceIn(0f, 1f) * TICKS / step).roundToInt() * step).coerceIn(min, TICKS)

/** The scale of a kitchen timer, laid flat: sixty ticks and a red hand. */
@Composable
fun TickRuler(
    value: Float,
    colors: ToolColors,
    modifier: Modifier = Modifier,
    labels: List<RulerLabel> = emptyList(),
    notches: List<Float> = emptyList(),
    input: RulerInput? = null,
) {
    val measurer = rememberTextMeasurer()
    val at = value.coerceIn(0f, 1f)
    val current by rememberUpdatedState(input)
    val inset = 12.dp

    val interaction = if (input == null) {
        Modifier
    } else {
        Modifier
            .semantics {
                contentDescription = input.label
                progressBarRangeInfo = ProgressBarRangeInfo(input.value.toFloat(), 0f..TICKS.toFloat())
                setProgress { target ->
                    input.onChange(rulerValueAt(target / TICKS, input.step, input.min))
                    true
                }
            }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    current?.moveTo(offset.x, size.width.toFloat(), inset.toPx())
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    current?.moveTo(change.position.x, size.width.toFloat(), inset.toPx())
                }
            }
    }

    Canvas(modifier.fillMaxWidth().height(72.dp).then(interaction)) {
        val left = inset.toPx()
        val span = size.width - 2 * left
        val top = 12.dp.toPx()
        val tickWidth = 1.5.dp.toPx()

        for (i in 0..TICKS) {
            val fraction = i / TICKS.toFloat()
            drawRect(
                color = colors.ink,
                alpha = if (fraction <= at + 1e-4f) 0.85f else 0.22f,
                topLeft = Offset(left + span * fraction - tickWidth / 2, top),
                size = Size(tickWidth, (if (i % 5 == 0) 19.dp else 11.dp).toPx()),
            )
        }
        notches.forEach {
            drawCircle(colors.mark, radius = 2.5.dp.toPx(), center = Offset(left + span * it, top - 7.dp.toPx()))
        }

        val hand = left + span * at
        drawRoundRect(
            color = colors.mark,
            topLeft = Offset(hand - 1.5.dp.toPx(), top - 6.dp.toPx()),
            size = Size(3.dp.toPx(), 32.dp.toPx()),
            cornerRadius = CornerRadius(1.5.dp.toPx()),
        )
        if (input != null) {
            drawCircle(colors.mark, radius = 6.5.dp.toPx(), center = Offset(hand, top + 25.dp.toPx()))
        }

        labels.forEach { label ->
            val text = measurer.measure(label.text, TextStyle(color = colors.textSoft, fontSize = 13.sp))
            // Long labels at the ends may not stick out past the cards.
            val x = (left + span * label.at - text.size.width / 2f)
                .coerceIn(0f, (size.width - text.size.width).coerceAtLeast(0f))
            drawText(text, topLeft = Offset(x, top + 38.dp.toPx()))
        }
    }
}

private fun RulerInput.moveTo(x: Float, width: Float, inset: Float) {
    val next = rulerValueAt((x - inset) / (width - 2 * inset), step, min)
    if (next != value) onChange(next)
}

@Immutable
data class SideAction(val label: String, val enabled: Boolean = true, val onClick: () -> Unit)

/** One round button in the middle, quiet words on either side. */
@Composable
fun Controls(
    icon: ImageVector,
    label: String,
    colors: ToolColors,
    size: ToolSize,
    onClick: () -> Unit,
    enabled: Boolean = true,
    left: SideAction? = null,
    right: SideAction? = null,
) {
    Row(
        modifier = Modifier.widthIn(max = 400.dp).fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SideButton(left, colors, Modifier.weight(1f))
        Box(
            modifier = Modifier
                .alpha(if (enabled) 1f else 0.3f)
                .size(if (size.isShort) 56.dp else 76.dp)
                .clip(CircleShape)
                .background(colors.ink)
                .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = colors.background, modifier = Modifier.size(34.dp))
        }
        SideButton(right, colors, Modifier.weight(1f))
    }
}

@Composable
private fun SideButton(action: SideAction?, colors: ToolColors, modifier: Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        if (action != null) {
            WordButton(action.label, colors.textSoft, enabled = action.enabled, onClick = action.onClick)
        }
    }
}

/** A button that is just a word. */
@Composable
fun WordButton(label: String, color: Color, enabled: Boolean = true, onClick: () -> Unit) {
    PillButton(Modifier.alpha(if (enabled) 1f else 0.3f), Color.Transparent, enabled, onClick) {
        Text(
            label,
            color = color,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** A filled button with a word, for the few places that need one. */
@Composable
fun FilledButton(label: String, colors: ToolColors, enabled: Boolean = true, onClick: () -> Unit) {
    PillButton(Modifier.alpha(if (enabled) 1f else 0.3f), colors.ink, enabled, onClick) {
        Text(label, color = colors.background, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun PillButton(
    modifier: Modifier,
    background: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(background)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
        content = content,
    )
}
