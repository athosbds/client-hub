package com.clienthub.model

import java.math.BigDecimal
import java.time.LocalDateTime

enum class TicketStatus { ACTIVE, PAID, EXITED }
enum class PaymentMethod { PIX, CARD, FREE }

data class Ticket(
    val id: Int = 0,
    val code: String,
    val plate: String,
    val location: String,
    val entryTime: LocalDateTime,
    var exitTime: LocalDateTime? = null,
    var status: TicketStatus = TicketStatus.ACTIVE,
    var totalAmount: BigDecimal = BigDecimal.ZERO.setScale(2),
    var paidAmount: BigDecimal = BigDecimal.ZERO.setScale(2),
    var dueAmount: BigDecimal = BigDecimal.ZERO.setScale(2),
    var paymentDeadline: LocalDateTime? = null
)

data class PaymentTransaction(
    val id: Int = 0,
    val ticketId: Int,
    val method: PaymentMethod,
    val amount: BigDecimal,
    val createdAt: LocalDateTime
)
