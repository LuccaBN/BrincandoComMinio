package com.carbigdata.backend.controller;

import com.carbigdata.backend.dto.cliente.ClienteRequest;
import com.carbigdata.backend.dto.cliente.ClienteResponse;
import com.carbigdata.backend.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteResponse criar(@Valid @RequestBody ClienteRequest request) {
        return clienteService.criar(request);
    }

    @GetMapping
    public Page<ClienteResponse> listar(@PageableDefault(size = 10) Pageable pageable) {
        return clienteService.listar(pageable);
    }

    @GetMapping("/{codCliente}")
    public ClienteResponse buscarPorId(@PathVariable Long codCliente) {
        return clienteService.buscarPorId(codCliente);
    }

    @PutMapping("/{codCliente}")
    public ClienteResponse atualizar(@PathVariable Long codCliente,
                                     @Valid @RequestBody ClienteRequest request) {
        return clienteService.atualizar(codCliente, request);
    }

    @DeleteMapping("/{codCliente}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long codCliente) {
        clienteService.deletar(codCliente);
    }
}