package com.carbigdata.backend.service;

import com.carbigdata.backend.dto.ocorrencia.OcorrenciaRequest;
import com.carbigdata.backend.dto.ocorrencia.OcorrenciaResponse;
import com.carbigdata.backend.entity.Cliente;
import com.carbigdata.backend.entity.Endereco;
import com.carbigdata.backend.entity.Ocorrencia;
import com.carbigdata.backend.entity.StatusOcorrencia;
import com.carbigdata.backend.exception.BusinessException;
import com.carbigdata.backend.exception.ResourceNotFoundException;
import com.carbigdata.backend.repository.ClienteRepository;
import com.carbigdata.backend.repository.EnderecoRepository;
import com.carbigdata.backend.repository.OcorrenciaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OcorrenciaService {

    private final OcorrenciaRepository ocorrenciaRepository;
    private final ClienteRepository clienteRepository;
    private final EnderecoRepository enderecoRepository;

    public OcorrenciaResponse criar(OcorrenciaRequest request) {
        Cliente cliente = obterCliente(request.codCliente());
        Endereco endereco = obterEndereco(request.codEndereco());

        Ocorrencia ocorrencia = Ocorrencia.builder()
                .cliente(cliente)
                .endereco(endereco)
                .dtaOcorrencia(request.dtaOcorrencia())
                .staOcorrencia(request.staOcorrencia())
                .build();

        return toResponse(ocorrenciaRepository.save(ocorrencia));
    }

    public Page<OcorrenciaResponse> listar(Pageable pageable) {
        return ocorrenciaRepository.findAll(pageable).map(this::toResponse);
    }

    public OcorrenciaResponse buscarPorId(Long codOcorrencia) {
        return toResponse(obterOcorrencia(codOcorrencia));
    }

    public OcorrenciaResponse atualizar(Long codOcorrencia, OcorrenciaRequest request) {
        Ocorrencia ocorrencia = obterOcorrencia(codOcorrencia);

        if (ocorrencia.getStaOcorrencia() == StatusOcorrencia.FINALIZADA) {
            throw new BusinessException("Não é permitido alterar uma ocorrência finalizada.");
        }

        Cliente cliente = obterCliente(request.codCliente());
        Endereco endereco = obterEndereco(request.codEndereco());

        ocorrencia.setCliente(cliente);
        ocorrencia.setEndereco(endereco);
        ocorrencia.setDtaOcorrencia(request.dtaOcorrencia());
        ocorrencia.setStaOcorrencia(request.staOcorrencia());

        return toResponse(ocorrenciaRepository.save(ocorrencia));
    }

    public void deletar(Long codOcorrencia) {
        Ocorrencia ocorrencia = obterOcorrencia(codOcorrencia);
        ocorrenciaRepository.delete(ocorrencia);
    }

    private Ocorrencia obterOcorrencia(Long codOcorrencia) {
        return ocorrenciaRepository.findById(codOcorrencia)
                .orElseThrow(() -> new ResourceNotFoundException("Ocorrência não encontrada."));
    }

    private Cliente obterCliente(Long codCliente) {
        return clienteRepository.findById(codCliente)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado."));
    }

    private Endereco obterEndereco(Long codEndereco) {
        return enderecoRepository.findById(codEndereco)
                .orElseThrow(() -> new ResourceNotFoundException("Endereço não encontrado."));
    }

    private OcorrenciaResponse toResponse(Ocorrencia ocorrencia) {
        return new OcorrenciaResponse(
                ocorrencia.getCodOcorrencia(),
                ocorrencia.getCliente().getCodCliente(),
                ocorrencia.getCliente().getNmeCliente(),
                ocorrencia.getCliente().getNroCpf(),
                ocorrencia.getEndereco().getCodEndereco(),
                ocorrencia.getEndereco().getNmeCidade(),
                ocorrencia.getEndereco().getNmeEstado(),
                ocorrencia.getDtaOcorrencia(),
                ocorrencia.getStaOcorrencia());
    }

    public OcorrenciaResponse finalizar(Long codOcorrencia) {
        Ocorrencia ocorrencia = obterOcorrencia(codOcorrencia);

        if (ocorrencia.getStaOcorrencia() == StatusOcorrencia.FINALIZADA) {
            throw new BusinessException("A ocorrência já está finalizada.");
        }

        ocorrencia.setStaOcorrencia(StatusOcorrencia.FINALIZADA);

        return toResponse(ocorrenciaRepository.save(ocorrencia));
    }
}