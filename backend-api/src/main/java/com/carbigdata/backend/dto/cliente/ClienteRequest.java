package com.carbigdata.backend.dto.cliente;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ClienteRequest(

        @NotBlank(message = "Nome do cliente é obrigatório.")
        @Size(max = 150, message = "Nome do cliente deve ter no máximo 150 caracteres.")
        String nmeCliente,

        @NotNull(message = "Data de nascimento é obrigatória.")
        LocalDate dtaNascimento,

        @NotBlank(message = "CPF é obrigatório.")
        @Pattern(regexp = "\\d{11}", message = "CPF deve conter exatamente 11 dígitos numéricos.")
        String nroCpf
) {
}