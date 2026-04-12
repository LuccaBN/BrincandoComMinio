package com.carbigdata.backend.service;

import com.carbigdata.backend.dto.cliente.ClienteRequest;
import com.carbigdata.backend.entity.Cliente;
import com.carbigdata.backend.exception.BusinessException;
import com.carbigdata.backend.repository.ClienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    @Test
    void deveCriarClienteQuandoCpfNaoExistir() {
        ClienteRequest request = new ClienteRequest(
                "Lucca Nygaard",
                LocalDate.of(1999, 5, 10),
                "12345678901"
        );

        Cliente clienteSalvo = Cliente.builder()
                .codCliente(1L)
                .nmeCliente(request.nmeCliente())
                .dtaNascimento(request.dtaNascimento())
                .nroCpf(request.nroCpf())
                .dtaCriacao(LocalDateTime.now())
                .build();

        when(clienteRepository.existsByNroCpf(request.nroCpf())).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class))).thenReturn(clienteSalvo);

        var response = clienteService.criar(request);

        assertNotNull(response);
        assertEquals(1L, response.codCliente());
        assertEquals("Lucca Nygaard", response.nmeCliente());
        assertEquals("12345678901", response.nroCpf());

        verify(clienteRepository).existsByNroCpf(request.nroCpf());
        verify(clienteRepository).save(any(Cliente.class));
    }

    @Test
    void deveLancarExcecaoQuandoCpfJaExistirAoCriarCliente() {
        ClienteRequest request = new ClienteRequest(
                "Lucca Nygaard",
                LocalDate.of(1999, 5, 10),
                "12345678901"
        );

        when(clienteRepository.existsByNroCpf(request.nroCpf())).thenReturn(true);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> clienteService.criar(request)
        );

        assertEquals("Já existe cliente cadastrado com o CPF informado.", exception.getMessage());
        verify(clienteRepository).existsByNroCpf(request.nroCpf());
        verify(clienteRepository, never()).save(any());
    }
}