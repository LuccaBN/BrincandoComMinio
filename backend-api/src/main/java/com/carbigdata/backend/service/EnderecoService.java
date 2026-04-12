package com.carbigdata.backend.service;

import com.carbigdata.backend.dto.endereco.EnderecoRequest;
import com.carbigdata.backend.dto.endereco.EnderecoResponse;
import com.carbigdata.backend.entity.Endereco;
import com.carbigdata.backend.exception.ResourceNotFoundException;
import com.carbigdata.backend.repository.EnderecoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EnderecoService {

    private final EnderecoRepository enderecoRepository;

    public EnderecoResponse criar(EnderecoRequest request) {
        Endereco endereco = Endereco.builder()
                .nmeLogradouro(request.nmeLogradouro())
                .nmeBairro(request.nmeBairro())
                .nroCep(request.nroCep())
                .nmeCidade(request.nmeCidade())
                .nmeEstado(request.nmeEstado())
                .build();

        return toResponse(enderecoRepository.save(endereco));
    }

    public Page<EnderecoResponse> listar(Pageable pageable) {
        return enderecoRepository.findAll(pageable).map(this::toResponse);
    }

    public EnderecoResponse buscarPorId(Long codEndereco) {
        return toResponse(obterEndereco(codEndereco));
    }

    public EnderecoResponse atualizar(Long codEndereco, EnderecoRequest request) {
        Endereco endereco = obterEndereco(codEndereco);

        endereco.setNmeLogradouro(request.nmeLogradouro());
        endereco.setNmeBairro(request.nmeBairro());
        endereco.setNroCep(request.nroCep());
        endereco.setNmeCidade(request.nmeCidade());
        endereco.setNmeEstado(request.nmeEstado());

        return toResponse(enderecoRepository.save(endereco));
    }

    public void deletar(Long codEndereco) {
        Endereco endereco = obterEndereco(codEndereco);
        enderecoRepository.delete(endereco);
    }

    private Endereco obterEndereco(Long codEndereco) {
        return enderecoRepository.findById(codEndereco)
                .orElseThrow(() -> new ResourceNotFoundException("Endereço não encontrado."));
    }

    private EnderecoResponse toResponse(Endereco endereco) {
        return new EnderecoResponse(
                endereco.getCodEndereco(),
                endereco.getNmeLogradouro(),
                endereco.getNmeBairro(),
                endereco.getNroCep(),
                endereco.getNmeCidade(),
                endereco.getNmeEstado()
        );
    }
}