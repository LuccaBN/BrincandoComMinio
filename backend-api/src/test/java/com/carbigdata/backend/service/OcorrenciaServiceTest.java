package com.carbigdata.backend.service;

import com.carbigdata.backend.config.MinioProperties;
import com.carbigdata.backend.dto.ocorrencia.CadastroOcorrenciaRequest;
import com.carbigdata.backend.dto.ocorrencia.OcorrenciaRequest;
import com.carbigdata.backend.entity.*;
import com.carbigdata.backend.exception.BusinessException;
import com.carbigdata.backend.repository.ClienteRepository;
import com.carbigdata.backend.repository.EnderecoRepository;
import com.carbigdata.backend.repository.FotoOcorrenciaRepository;
import com.carbigdata.backend.repository.OcorrenciaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OcorrenciaServiceTest {

    @Mock
    private OcorrenciaRepository ocorrenciaRepository;
    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private EnderecoRepository enderecoRepository;
    @Mock
    private FotoOcorrenciaRepository fotoOcorrenciaRepository;
    @Mock
    private MinioStorageService minioStorageService;
    @Mock
    private MinioProperties minioProperties;

    @InjectMocks
    private OcorrenciaService ocorrenciaService;

    @Test
    void deveFinalizarOcorrenciaAtiva() {
        Cliente cliente = Cliente.builder().codCliente(1L).nmeCliente("Lucca").nroCpf("12345678901").build();
        Endereco endereco = Endereco.builder().codEndereco(1L).nmeCidade("Salvador").nmeEstado("BA").build();

        Ocorrencia ocorrencia = Ocorrencia.builder()
                .codOcorrencia(1L)
                .cliente(cliente)
                .endereco(endereco)
                .dtaOcorrencia(LocalDateTime.now())
                .staOcorrencia(StatusOcorrencia.ATIVA)
                .build();

        when(ocorrenciaRepository.findById(1L)).thenReturn(Optional.of(ocorrencia));
        when(ocorrenciaRepository.save(any(Ocorrencia.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = ocorrenciaService.finalizar(1L);

        assertEquals(StatusOcorrencia.FINALIZADA, response.staOcorrencia());
        verify(ocorrenciaRepository).save(ocorrencia);
    }

    @Test
    void deveLancarExcecaoAoFinalizarOcorrenciaJaFinalizada() {
        Cliente cliente = Cliente.builder().codCliente(1L).nmeCliente("Lucca").nroCpf("12345678901").build();
        Endereco endereco = Endereco.builder().codEndereco(1L).nmeCidade("Salvador").nmeEstado("BA").build();

        Ocorrencia ocorrencia = Ocorrencia.builder()
                .codOcorrencia(1L)
                .cliente(cliente)
                .endereco(endereco)
                .dtaOcorrencia(LocalDateTime.now())
                .staOcorrencia(StatusOcorrencia.FINALIZADA)
                .build();

        when(ocorrenciaRepository.findById(1L)).thenReturn(Optional.of(ocorrencia));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> ocorrenciaService.finalizar(1L)
        );

        assertEquals("A ocorrência já está finalizada.", exception.getMessage());
        verify(ocorrenciaRepository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoAoAtualizarOcorrenciaFinalizada() {
        Cliente cliente = Cliente.builder().codCliente(1L).nmeCliente("Lucca").nroCpf("12345678901").build();
        Endereco endereco = Endereco.builder().codEndereco(1L).nmeCidade("Salvador").nmeEstado("BA").build();

        Ocorrencia ocorrencia = Ocorrencia.builder()
                .codOcorrencia(1L)
                .cliente(cliente)
                .endereco(endereco)
                .dtaOcorrencia(LocalDateTime.now())
                .staOcorrencia(StatusOcorrencia.FINALIZADA)
                .build();

        OcorrenciaRequest request = new OcorrenciaRequest(
                1L,
                1L,
                LocalDateTime.now(),
                StatusOcorrencia.ATIVA
        );

        when(ocorrenciaRepository.findById(1L)).thenReturn(Optional.of(ocorrencia));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> ocorrenciaService.atualizar(1L, request)
        );

        assertEquals("Não é permitido alterar uma ocorrência finalizada.", exception.getMessage());
        verify(ocorrenciaRepository, never()).save(any());
    }

    @Test
    void deveReaproveitarClienteNoCadastroCompletoQuandoCpfJaExistirComMesmosDados() {
        Cliente clienteExistente = Cliente.builder()
                .codCliente(1L)
                .nmeCliente("Lucca Nygaard")
                .dtaNascimento(LocalDate.of(1999, 5, 10))
                .nroCpf("12345678901")
                .dtaCriacao(LocalDateTime.now())
                .build();

        Endereco enderecoSalvo = Endereco.builder()
                .codEndereco(1L)
                .nmeLogradouro("Rua Teste")
                .nmeBairro("Centro")
                .nroCep("40000000")
                .nmeCidade("Salvador")
                .nmeEstado("BA")
                .build();

        Ocorrencia ocorrenciaSalva = Ocorrencia.builder()
                .codOcorrencia(1L)
                .cliente(clienteExistente)
                .endereco(enderecoSalvo)
                .dtaOcorrencia(LocalDateTime.of(2026, 4, 12, 10, 30))
                .staOcorrencia(StatusOcorrencia.ATIVA)
                .build();

        CadastroOcorrenciaRequest request = new CadastroOcorrenciaRequest(
                "Lucca Nygaard",
                LocalDate.of(1999, 5, 10),
                "12345678901",
                "Rua Teste",
                "Centro",
                "40000000",
                "Salvador",
                "BA",
                LocalDateTime.of(2026, 4, 12, 10, 30)
        );

        when(clienteRepository.findByNroCpf("12345678901")).thenReturn(Optional.of(clienteExistente));
        when(enderecoRepository.save(any(Endereco.class))).thenReturn(enderecoSalvo);
        when(ocorrenciaRepository.save(any(Ocorrencia.class))).thenReturn(ocorrenciaSalva);

        var response = ocorrenciaService.cadastrarCompleto(request, null);

        assertNotNull(response);
        assertEquals(1L, response.codCliente());
        verify(clienteRepository, never()).save(any(Cliente.class));
        verify(enderecoRepository).save(any(Endereco.class));
        verify(ocorrenciaRepository).save(any(Ocorrencia.class));
    }

    @Test
    void deveLancarExcecaoQuandoCpfExistirComDadosDivergentesNoCadastroCompleto() {
        Cliente clienteExistente = Cliente.builder()
                .codCliente(1L)
                .nmeCliente("Lucca Nygaard")
                .dtaNascimento(LocalDate.of(1999, 5, 10))
                .nroCpf("12345678901")
                .dtaCriacao(LocalDateTime.now())
                .build();

        CadastroOcorrenciaRequest request = new CadastroOcorrenciaRequest(
                "Nome Divergente",
                LocalDate.of(1999, 5, 10),
                "12345678901",
                "Rua Teste",
                "Centro",
                "40000000",
                "Salvador",
                "BA",
                LocalDateTime.of(2026, 4, 12, 10, 30)
        );

        when(clienteRepository.findByNroCpf("12345678901")).thenReturn(Optional.of(clienteExistente));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> ocorrenciaService.cadastrarCompleto(request, null)
        );

        assertTrue(exception.getMessage().contains("Já existe cliente com o CPF informado"));
        verify(enderecoRepository, never()).save(any());
        verify(ocorrenciaRepository, never()).save(any());
    }
}