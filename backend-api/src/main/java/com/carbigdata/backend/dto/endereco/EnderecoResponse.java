package com.carbigdata.backend.dto.endereco;

public record EnderecoResponse(
        Long codEndereco,
        String nmeLogradouro,
        String nmeBairro,
        String nroCep,
        String nmeCidade,
        String nmeEstado
) {
}