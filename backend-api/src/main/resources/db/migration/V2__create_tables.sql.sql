DROP TABLE teste;

CREATE TABLE cliente (
    cod_cliente BIGSERIAL PRIMARY KEY,
    nme_cliente VARCHAR(150) NOT NULL,
    dta_nascimento DATE,
    nro_cpf VARCHAR(11) NOT NULL,
    dta_criacao TIMESTAMP NOT NULL,
    CONSTRAINT uk_cliente_nro_cpf UNIQUE (nro_cpf)
);

CREATE TABLE endereco (
    cod_endereco BIGSERIAL PRIMARY KEY,
    nme_logradouro VARCHAR(150) NOT NULL,
    nme_bairro VARCHAR(100) NOT NULL,
    nro_cep VARCHAR(8) NOT NULL,
    nme_cidade VARCHAR(100) NOT NULL,
    nme_estado VARCHAR(2) NOT NULL
);

CREATE TABLE ocorrencia (
    cod_ocorrencia BIGSERIAL PRIMARY KEY,
    cod_cliente BIGINT NOT NULL,
    cod_endereco BIGINT NOT NULL,
    dta_ocorrencia TIMESTAMP NOT NULL,
    sta_ocorrencia VARCHAR(20) NOT NULL,
    CONSTRAINT fk_ocorrencia_cliente
        FOREIGN KEY (cod_cliente) REFERENCES cliente (cod_cliente),
    CONSTRAINT fk_ocorrencia_endereco
        FOREIGN KEY (cod_endereco) REFERENCES endereco (cod_endereco),
    CONSTRAINT ck_ocorrencia_sta_ocorrencia
        CHECK (sta_ocorrencia IN ('ATIVA', 'FINALIZADA'))
);

CREATE TABLE foto_ocorrencia (
    cod_foto_ocorrencia BIGSERIAL PRIMARY KEY,
    cod_ocorrencia BIGINT NOT NULL,
    dta_criacao TIMESTAMP NOT NULL,
    dsc_path_bucket VARCHAR(255) NOT NULL,
    dsc_hash VARCHAR(255) NOT NULL,
    CONSTRAINT fk_foto_ocorrencia_ocorrencia
        FOREIGN KEY (cod_ocorrencia) REFERENCES ocorrencia (cod_ocorrencia)
);

CREATE INDEX idx_cliente_nro_cpf
    ON cliente (nro_cpf);

CREATE INDEX idx_ocorrencia_cod_cliente
    ON ocorrencia (cod_cliente);

CREATE INDEX idx_ocorrencia_cod_endereco
    ON ocorrencia (cod_endereco);

CREATE INDEX idx_ocorrencia_dta_ocorrencia
    ON ocorrencia (dta_ocorrencia);

CREATE INDEX idx_foto_ocorrencia_cod_ocorrencia
    ON foto_ocorrencia (cod_ocorrencia);