package com.clienthub.service

import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.Duration
import java.time.LocalDateTime

@Service
class PricingService {
    private val fractionPrice = BigDecimal("3.00")

    fun calculate(entryTime: LocalDateTime, at: LocalDateTime): BigDecimal {
        val minutes = Duration.between(entryTime, at).toMinutes().coerceAtLeast(0)
        val fractions = if (minutes == 0L) 0L else (minutes + 29) / 30
        return fractionPrice.multiply(BigDecimal.valueOf(fractions)).setScale(2)
    }
}
