package com.binbi.flipclock.productivity

import org.junit.Assert.assertEquals
import org.junit.Test

class FlipDisplayPartsTest {

    @Test
    fun splitsDurationIntoDigitGroupsAndSeparators() {
        val parts = splitFlipText("01:05:30")

        assertEquals(
            listOf(
                FlipTextPart.Digits(listOf(0, 1)),
                FlipTextPart.Separator(":"),
                FlipTextPart.Digits(listOf(0, 5)),
                FlipTextPart.Separator(":"),
                FlipTextPart.Digits(listOf(3, 0)),
            ),
            parts,
        )
    }

    @Test
    fun groupsLargeDayCountsAsOneFlipNumber() {
        val parts = splitFlipText("128")

        assertEquals(listOf(FlipTextPart.Digits(listOf(1, 2, 8))), parts)
    }

    @Test
    fun oneAndTwoDigitCardsAreSquare() {
        assertEquals(1f, flipAspectRatio("5"), 0.001f)
        assertEquals(1f, flipAspectRatio("25"), 0.001f)
        assertEquals(1.5f, flipAspectRatio("128"), 0.001f)
    }

    @Test
    fun cardsNeverOutgrowTheirBox() {
        assertEquals(90f, calculateFlipDurationLayout(splitFlipText("25"), maxWidth = 300f, maxHeight = 90f).cardHeight, 0.001f)
        assertEquals(80f, calculateFlipDurationLayout(splitFlipText("25"), maxWidth = 80f, maxHeight = 90f).cardHeight, 0.001f)
    }

    @Test
    fun stageShapedLikeItsCardsLeavesNoGaps() {
        val width = 400f
        val height = width / flipAspectRatio("01:05:30")
        val layout = calculateFlipDurationLayout(splitFlipText("01:05:30"), maxWidth = width, maxHeight = height)

        assertEquals(height, layout.cardHeight, 0.01f)
        assertEquals(width, 3 * layout.cardHeight + 2 * layout.separatorWidth, 0.01f)
    }

    @Test
    fun formatsSubHourDurationWithoutHourColumnWhenRequested() {
        assertEquals("05:00", formatDuration(5 * 60_000L, showHours = false))
    }
}
