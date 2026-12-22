package com.binbi.flipclock.clock

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The full standby screen: the flip clock with the date above its first card and the signature
 * below, all on the theme's backdrop. [burnInOffset] nudges the whole content a few
 * dp (anti burn-in). Settings are reached by a **long-press anywhere** (keeping the face clean —
 * no persistent button to collide with the signature).
 *
 * Pure UI: it knows nothing about windows, sensors, or standby — those are wired by the caller.
 */
@Composable
fun ClockScreen(
    state: ClockUiState,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    onTap: () -> Unit = {},
    burnInOffset: Pair<Dp, Dp> = 0.dp to 0.dp,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(state.theme.background)
            .pointerInput(Unit) {
                detectTapGestures(onTap = { onTap() }, onLongPress = { onSettingsClick() })
            },
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                // Not the system bars: they are hidden here, and sliding away must not move the clock.
                .windowInsetsPadding(WindowInsets.displayCutout)
                .offset(x = burnInOffset.first, y = burnInOffset.second)
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            val aspectRatio = flipClockAspectRatio(state.showSeconds)
            val cardHeight = minOf(maxWidth * 0.94f / aspectRatio, maxHeight * 0.6f)
            // In line with the straight part of the cards' edges.
            val inset = cardHeight * 0.1f

            Column(
                modifier = Modifier.width(cardHeight * aspectRatio),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = inset, end = inset, bottom = maxOf(cardHeight * 0.05f, 10.dp)),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    val style = TextStyle(fontSize = state.dateFontSize.sp, letterSpacing = 0.3.sp)
                    OneLineText(state.dateText, style.copy(color = state.theme.date), Modifier.weight(1f).alignByBaseline())
                    state.amPm?.let {
                        val maxSize = with(LocalDensity.current) { (cardHeight * 0.16f).toSp() }
                        Text(
                            text = it,
                            color = state.theme.accent,
                            fontSize = if (style.fontSize > maxSize) maxSize else style.fontSize,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.alignByBaseline(),
                        )
                    }
                }

                FlipClock(state, cardHeight)

                if (state.showSignature && state.signature.isNotBlank()) {
                    Text(
                        text = state.signature,
                        color = state.theme.signature,
                        fontSize = state.signatureFontSize.sp,
                        letterSpacing = 0.3.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = maxOf(cardHeight * 0.1f, 18.dp)),
                    )
                }
            }
        }
    }
}

/** Text that gets smaller rather than wrapping when there is no room for it. */
@Composable
private fun OneLineText(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier) {
        val measurer = rememberTextMeasurer()
        val width = remember(text, style) { measurer.measure(text, style, maxLines = 1, softWrap = false).size.width }
        val scale = minOf(1f, constraints.maxWidth * 0.99f / width.coerceAtLeast(1))
        Text(text, style = style.copy(fontSize = style.fontSize * scale), maxLines = 1, softWrap = false)
    }
}
