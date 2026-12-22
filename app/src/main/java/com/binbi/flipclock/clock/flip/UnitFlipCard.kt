package com.binbi.flipclock.clock.flip

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import com.binbi.flipclock.ui.theme.ClockTheme

/** The card's proportions, as shares of its height. The web version uses the same ones. */
object FlipCardShape {
    /** Room for one digit. Two of them make a square. */
    const val SLOT = 0.5f
    const val CORNER = 0.143f
    const val SEAM = 0.03f
    const val FONT_SIZE = 0.985f

    /** How much closer to each other than their slots neighbouring digits stand. */
    const val DIGIT_SHIFT = 0.0625f

    /** A lone digit gets a square card too. */
    fun slots(digitCount: Int): Int = digitCount.coerceAtLeast(2)
}

/**
 * One time unit (hour, minute, or second) rendered as a *single* rounded card: its digits sit
 * flush so they read as one continuous face, with one seam cut straight across the whole card.
 * Each digit still flips independently inside it.
 */
@Composable
fun UnitFlipCard(
    digits: List<Int>,
    theme: ClockTheme,
    height: Dp,
    modifier: Modifier = Modifier,
) {
    val fontSize = with(LocalDensity.current) { (height * FlipCardShape.FONT_SIZE).toSp() }
    val slotWidth = height * FlipCardShape.SLOT * (FlipCardShape.slots(digits.size).toFloat() / digits.size)
    Box(modifier.clip(RoundedCornerShape(height * FlipCardShape.CORNER)), contentAlignment = Alignment.Center) {
        // The Row alone determines the card's size (sum of its glyph widths).
        Row {
            digits.forEachIndexed { index, digit ->
                FlipGlyph(
                    digit = digit,
                    theme = theme,
                    width = slotWidth,
                    height = height,
                    fontSize = fontSize,
                    shift = height * (FlipCardShape.DIGIT_SHIFT * ((digits.size - 1) / 2f - index)),
                )
            }
        }
        // matchParentSize doesn't grow the card, so the seam spans exactly the unit's width.
        Box(Modifier.matchParentSize(), contentAlignment = Alignment.Center) {
            Box(Modifier.fillMaxWidth().height(height * FlipCardShape.SEAM).background(theme.background))
        }
    }
}
