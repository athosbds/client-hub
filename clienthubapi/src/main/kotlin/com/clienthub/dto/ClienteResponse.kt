package com.clienthub.dto

import com.clienthub.model.Cliente

data class ClienteResponse(
    val id: Int,
    val nome: String,
    val email: String,
    val cpf: String,
    val telefone: String
) {
    companion object {
        fun from(cliente: Cliente): ClienteResponse {
            return ClienteResponse(
                id = cliente.id,
                nome = cliente.nome,
                email = cliente.email,
                cpf = cliente.cpf,
                telefone = cliente.telefone
            )
        }
    }
}