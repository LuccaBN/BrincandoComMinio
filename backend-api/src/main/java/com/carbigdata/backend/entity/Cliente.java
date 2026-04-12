package com.carbigdata.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "cliente",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_cliente_nro_cpf", columnNames = "nro_cpf")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "codCliente")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cod_cliente")
    private Long codCliente;

    @Column(name = "nme_cliente", nullable = false, length = 150)
    private String nmeCliente;

    @Column(name = "dta_nascimento")
    private LocalDate dtaNascimento;

    @Column(name = "nro_cpf", nullable = false, length = 11)
    private String nroCpf;

    @Column(name = "dta_criacao", nullable = false)
    private LocalDateTime dtaCriacao;

    @OneToMany(mappedBy = "cliente")
    @Builder.Default
    private List<Ocorrencia> ocorrencias = new ArrayList<>();
}