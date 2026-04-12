package com.carbigdata.backend.dto.ocorrencia;

import com.carbigdata.backend.entity.StatusOcorrencia;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record OcorrenciaRequest(

        @NotNull(message = "Cliente é obrigatório.")
        Long codCliente,

        @NotNull(message = "Endereço é obrigatório.")
        Long codEndereco,

        @NotNull(message = "Data da ocorrência é obrigatória.")
        LocalDateTime dtaOcorrencia,

        @NotNull(message = "Status da ocorrência é obrigatório.")
        StatusOcorrencia staOcorrencia
) {
}