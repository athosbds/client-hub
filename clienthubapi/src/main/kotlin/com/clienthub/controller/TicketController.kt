package com.clienthub.controller

import com.clienthub.dto.*
import com.clienthub.model.PaymentMethod
import com.clienthub.service.TicketService
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/tickets")
class TicketController(private val service: TicketService) {
    @PostMapping("/check-in")
    fun checkIn(@Valid @RequestBody request: TicketRequest): TicketResponse = service.checkIn(request)

    @GetMapping("/{identifier}/quote")
    fun quote(@PathVariable identifier: String): QuoteResponse = service.quote(identifier)

    @PostMapping("/{identifier}/pay")
    fun pay(@PathVariable identifier: String, @Valid @RequestBody request: PaymentRequest): PaymentReceipt =
        service.pay(identifier, requireNotNull(request.method))

    @PostMapping("/{identifier}/validate-exit")
    fun validateExit(@PathVariable identifier: String): ExitValidationResponse = service.validateExit(identifier)
}
