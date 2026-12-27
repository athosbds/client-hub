package com.clienthub.dto

import com.clienthub.model.PaymentMethod
import jakarta.validation.constraints.NotNull

data class PaymentRequest(@field:NotNull val method: PaymentMethod?)

data class PaymentReceipt(
    val transactionId: Int,
    val identifier: String,
    val method: PaymentMethod,
    val amount: java.math.BigDecimal,
    val paymentDeadline: java.time.LocalDateTime,
    val secondsRemaining: Long
)
