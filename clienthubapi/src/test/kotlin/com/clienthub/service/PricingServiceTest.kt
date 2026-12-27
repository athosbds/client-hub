package com.clienthub.service

import kotlin.test.Test
import kotlin.test.assertEquals
import java.math.BigDecimal
import java.time.LocalDateTime

class PricingServiceTest {
    private val pricing = PricingService()
    private val entry = LocalDateTime.of(2026, 1, 1, 10, 0)

    @Test fun zeroMinutesCostsZero() {
        assertEquals(BigDecimal("0.00"), pricing.calculate(entry, entry))
        assertEquals(BigDecimal("3.00"), pricing.calculate(entry, entry.plusNanos(1)))
    }

    @Test fun startedHalfHoursAreRoundedUp() {
        assertEquals(BigDecimal("3.00"), pricing.calculate(entry, entry.plusMinutes(1)))
        assertEquals(BigDecimal("3.00"), pricing.calculate(entry, entry.plusMinutes(30)))
        assertEquals(BigDecimal("6.00"), pricing.calculate(entry, entry.plusMinutes(30).plusNanos(1)))
        assertEquals(BigDecimal("6.00"), pricing.calculate(entry, entry.plusMinutes(60)))
        assertEquals(BigDecimal("9.00"), pricing.calculate(entry, entry.plusMinutes(60).plusNanos(1)))
    }

    @Test fun oneHundredTwoMinutesCosts12() {
        assertEquals(BigDecimal("12.00"), pricing.calculate(entry, entry.plusMinutes(102)))
    }
}
