package com.carbigdata.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "foto_ocorrencia")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "codFotoOcorrencia")
public class FotoOcorrencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cod_foto_ocorrencia")
    private Long codFotoOcorrencia;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "cod_ocorrencia",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_foto_ocorrencia_ocorrencia")
    )
    private Ocorrencia ocorrencia;

    @Column(name = "dta_criacao", nullable = false)
    private LocalDateTime dtaCriacao;

    @Column(name = "dsc_path_bucket", nullable = false, length = 255)
    private String dscPathBucket;

    @Column(name = "dsc_hash", nullable = false, length = 255)
    private String dscHash;
}