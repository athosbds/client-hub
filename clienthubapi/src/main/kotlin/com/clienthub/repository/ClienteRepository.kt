package com.clienthub.repository

import com.clienthub.model.Cliente
import org.springframework.stereotype.Repository

@Repository
class ClienteRepository {
    private val clientes = mutableListOf<Cliente>()
    private var nextId = 1

    fun cadastrar(cliente: Cliente): Cliente {
        val novoCliente = cliente.copy(id = nextId++)
        clientes.add(novoCliente)
        return novoCliente
    }

    fun listar(): List<Cliente> = clientes.toList()
    fun buscarPorId(id: Int): Cliente? = clientes.find { it.id == id }
    fun remover(id: Int): Boolean {
        val cliente = buscarPorId(id)
        return if (cliente != null) {
            clientes.remove(cliente)
            true
        } else {
            false
        }
    }
}