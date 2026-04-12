package com.carbigdata.backend.specification;

import com.carbigdata.backend.entity.Ocorrencia;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class OcorrenciaSpecification {

    private OcorrenciaSpecification() {
    }

    public static Specification<Ocorrencia> comNomeCliente(String nome) {
        return (root, query, cb) -> {
            if (nome == null || nome.isBlank()) {
                return null;
            }

            return cb.like(
                    cb.lower(root.get("cliente").get("nmeCliente")),
                    "%" + nome.toLowerCase() + "%"
            );
        };
    }

    public static Specification<Ocorrencia> comCpf(String cpf) {
        return (root, query, cb) -> {
            if (cpf == null || cpf.isBlank()) {
                return null;
            }

            return cb.equal(root.get("cliente").get("nroCpf"), cpf);
        };
    }

    public static Specification<Ocorrencia> comCidade(String cidade) {
        return (root, query, cb) -> {
            if (cidade == null || cidade.isBlank()) {
                return null;
            }

            return cb.like(
                    cb.lower(root.get("endereco").get("nmeCidade")),
                    "%" + cidade.toLowerCase() + "%"
            );
        };
    }

    public static Specification<Ocorrencia> comDataOcorrencia(LocalDate data) {
        return (root, query, cb) -> {
            if (data == null) {
                return null;
            }

            LocalDateTime inicio = data.atStartOfDay();
            LocalDateTime fim = data.plusDays(1).atStartOfDay();

            return cb.and(
                    cb.greaterThanOrEqualTo(root.get("dtaOcorrencia"), inicio),
                    cb.lessThan(root.get("dtaOcorrencia"), fim)
            );
        };
    }
}