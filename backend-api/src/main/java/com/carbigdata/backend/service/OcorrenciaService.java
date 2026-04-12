package com.carbigdata.backend.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

import com.carbigdata.backend.config.MinioProperties;
import com.carbigdata.backend.dto.ocorrencia.CadastroOcorrenciaRequest;
import com.carbigdata.backend.dto.ocorrencia.OcorrenciaRequest;
import com.carbigdata.backend.dto.ocorrencia.OcorrenciaResponse;
import com.carbigdata.backend.entity.Cliente;
import com.carbigdata.backend.entity.Endereco;
import com.carbigdata.backend.entity.FotoOcorrencia;
import com.carbigdata.backend.entity.Ocorrencia;
import com.carbigdata.backend.entity.StatusOcorrencia;
import com.carbigdata.backend.exception.BusinessException;
import com.carbigdata.backend.exception.ResourceNotFoundException;
import com.carbigdata.backend.repository.ClienteRepository;
import com.carbigdata.backend.repository.EnderecoRepository;
import com.carbigdata.backend.repository.FotoOcorrenciaRepository;
import com.carbigdata.backend.repository.OcorrenciaRepository;
import com.carbigdata.backend.specification.OcorrenciaSpecification;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OcorrenciaService {

    private final OcorrenciaRepository ocorrenciaRepository;
    private final ClienteRepository clienteRepository;
    private final EnderecoRepository enderecoRepository;
    private final FotoOcorrenciaRepository fotoOcorrenciaRepository;
    private final MinioStorageService minioStorageService;
    private final MinioProperties minioProperties;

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

    public Page<OcorrenciaResponse> listar(String nome,
            String cpf,
            LocalDate data,
            String cidade,
            Pageable pageable) {

        Specification<Ocorrencia> specification = Specification
                .where(OcorrenciaSpecification.comNomeCliente(nome))
                .and(OcorrenciaSpecification.comCpf(cpf))
                .and(OcorrenciaSpecification.comDataOcorrencia(data))
                .and(OcorrenciaSpecification.comCidade(cidade));

        return ocorrenciaRepository.findAll(specification, pageable)
                .map(this::toResponse);
    }

    public OcorrenciaResponse cadastrarCompleto(CadastroOcorrenciaRequest request) {
        return cadastrarCompleto(request, null);
    }

    private Cliente validarConsistenciaCliente(Cliente clienteExistente, CadastroOcorrenciaRequest request) {
    boolean nomeDivergente = !clienteExistente.getNmeCliente().equalsIgnoreCase(request.nmeCliente());
    boolean dataNascimentoDivergente = !Objects.equals(
            clienteExistente.getDtaNascimento(),
            request.dtaNascimento()
    );

    if (nomeDivergente || dataNascimentoDivergente) {
        throw new BusinessException(
                "Já existe cliente com o CPF informado, mas os dados de nome ou data de nascimento divergem do cadastro existente."
        );
    }

    return clienteExistente;
}

    @Transactional
    public OcorrenciaResponse cadastrarCompleto(CadastroOcorrenciaRequest request, List<MultipartFile> arquivos) {
        Cliente cliente = clienteRepository.findByNroCpf(request.nroCpf())
                .map(clienteExistente -> validarConsistenciaCliente(clienteExistente, request))
                .orElseGet(() -> clienteRepository.save(
                        Cliente.builder()
                                .nmeCliente(request.nmeCliente())
                                .dtaNascimento(request.dtaNascimento())
                                .nroCpf(request.nroCpf())
                                .dtaCriacao(LocalDateTime.now())
                                .build()));

        Endereco endereco = enderecoRepository.save(
                Endereco.builder()
                        .nmeLogradouro(request.nmeLogradouro())
                        .nmeBairro(request.nmeBairro())
                        .nroCep(request.nroCep())
                        .nmeCidade(request.nmeCidade())
                        .nmeEstado(request.nmeEstado())
                        .build());

        Ocorrencia ocorrencia = ocorrenciaRepository.save(
                Ocorrencia.builder()
                        .cliente(cliente)
                        .endereco(endereco)
                        .dtaOcorrencia(request.dtaOcorrencia())
                        .staOcorrencia(StatusOcorrencia.ATIVA)
                        .build());

        if (arquivos != null && !arquivos.isEmpty()) {
            for (MultipartFile arquivo : arquivos) {
                String objectName = minioStorageService.upload(arquivo);

                FotoOcorrencia fotoOcorrencia = FotoOcorrencia.builder()
                        .ocorrencia(ocorrencia)
                        .dtaCriacao(LocalDateTime.now())
                        .dscPathBucket(minioProperties.getBucket())
                        .dscHash(objectName)
                        .build();

                fotoOcorrenciaRepository.save(fotoOcorrencia);
            }
        }

        return toResponse(ocorrencia);
    }
}