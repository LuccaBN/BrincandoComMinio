package com.carbigdata.backend.dto.ocorrencia;

import com.carbigdata.backend.entity.StatusOcorrencia;

import java.time.LocalDateTime;

public record OcorrenciaResponse(
        Long codOcorrencia,
        Long codCliente,
        String nmeCliente,
        String nroCpf,
        Long codEndereco,
        String nmeCidade,
        String nmeEstado,
        LocalDateTime dtaOcorrencia,
        StatusOcorrencia staOcorrencia
) {
}