package com.clienthub.repository

import com.clienthub.model.PaymentTransaction
import com.clienthub.model.Ticket
import org.springframework.stereotype.Repository

@Repository
class TicketRepository {
    private val tickets = mutableListOf<Ticket>()
    private var nextId = 1

    @Synchronized
    fun save(ticket: Ticket): Ticket {
        val stored = if (ticket.id == 0) ticket.copy(id = nextId++) else ticket
        val index = tickets.indexOfFirst { it.id == stored.id }
        if (index < 0) tickets.add(stored) else tickets[index] = stored
        return stored
    }

    @Synchronized fun findByCode(code: String): Ticket? = tickets.firstOrNull { it.code.equals(code, ignoreCase = true) }

    @Synchronized
    fun findLatestByPlate(plate: String): Ticket? = tickets
        .filter { it.plate.equals(plate, ignoreCase = true) }
        .maxByOrNull { it.entryTime }

    @Synchronized fun findAll(): List<Ticket> = tickets.toList()
}

@Repository
class PaymentTransactionRepository {
    private val transactions = mutableListOf<PaymentTransaction>()
    private var nextId = 1

    @Synchronized
    fun save(transaction: PaymentTransaction): PaymentTransaction {
        val stored = transaction.copy(id = nextId++)
        transactions.add(stored)
        return stored
    }

    @Synchronized fun findAllByTicketId(ticketId: Int): List<PaymentTransaction> = transactions.filter { it.ticketId == ticketId }
}
