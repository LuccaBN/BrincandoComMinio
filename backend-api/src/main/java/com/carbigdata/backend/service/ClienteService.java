package com.carbigdata.backend.service;

import com.carbigdata.backend.dto.cliente.ClienteRequest;
import com.carbigdata.backend.dto.cliente.ClienteResponse;
import com.carbigdata.backend.entity.Cliente;
import com.carbigdata.backend.exception.BusinessException;
import com.carbigdata.backend.exception.ResourceNotFoundException;
import com.carbigdata.backend.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteResponse criar(ClienteRequest request) {
        if (clienteRepository.existsByNroCpf(request.nroCpf())) {
            throw new BusinessException("Já existe cliente cadastrado com o CPF informado.");
        }

        Cliente cliente = Cliente.builder()
                .nmeCliente(request.nmeCliente())
                .dtaNascimento(request.dtaNascimento())
                .nroCpf(request.nroCpf())
                .dtaCriacao(LocalDateTime.now())
                .build();

        return toResponse(clienteRepository.save(cliente));
    }

    public Page<ClienteResponse> listar(Pageable pageable) {
        return clienteRepository.findAll(pageable).map(this::toResponse);
    }

    public ClienteResponse buscarPorId(Long codCliente) {
        return toResponse(obterCliente(codCliente));
    }

    public ClienteResponse atualizar(Long codCliente, ClienteRequest request) {
        Cliente cliente = obterCliente(codCliente);

        if (clienteRepository.existsByNroCpfAndCodClienteNot(request.nroCpf(), codCliente)) {
            throw new BusinessException("Já existe outro cliente cadastrado com o CPF informado.");
        }

        cliente.setNmeCliente(request.nmeCliente());
        cliente.setDtaNascimento(request.dtaNascimento());
        cliente.setNroCpf(request.nroCpf());

        return toResponse(clienteRepository.save(cliente));
    }

    public void deletar(Long codCliente) {
        Cliente cliente = obterCliente(codCliente);
        clienteRepository.delete(cliente);
    }

    private Cliente obterCliente(Long codCliente) {
        return clienteRepository.findById(codCliente)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado."));
    }

    private ClienteResponse toResponse(Cliente cliente) {
        return new ClienteResponse(
                cliente.getCodCliente(),
                cliente.getNmeCliente(),
                cliente.getDtaNascimento(),
                cliente.getNroCpf(),
                cliente.getDtaCriacao()
        );
    }
}