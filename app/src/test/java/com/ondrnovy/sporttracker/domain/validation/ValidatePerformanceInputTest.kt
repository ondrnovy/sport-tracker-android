package com.ondrnovy.sporttracker.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

class ValidatePerformanceInputTest {

    private val validate = ValidatePerformanceInput()

    @Test
    fun `valid input has no errors`() {
        val result = validate(name = "Run", place = "Park", duration = 30.minutes)

        assertTrue(result.isValid)
    }

    @Test
    fun `blank name is required`() {
        val result = validate(name = "   ", place = "Park", duration = 30.minutes)

        assertEquals(FieldError.REQUIRED, result.name)
    }

    @Test
    fun `blank place is required`() {
        val result = validate(name = "Run", place = "", duration = 30.minutes)

        assertEquals(FieldError.REQUIRED, result.place)
    }

    @Test
    fun `zero duration must be positive`() {
        val result = validate(name = "Run", place = "Park", duration = Duration.ZERO)

        assertEquals(FieldError.MUST_BE_POSITIVE, result.duration)
    }

    @Test
    fun `valid input keeps duration error null`() {
        val result = validate(name = "Run", place = "Park", duration = 1.minutes)

        assertNull(result.duration)
    }
}
