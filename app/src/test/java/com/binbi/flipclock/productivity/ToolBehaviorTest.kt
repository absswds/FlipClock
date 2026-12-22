package com.binbi.flipclock.productivity

import org.junit.Assert.assertEquals
import org.junit.Test

class ToolBehaviorTest {

    @Test
    fun rulerSnapsToStepsAndNeverReachesZero() {
        assertEquals(25, rulerValueAt(25 / 60f, step = 1, min = 1))
        assertEquals(25, rulerValueAt(26 / 60f, step = 5, min = 5))
        assertEquals(1, rulerValueAt(-0.2f, step = 1, min = 1))
        assertEquals(5, rulerValueAt(0f, step = 5, min = 5))
        assertEquals(60, rulerValueAt(1.3f, step = 5, min = 5))
    }
}
