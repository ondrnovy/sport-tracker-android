package com.ondrnovy.sporttracker.feature.add

import org.junit.Assert.assertEquals
import org.junit.Test

class BoundDurationFieldTest {

    @Test
    fun `keeps values within range`() {
        assertEquals("45", boundDurationField("45", max = 59))
        assertEquals("0", boundDurationField("0", max = 59))
        assertEquals("59", boundDurationField("59", max = 59))
    }

    @Test
    fun `clamps minutes above 59`() {
        assertEquals("59", boundDurationField("75", max = 59))
        assertEquals("59", boundDurationField("90", max = 59))
    }

    @Test
    fun `clamps hours above 23`() {
        assertEquals("23", boundDurationField("48", max = 23))
    }

    @Test
    fun `drops non-digits`() {
        assertEquals("12", boundDurationField("1a2", max = 59))
    }

    @Test
    fun `preserves an empty field so it can be cleared`() {
        assertEquals("", boundDurationField("", max = 59))
        assertEquals("", boundDurationField("abc", max = 59))
    }
}
