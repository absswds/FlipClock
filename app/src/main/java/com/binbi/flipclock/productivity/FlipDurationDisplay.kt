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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.binbi.flipclock.clock.flip.UnitFlipCard
import com.binbi.flipclock.ui.theme.ClockTheme

sealed interface FlipTextPart {
    data class Digits(val digits: List<Int>) : FlipTextPart
    data class Separator(val text: String) : FlipTextPart
}

data class FlipDurationLayout(
    val glyphWidth: Float,
    val cardHeight: Float,
    val fontSize: Float,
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

private const val CARD_ASPECT = 1.78f
private const val SEPARATOR_WEIGHT = 0.38f

/** Width / height of a whole row of cards, so its box can be sized to fit without gaps. */
fun flipAspectRatio(text: String): Float {
    val glyphs = splitFlipText(text).sumOf { part ->
        when (part) {
            is FlipTextPart.Digits -> part.digits.size.toDouble()
            is FlipTextPart.Separator -> SEPARATOR_WEIGHT.toDouble()
        }
    }
    return glyphs.toFloat() / CARD_ASPECT
}

/**
 * Sizes the cards to fit the box. A separator is wide enough for the colon plus a gap on both
 * sides, so it never slides under a card.
 */
fun calculateFlipDurationLayout(
    digitCount: Int,
    separatorCount: Int,
    maxWidth: Float,
    maxHeight: Float,
): FlipDurationLayout {
    val weightedGlyphs = digitCount.coerceAtLeast(1) + separatorCount * SEPARATOR_WEIGHT
    val glyphWidth = minOf(maxWidth / weightedGlyphs, maxHeight / CARD_ASPECT)

    return FlipDurationLayout(
        glyphWidth = glyphWidth,
        cardHeight = glyphWidth * CARD_ASPECT,
        fontSize = glyphWidth * 1.52f,
        separatorWidth = glyphWidth * SEPARATOR_WEIGHT,
        dotSize = glyphWidth * 0.13f,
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
    val digitCount = parts.sumOf { if (it is FlipTextPart.Digits) it.digits.size else 0 }
    val separatorCount = parts.count { it is FlipTextPart.Separator }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        contentAlignment = Alignment.Center,
    ) {
        val layout = calculateFlipDurationLayout(
            digitCount = digitCount,
            separatorCount = separatorCount,
            maxWidth = maxWidth.value,
            maxHeight = maxHeight.value,
        )
        val fontSize = with(LocalDensity.current) { layout.fontSize.dp.toSp() }

        Row(verticalAlignment = Alignment.CenterVertically) {
            parts.forEachIndexed { index, part ->
                when (part) {
                    is FlipTextPart.Digits -> UnitFlipCard(
                        digits = part.digits,
                        theme = theme,
                        glyphWidth = layout.glyphWidth.dp,
                        cardHeight = layout.cardHeight.dp,
                        fontSize = fontSize,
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
