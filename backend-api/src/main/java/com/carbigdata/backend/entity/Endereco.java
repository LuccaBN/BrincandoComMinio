package com.carbigdata.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "endereco")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "codEndereco")
public class Endereco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cod_endereco")
    private Long codEndereco;

    @Column(name = "nme_logradouro", nullable = false, length = 150)
    private String nmeLogradouro;

    @Column(name = "nme_bairro", nullable = false, length = 100)
    private String nmeBairro;

    @Column(name = "nro_cep", nullable = false, length = 8)
    private String nroCep;

    @Column(name = "nme_cidade", nullable = false, length = 100)
    private String nmeCidade;

    @Column(name = "nme_estado", nullable = false, length = 2)
    private String nmeEstado;

    @OneToMany(mappedBy = "endereco")
    @Builder.Default
    private List<Ocorrencia> ocorrencias = new ArrayList<>();
}