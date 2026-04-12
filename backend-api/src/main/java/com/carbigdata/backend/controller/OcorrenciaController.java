package com.carbigdata.backend.controller;

import com.carbigdata.backend.dto.ocorrencia.OcorrenciaRequest;
import com.carbigdata.backend.dto.ocorrencia.OcorrenciaResponse;
import com.carbigdata.backend.service.OcorrenciaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ocorrencias")
@RequiredArgsConstructor
public class OcorrenciaController {

    private final OcorrenciaService ocorrenciaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OcorrenciaResponse criar(@Valid @RequestBody OcorrenciaRequest request) {
        return ocorrenciaService.criar(request);
    }

    @GetMapping
    public Page<OcorrenciaResponse> listar(@PageableDefault(size = 10) Pageable pageable) {
        return ocorrenciaService.listar(pageable);
    }

    @GetMapping("/{codOcorrencia}")
    public OcorrenciaResponse buscarPorId(@PathVariable Long codOcorrencia) {
        return ocorrenciaService.buscarPorId(codOcorrencia);
    }

    @PutMapping("/{codOcorrencia}")
    public OcorrenciaResponse atualizar(@PathVariable Long codOcorrencia,
            @Valid @RequestBody OcorrenciaRequest request) {
        return ocorrenciaService.atualizar(codOcorrencia, request);
    }

    @DeleteMapping("/{codOcorrencia}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long codOcorrencia) {
        ocorrenciaService.deletar(codOcorrencia);
    }

    @PatchMapping("/{codOcorrencia}/finalizar")
    public OcorrenciaResponse finalizar(@PathVariable Long codOcorrencia) {
        return ocorrenciaService.finalizar(codOcorrencia);
    }
}