package com.binbi.flipclock.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ClockThemePresetsTest {

    @Test
    fun classicBlack_isDefaultFallback() {
        val theme = ClockThemePresets.byId("unknown")

        assertEquals("classic_black", theme.id)
        assertEquals(Color(0xFF000000), theme.background)
    }

    @Test
    fun cardsStandOutFromTheBackground() {
        ClockThemePresets.all.forEach { assertNotEquals(it.id, it.background, it.card) }
    }
}
