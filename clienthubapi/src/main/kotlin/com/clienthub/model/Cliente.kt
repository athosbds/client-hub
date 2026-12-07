package com.clienthub.model

data class Cliente(
    val id: Int = 0,
    var nome: String,
    var email: String,
    val cpf: String,
    var telefone: String
)