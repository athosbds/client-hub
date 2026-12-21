package com.clienthub.controller

import jakarta.validation.Valid
import com.clienthub.model.Cliente
import com.clienthub.dto.ClienteRequest
import com.clienthub.dto.ClienteResponse
import com.clienthub.service.ClienteService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/clientes")
class ClienteController(private val service: ClienteService) {

    @GetMapping
    fun listar(): List<ClienteResponse> {
    return service.listar().map { ClienteResponse.from(it) }
    }

    @GetMapping("/{id}")
    fun buscarPorId(@PathVariable id: Int): ClienteResponse? {
    val cliente = service.buscarPorId(id) ?: return null
    return ClienteResponse.from(cliente)
    }

    @PostMapping
    fun cadastrar(@Valid @RequestBody request: ClienteRequest): Boolean {
        return service.cadastrar(
            request.nome,
            request.email,
            request.cpf,
            request.telefone
            )
    }

    @DeleteMapping("/{id}")
    fun remover(@PathVariable id: Int): Boolean = service.remover(id)

    @PutMapping("/{id}")
    fun atualizar(@PathVariable id: Int, @Valid @RequestBody request: ClienteRequest): Boolean {
        return service.atualizar(
            id,
            request.nome,
            request.email,
            request.telefone
        )
    }
    
}