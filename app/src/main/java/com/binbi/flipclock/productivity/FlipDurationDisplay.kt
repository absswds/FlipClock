package com.binbi.flipclock.productivity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.binbi.flipclock.clock.flip.FlipCardShape
import com.binbi.flipclock.clock.flip.UnitFlipCard
import com.binbi.flipclock.ui.theme.ClockTheme

sealed interface FlipTextPart {
    data class Digits(val digits: List<Int>) : FlipTextPart
    data class Separator(val text: String) : FlipTextPart
}

data class FlipDurationLayout(
    val cardHeight: Float,
    val separatorWidth: Float,
    val dotSize: Float,
)

fun splitFlipText(text: String): List<FlipTextPart> {
    if (text.isEmpty()) return emptyList()

    val parts = mutableListOf<FlipTextPart>()
    var index = 0
    while (index < text.length) {
        val start = index
        val digitRun = text[index].isDigit()
        while (index < text.length && text[index].isDigit() == digitRun) {
            index++
        }
        val chunk = text.substring(start, index)
        parts += if (digitRun) {
            FlipTextPart.Digits(chunk.map { it.digitToInt() })
        } else {
            FlipTextPart.Separator(chunk)
        }
    }
    return parts
}

/** Shares of the card height. */
private const val SEPARATOR_WIDTH = 0.2f
private const val DOT_SIZE = 0.07f

/** Width / height of a whole row of cards, so its box can be sized to fit without gaps. */
fun flipAspectRatio(text: String): Float = flipAspectRatio(splitFlipText(text))

private fun flipAspectRatio(parts: List<FlipTextPart>): Float = parts.fold(0f) { sum, part ->
    sum + when (part) {
        is FlipTextPart.Digits -> FlipCardShape.slots(part.digits.size) * FlipCardShape.SLOT
        is FlipTextPart.Separator -> SEPARATOR_WIDTH
    }
}

/**
 * Sizes the cards to fit the box. A separator is wide enough for the colon plus a gap on both
 * sides, so it never slides under a card.
 */
fun calculateFlipDurationLayout(parts: List<FlipTextPart>, maxWidth: Float, maxHeight: Float): FlipDurationLayout {
    val cardHeight = if (parts.isEmpty()) 0f else minOf(maxWidth / flipAspectRatio(parts), maxHeight)
    return FlipDurationLayout(
        cardHeight = cardHeight,
        separatorWidth = cardHeight * SEPARATOR_WIDTH,
        dotSize = cardHeight * DOT_SIZE,
    )
}

/** [cardModifier] gets the index of each group of digits, e.g. to make it adjustable. */
@Composable
fun FlipDurationDisplay(
    text: String,
    theme: ClockTheme,
    height: Dp,
    modifier: Modifier = Modifier,
    cardModifier: (Int) -> Modifier = { Modifier },
) {
    val parts = remember(text) { splitFlipText(text) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        contentAlignment = Alignment.Center,
    ) {
        val layout = calculateFlipDurationLayout(
            parts = parts,
            maxWidth = maxWidth.value,
            maxHeight = maxHeight.value,
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            parts.forEachIndexed { index, part ->
                when (part) {
                    is FlipTextPart.Digits -> UnitFlipCard(
                        digits = part.digits,
                        theme = theme,
                        height = layout.cardHeight.dp,
                        modifier = cardModifier(index / 2),
                    )

                    is FlipTextPart.Separator -> Column(
                        modifier = Modifier.width(layout.separatorWidth.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy((layout.cardHeight * 0.13f).dp),
                    ) {
                        repeat(2) {
                            Box(Modifier.size(layout.dotSize.dp).background(theme.digit, CircleShape))
                        }
                    }
                }
            }
        }
    }
}
