package com.carbigdata.backend.dto.ocorrencia;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CadastroOcorrenciaRequest(

        @NotBlank(message = "Nome do cliente é obrigatório.")
        @Size(max = 150, message = "Nome do cliente deve ter no máximo 150 caracteres.")
        String nmeCliente,

        @NotNull(message = "Data de nascimento é obrigatória.")
        LocalDate dtaNascimento,

        @NotBlank(message = "CPF é obrigatório.")
        @Pattern(regexp = "\\d{11}", message = "CPF deve conter exatamente 11 dígitos.")
        String nroCpf,

        @NotBlank(message = "Logradouro é obrigatório.")
        @Size(max = 150, message = "Logradouro deve ter no máximo 150 caracteres.")
        String nmeLogradouro,

        @NotBlank(message = "Bairro é obrigatório.")
        @Size(max = 100, message = "Bairro deve ter no máximo 100 caracteres.")
        String nmeBairro,

        @NotBlank(message = "CEP é obrigatório.")
        @Pattern(regexp = "\\d{8}", message = "CEP deve conter exatamente 8 dígitos.")
        String nroCep,

        @NotBlank(message = "Cidade é obrigatória.")
        @Size(max = 100, message = "Cidade deve ter no máximo 100 caracteres.")
        String nmeCidade,

        @NotBlank(message = "Estado é obrigatório.")
        @Pattern(regexp = "[A-Z]{2}", message = "Estado deve conter 2 letras maiúsculas.")
        String nmeEstado,

        @NotNull(message = "Data da ocorrência é obrigatória.")
        LocalDateTime dtaOcorrencia
) {
}