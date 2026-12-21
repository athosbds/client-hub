package com.clienthub.service

import com.clienthub.model.Cliente
import com.clienthub.repository.ClienteRepository
import org.springframework.stereotype.Service

@Service
class ClienteService(private val repository: ClienteRepository) {
    fun cadastrar(nome: String, email: String, cpf: String, telefone: String): Boolean {
        if (nome.isBlank() || email.isBlank() || cpf.isBlank() || telefone.isBlank()) return false
        val cliente = Cliente(nome = nome, email = email, cpf = cpf, telefone = telefone)
        repository.cadastrar(cliente)
        return true
    }

    fun listar(): List<Cliente> = repository.listar()
    fun buscarPorId(id: Int): Cliente? = repository.buscarPorId(id)
    fun remover(id: Int): Boolean = repository.remover(id)

    fun atualizar(id: Int, nome: String, email: String, telefone: String): Boolean {
    if (nome.isBlank() || email.isBlank() || telefone.isBlank()) return false
    val cliente = repository.buscarPorId(id) ?: return false
    cliente.nome = nome
    cliente.email = email
    cliente.telefone = telefone
    return true
    }
}