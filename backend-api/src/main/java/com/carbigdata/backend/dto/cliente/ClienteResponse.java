package com.carbigdata.backend.dto.cliente;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ClienteResponse(
        Long codCliente,
        String nmeCliente,
        LocalDate dtaNascimento,
        String nroCpf,
        LocalDateTime dtaCriacao
) {
}