package com.clienthub.dto

import com.clienthub.model.TicketStatus
import java.math.BigDecimal

data class QuoteResponse(
    val identifier: String,
    val plate: String,
    val elapsedMinutes: Long,
    val status: TicketStatus,
    val totalAmount: BigDecimal,
    val paidAmount: BigDecimal,
    val dueAmount: BigDecimal
)
