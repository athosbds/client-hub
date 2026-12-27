package com.clienthub.service

import com.clienthub.dto.*
import com.clienthub.model.*
import com.clienthub.repository.PaymentTransactionRepository
import com.clienthub.repository.TicketRepository
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.Duration
import java.time.LocalDateTime
import java.util.UUID

@Service
class TicketService(
    private val tickets: TicketRepository,
    private val transactions: PaymentTransactionRepository,
    private val pricing: PricingService
) {
    fun checkIn(request: TicketRequest): TicketResponse {
        val ticket = tickets.save(Ticket(
            code = "PKP-" + UUID.randomUUID().toString().replace("-", "").take(8).uppercase(),
            plate = request.plate.uppercase(),
            location = request.location.trim(),
            entryTime = LocalDateTime.now()
        ))
        return ticket.toResponse()
    }

    fun quote(identifier: String): QuoteResponse = quote(findTicket(identifier), LocalDateTime.now())

    fun pay(identifier: String, method: PaymentMethod): PaymentReceipt {
        val ticket = findTicket(identifier)
        if (ticket.status == TicketStatus.EXITED) throw IllegalStateException("Ticket já foi encerrado.")
        val now = LocalDateTime.now()
        refreshAmounts(ticket, now)
        val amount = ticket.dueAmount
        if (method == PaymentMethod.FREE && amount.compareTo(BigDecimal.ZERO) != 0)
            throw IllegalArgumentException("O método FREE só pode ser usado quando o saldo devido for zero.")
        if (method != PaymentMethod.FREE && amount.compareTo(BigDecimal.ZERO) <= 0)
            throw IllegalArgumentException("Não há saldo para pagamento. Use FREE para validar a gratuidade.")

        val transaction = transactions.save(PaymentTransaction(
            ticketId = ticket.id,
            method = method,
            amount = amount,
            createdAt = now
        ))
        ticket.paidAmount = ticket.paidAmount.add(amount).setScale(2)
        ticket.paymentDeadline = now.plusMinutes(15)
        ticket.status = TicketStatus.PAID
        refreshAmounts(ticket, now)
        tickets.save(ticket)
        return PaymentReceipt(transaction.id, ticket.code, method, amount, ticket.paymentDeadline!!, Duration.between(now, ticket.paymentDeadline).seconds)
    }

    fun validateExit(identifier: String): ExitValidationResponse {
        val ticket = findTicket(identifier)
        val now = LocalDateTime.now()
        if (ticket.status == TicketStatus.EXITED)
            return ExitValidationResponse(false, "already_exited", "Este ticket já foi encerrado.", quote(ticket, now))

        refreshAmounts(ticket, now)
        if (ticket.dueAmount.compareTo(BigDecimal.ZERO) == 0 &&
            (ticket.status == TicketStatus.PAID || ticket.totalAmount.compareTo(BigDecimal.ZERO) == 0)) {
            ticket.status = TicketStatus.EXITED
            ticket.exitTime = now
            tickets.save(ticket)
            return ExitValidationResponse(true, "allowed", "Saída autorizada. Tenha uma boa viagem!", quote(ticket, now))
        }

        tickets.save(ticket)
        val reason = if (ticket.paymentDeadline != null && now.isAfter(ticket.paymentDeadline)) "expired" else "payment_required"
        val message = if (reason == "expired") "O prazo venceu. Pague o saldo residual para liberar a cancela." else "É necessário quitar o saldo antes de sair."
        return ExitValidationResponse(false, reason, message, quote(ticket, now))
    }

    private fun findTicket(identifier: String): Ticket {
        val normalized = identifier.trim().uppercase()
        return tickets.findByCode(normalized) ?: tickets.findLatestByPlate(normalized)
            ?: throw NoSuchElementException("Ticket '$identifier' não encontrado.")
    }

    private fun refreshAmounts(ticket: Ticket, at: LocalDateTime) {
        ticket.totalAmount = pricing.calculate(ticket.entryTime, at)
        ticket.dueAmount = ticket.totalAmount.subtract(ticket.paidAmount).max(BigDecimal.ZERO).setScale(2)
    }

    private fun quote(ticket: Ticket, at: LocalDateTime): QuoteResponse {
        refreshAmounts(ticket, at)
        return QuoteResponse(ticket.code, ticket.plate, Duration.between(ticket.entryTime, at).toMinutes().coerceAtLeast(0), ticket.status, ticket.totalAmount, ticket.paidAmount, ticket.dueAmount)
    }

    private fun Ticket.toResponse() = TicketResponse(id, code, plate, location, entryTime, status)
}
