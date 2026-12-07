package com.clienthub.controller

import com.clienthub.model.Cliente
import com.clienthub.service.ClienteService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/clientes")
class ClienteController(private val service: ClienteService) {

    @GetMapping
    fun listar(): List<Cliente> = service.listar()

    @PostMapping
    fun cadastrar(@RequestBody cliente: Cliente): Boolean {
        return service.cadastrar(
            cliente.nome,
            cliente.email,
            cliente.cpf,
            cliente.telefone
            )
    }
}