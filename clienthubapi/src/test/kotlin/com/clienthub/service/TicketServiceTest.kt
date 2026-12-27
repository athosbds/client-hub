package com.clienthub.service

import com.clienthub.dto.TicketRequest
import com.clienthub.model.Ticket
import com.clienthub.repository.PaymentTransactionRepository
import com.clienthub.repository.TicketRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals

class TicketServiceTest {
    private val tickets = mockk<TicketRepository>()
    private val transactions = mockk<PaymentTransactionRepository>(relaxed = true)
    private val service = TicketService(tickets, transactions, PricingService())

    @Test fun checkInStoresUppercasePlateAndReturnsGeneratedId() {
        every { tickets.save(any()) } answers { firstArg<Ticket>().copy(id = 7) }

        val response = service.checkIn(TicketRequest("BRA2E19", " Central "))

        assertEquals(7, response.id)
        assertEquals("BRA2E19", response.plate)
        assertEquals("Central", response.location)
        verify(exactly = 1) { tickets.save(match { it.plate == "BRA2E19" && it.location == "Central" }) }
    }
}
