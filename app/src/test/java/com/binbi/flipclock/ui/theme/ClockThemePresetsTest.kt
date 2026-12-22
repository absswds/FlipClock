package com.binbi.flipclock.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ClockThemePresetsTest {

    @Test
    fun paperDesk_isDefaultFallback() {
        val theme = ClockThemePresets.byId("unknown")

        assertEquals("paper_desk", theme.id)
        assertEquals(Color(0xFFF4ECDF), theme.background)
    }

    @Test
    fun cardsStandOutFromTheBackground() {
        ClockThemePresets.all.forEach { assertNotEquals(it.id, it.background, it.card) }
    }
}
