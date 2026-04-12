package com.carbigdata.backend.controller;

import com.carbigdata.backend.dto.endereco.EnderecoRequest;
import com.carbigdata.backend.dto.endereco.EnderecoResponse;
import com.carbigdata.backend.service.EnderecoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/enderecos")
@RequiredArgsConstructor
public class EnderecoController {

    private final EnderecoService enderecoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnderecoResponse criar(@Valid @RequestBody EnderecoRequest request) {
        return enderecoService.criar(request);
    }

    @GetMapping
    public Page<EnderecoResponse> listar(@PageableDefault(size = 10) Pageable pageable) {
        return enderecoService.listar(pageable);
    }

    @GetMapping("/{codEndereco}")
    public EnderecoResponse buscarPorId(@PathVariable Long codEndereco) {
        return enderecoService.buscarPorId(codEndereco);
    }

    @PutMapping("/{codEndereco}")
    public EnderecoResponse atualizar(@PathVariable Long codEndereco,
                                      @Valid @RequestBody EnderecoRequest request) {
        return enderecoService.atualizar(codEndereco, request);
    }

    @DeleteMapping("/{codEndereco}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long codEndereco) {
        enderecoService.deletar(codEndereco);
    }
}