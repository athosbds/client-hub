package com.clienthub.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class ClienteRequest(
    @field:NotBlank(message = "Nome é obrigatório")
    val nome: String,

    @field:NotBlank(message = "Email é obrigatório")
    @field:Email(message = "Email inválido")
    val email: String,

    @field:NotBlank(message = "CPF é obrigatório")
    @field:Size(min = 11, max = 11, message = "CPF deve ter 11 dígitos")
    val cpf: String,

    @field:NotBlank(message = "Telefone é obrigatório")
    val telefone: String
)