# 🚀 Carbigdata Backend API

API REST desenvolvida como avaliação técnica, com foco em gerenciamento de ocorrências, incluindo evidências em imagem, autenticação via JWT e armazenamento em MinIO.

---

## 🛠️ Tecnologias

* Java 17
* Spring Boot 3.5
* Spring Security (JWT)
* Spring Data JPA
* PostgreSQL
* Flyway
* MinIO
* Swagger (OpenAPI)
* JUnit + Mockito

---

## 📦 Como rodar o projeto

### 1. Subir containers

```bash
docker-compose up -d
```

Isso irá subir:

* PostgreSQL (porta 5432)
* MinIO (porta 9000 / 9001)

---

### 2. Rodar a aplicação

```bash
mvnw.cmd spring-boot:run
```

---

## 🔐 Autenticação

A API utiliza JWT com expiração de **30 minutos**.

### Login

**POST** `/auth/login`

```json
{
  "username": "admin",
  "password": "admin123"
}
```

### Resposta

```json
{
  "token": "JWT_TOKEN",
  "type": "Bearer",
  "expiresIn": 1800000
}
```

---

### Usar token

Adicionar no header:

```text
Authorization: Bearer SEU_TOKEN
```

---

## 📚 Documentação da API

Após subir a aplicação:

* Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

* OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

### Como usar no Swagger

1. Fazer login em `/auth/login`
2. Copiar o token
3. Clicar em **Authorize**
4. Informar:

```text
Bearer SEU_TOKEN
```

---

## 📌 Funcionalidades

### Cliente

* CRUD completo
* Validação de CPF único

### Endereço

* CRUD completo

### Ocorrência

* CRUD completo
* Finalização de ocorrência
* Bloqueio de edição após finalização

### Cadastro completo de ocorrência

* Criação de cliente (ou reaproveitamento por CPF)
* Criação de endereço
* Criação de ocorrência
* Upload de imagens

---

## 🖼️ Upload de imagens (MinIO)

* Upload via endpoint:

```text
POST /ocorrencias/cadastro-completo
```

* Tipo: `multipart/form-data`

### Campos:

* `dados`: JSON da ocorrência
* `arquivos`: lista de imagens

As imagens são armazenadas no bucket:

```text
ocorrencias
```

E persistidas na tabela:

```text
foto_ocorrencia
```

---

## 🔍 Filtros de ocorrência

Endpoint:

```text
GET /ocorrencias
```

Suporta:

* nome
* cpf
* data
* cidade
* paginação
* ordenação

Exemplo:

```text
/ocorrencias?nome=lucca&cidade=salvador&page=0&size=10&sort=dtaOcorrencia,desc
```

---

## 🧪 Testes

Rodar:

```bash
mvnw.cmd test
```

Cobertura:

* ClienteService
* OcorrenciaService

Cenários testados:

* CPF duplicado
* Finalização de ocorrência
* Bloqueio de edição
* Cadastro completo com reaproveitamento
* Validação de inconsistência de cliente

---

## 📂 Estrutura do projeto

* controller
* service
* repository
* entity
* dto
* config
* security

---

## ⚠️ Observações

* JWT sem refresh token (escopo da avaliação)
* Usuário fixo configurado no `application.yaml`
* Swagger liberado sem autenticação para facilitar testes

---

## 👨‍💻 Autor

Lucca Nygaard
"# BrincandoComMinio" 
"# BrincandoComMinio" 
