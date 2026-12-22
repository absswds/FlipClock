package com.binbi.flipclock.clock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.binbi.flipclock.clock.flip.UnitFlipCard

/** Space between two cards, as a share of their height. */
private const val CARD_GAP = 0.083f

/** Width / height of the clock. It stays the same from 9 to 10 o'clock, as every card is a square. */
fun flipClockAspectRatio(showSeconds: Boolean): Float = if (showSeconds) 3 + 2 * CARD_GAP else 2 + CARD_GAP

/** One flip card each for the hour, the minute and maybe the second. */
@Composable
fun FlipClock(state: ClockUiState, cardHeight: Dp, modifier: Modifier = Modifier) {
    // Times read left to right in every language.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(modifier, horizontalArrangement = Arrangement.spacedBy(cardHeight * CARD_GAP)) {
            UnitFlipCard(state.hourDigits, state.theme, cardHeight)
            UnitFlipCard(state.minuteDigits, state.theme, cardHeight)
            if (state.showSeconds) UnitFlipCard(state.secondDigits, state.theme, cardHeight)
        }
    }
}
