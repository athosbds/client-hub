package com.clienthub.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class TicketRequest(
    @field:NotBlank
    @field:Pattern(regexp = "^[A-Z]{3}[0-9][A-Z][0-9]{2}$", message = "Placa deve estar no padrão Mercosul")
    val plate: String,
    @field:NotBlank @field:Size(max = 100) val location: String
)
