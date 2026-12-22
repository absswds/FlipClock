package com.binbi.flipclock.productivity

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class CountdownSelectionTest {

    private val now = LocalDateTime.of(2026, 12, 22, 9, 0)
    private val exam = CountdownTarget("custom_1", "Exam", LocalDate.of(2026, 12, 23))

    @Test
    fun picksTheNextDateWhenNothingIsChosen() {
        assertEquals("custom_1", CountdownSelection.of(ProductivitySettings(countdownTargets = listOf(exam)), now).selected?.id)
        assertEquals("christmas_2026", CountdownSelection.of(ProductivitySettings(), now).selected?.id)
    }

    @Test
    fun showsEachPresetOnceWithItsNextDate() {
        val targets = CountdownSelection.of(ProductivitySettings(), now).targets

        assertEquals(
            listOf("christmas_2026", "new_year_eve_2026", "new_year_2027", "spring_festival_2027"),
            targets.map { it.id },
        )
    }

    @Test
    fun hasNothingToShowWhenAllPresetsAreHidden() {
        val hidden = setOf("christmas", "new_year_eve", "new_year", "spring_festival")

        assertNull(CountdownSelection.of(ProductivitySettings(hiddenPresetKeys = hidden), now).selected)
    }
}
