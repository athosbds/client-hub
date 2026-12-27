package com.clienthub.service

import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.Duration
import java.time.LocalDateTime

@Service
class PricingService {
    private val fractionPrice = BigDecimal("3.00")

    fun calculate(entryTime: LocalDateTime, at: LocalDateTime): BigDecimal {
        val duration = Duration.between(entryTime, at)
        if (duration.isZero || duration.isNegative) return BigDecimal.ZERO.setScale(2)

        val wholeMinutes = duration.toMinutes()
        val wholeFractions = wholeMinutes / 30
        val hasRemainder = wholeMinutes % 30 != 0L || !duration.minusMinutes(wholeMinutes).isZero
        val fractions = wholeFractions + if (hasRemainder) 1 else 0
        return fractionPrice.multiply(BigDecimal.valueOf(fractions)).setScale(2)
    }
}
