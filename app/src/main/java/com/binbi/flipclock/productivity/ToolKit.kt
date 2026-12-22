package com.binbi.flipclock.productivity

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.binbi.flipclock.ui.theme.ClockTheme
import kotlin.math.abs
import kotlin.math.roundToInt

// Shared building blocks of the timer, stopwatch, countdown and focus screens: flip cards as the
// hero, a ruler with a red hand below them, and Material 3 for the rest.

/** The room a tool is laid out in, without the bars around it. */
@Immutable
data class ToolSize(val width: Dp, val height: Dp) {
    /** A phone on its side. */
    val isShort: Boolean get() = height < 480.dp
    /** Height is scarce and width is not, so the buttons go beside the cards. */
    val isSideBySide: Boolean get() = isShort && width >= 520.dp
    val isWide: Boolean get() = width >= 680.dp || isSideBySide
}

/** Centres its content, and scrolls when it doesn't fit. */
@Composable
fun ToolSurface(
    modifier: Modifier = Modifier,
    bottomSpace: Dp = 24.dp,
    content: @Composable ColumnScope.(ToolSize) -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val size = ToolSize(maxWidth, maxHeight)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = if (size.isShort) 8.dp else bottomSpace),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                if (size.isShort) 8.dp else if (size.height < 560.dp) 16.dp else 32.dp,
                Alignment.CenterVertically,
            ),
        ) {
            content(size)
        }
    }
}

/** The cards with the buttons below them, or beside them on a phone's side. [end] is for the latter only. */
@Composable
fun ToolBody(
    size: ToolSize,
    stage: @Composable () -> Unit,
    controls: @Composable () -> Unit,
    header: @Composable () -> Unit = {},
    end: @Composable () -> Unit = {},
) {
    if (size.isSideBySide) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (size.width < 640.dp) 20.dp else 36.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f, fill = false),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                header()
                stage()
            }
            controls()
            end()
        }
    } else {
        header()
        stage()
        controls()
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
    modifier: Modifier = Modifier,
    labels: List<RulerLabel> = emptyList(),
    notches: List<Float> = emptyList(),
    input: RulerInput? = null,
) {
    val measurer = rememberTextMeasurer()
    val view = LocalView.current
    val colors = MaterialTheme.colorScheme
    val labelStyle = MaterialTheme.typography.labelLarge.copy(color = colors.onSurfaceVariant)
    val current by rememberUpdatedState(input)
    val inset = 12.dp

    val hand = remember { Animatable(value.coerceIn(0f, 1f)) }
    LaunchedEffect(value, input != null) {
        val target = value.coerceIn(0f, 1f)
        // Time flows evenly; anything else (a tap, a reset, the start of a new minute) springs.
        if (input == null && abs(target - hand.value) < 0.03f) {
            hand.animateTo(target, tween(durationMillis = 260, easing = LinearEasing))
        } else {
            hand.animateTo(target, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow))
        }
    }
    var isDragging by remember { mutableStateOf(false) }
    val knobRadius by animateDpAsState(
        targetValue = if (input == null) 0.dp else if (isDragging) 11.dp else 7.dp,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
        label = "knob",
    )

    fun moveTo(x: Float, width: Float, insetPx: Float) {
        val ruler = current ?: return
        val next = rulerValueAt((x - insetPx) / (width - 2 * insetPx), ruler.step, ruler.min)
        if (next != ruler.value) {
            view.performTick()
            ruler.onChange(next)
        }
    }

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
                detectTapGestures { offset -> moveTo(offset.x, size.width.toFloat(), inset.toPx()) }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = { isDragging = false },
                    onDragCancel = { isDragging = false },
                ) { change, _ ->
                    change.consume()
                    moveTo(change.position.x, size.width.toFloat(), inset.toPx())
                }
            }
    }

    Canvas(modifier.fillMaxWidth().height(78.dp).then(interaction)) {
        val at = hand.value
        val left = inset.toPx()
        val span = size.width - 2 * left
        val top = 18.dp.toPx()
        val tickWidth = 1.5.dp.toPx()

        for (i in 0..TICKS) {
            val fraction = i / TICKS.toFloat()
            drawRect(
                color = colors.onSurface,
                alpha = if (fraction <= at + 1e-3f) 0.85f else 0.22f,
                topLeft = Offset(left + span * fraction - tickWidth / 2, top),
                size = Size(tickWidth, (if (i % 5 == 0) 19.dp else 11.dp).toPx()),
            )
        }
        notches.forEach {
            drawCircle(colors.tertiary, radius = 2.5.dp.toPx(), center = Offset(left + span * it, top - 7.dp.toPx()))
        }

        val x = left + span * at
        drawRoundRect(
            color = colors.tertiary,
            topLeft = Offset(x - 1.5.dp.toPx(), top - 6.dp.toPx()),
            size = Size(3.dp.toPx(), 32.dp.toPx()),
            cornerRadius = CornerRadius(1.5.dp.toPx()),
        )
        drawCircle(colors.tertiary, radius = knobRadius.toPx(), center = Offset(x, top + 25.dp.toPx()))

        labels.forEach { label ->
            val text = measurer.measure(label.text, labelStyle)
            // Long labels at the ends may not stick out past the cards.
            val textX = (left + span * label.at - text.size.width / 2f)
                .coerceIn(0f, (size.width - text.size.width).coerceAtLeast(0f))
            drawText(text, topLeft = Offset(textX, top + 38.dp.toPx()))
        }
    }
}

@Immutable
data class SideAction(
    val icon: ImageVector,
    val label: String,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

/**
 * The main button, with a smaller one on either side. The main button is round at rest and turns
 * into a rounded square while something is running.
 */
@Composable
fun Controls(
    icon: ImageVector,
    label: String,
    isRunning: Boolean,
    size: ToolSize,
    onClick: () -> Unit,
    enabled: Boolean = true,
    left: SideAction? = null,
    right: SideAction? = null,
) {
    val view = LocalView.current
    val buttonSize = if (size.isShort) 72.dp else 96.dp
    val interactions = remember { MutableInteractionSource() }
    val isPressed by interactions.collectIsPressedAsState()
    val corner by animateFloatAsState(
        targetValue = if (isPressed) 0.2f else if (isRunning) 0.3f else 0.5f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "corner",
    )

    val buttons = @Composable {
        SideButton(left)
        FilledIconButton(
            onClick = {
                view.performConfirm()
                onClick()
            },
            modifier = Modifier.size(buttonSize),
            enabled = enabled,
            shape = RoundedCornerShape((corner * 100).coerceIn(0f, 50f).roundToInt()),
            interactionSource = interactions,
        ) {
            AnimatedContent(
                targetState = icon to label,
                transitionSpec = {
                    (fadeIn(tween(160)) + scaleIn(initialScale = 0.5f)) togetherWith
                        (fadeOut(tween(100)) + scaleOut(targetScale = 0.5f))
                },
                label = "icon",
            ) { (image, description) ->
                Icon(image, contentDescription = description, modifier = Modifier.size(buttonSize * 0.42f))
            }
        }
        SideButton(right)
    }
    val gap = Arrangement.spacedBy(if (size.isShort) 16.dp else 28.dp)
    if (size.isSideBySide) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = gap) { buttons() }
    } else {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = gap) { buttons() }
    }
}

/** Keeps its room when there is no action, so the main button stays in the middle. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SideButton(action: SideAction?) {
    val scale by animateFloatAsState(
        targetValue = if (action == null) 0f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow),
        label = "side button",
    )
    // What was there last, so it can shrink away.
    var shown by remember { mutableStateOf(action) }
    if (action != null) shown = action

    Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
        val side = shown
        if (side != null && scale > 0.01f) {
            TooltipBox(
                positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                tooltip = { PlainTooltip { Text(side.label) } },
                state = rememberTooltipState(),
            ) {
                FilledTonalIconButton(
                    onClick = side.onClick,
                    enabled = side.enabled && action != null,
                    modifier = Modifier
                        .size(56.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        },
                ) {
                    Icon(side.icon, contentDescription = side.label)
                }
            }
        }
    }
}

/** A light tick, like a click wheel. */
fun View.performTick() {
    performHapticFeedback(
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        },
    )
}

private fun View.performConfirm() {
    performHapticFeedback(
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.VIRTUAL_KEY
        },
    )
}
