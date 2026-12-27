package com.clienthub.dto

import com.clienthub.model.TicketStatus
import java.time.LocalDateTime

data class TicketResponse(
    val id: Int,
    val identifier: String,
    val plate: String,
    val location: String,
    val entryTime: LocalDateTime,
    val status: TicketStatus
)
