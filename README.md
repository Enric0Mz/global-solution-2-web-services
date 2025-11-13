# CodePath API

## Integrantes

- Breno Silva - RM97864
- Enrico Marquez - RM99325
- Gustavo Dias - RM550820

API RESTful desenvolvida em Java com Spring Boot para uma plataforma de avaliação técnica interativa. O sistema utiliza IA Generativa (Google Gemini) para transformar o processo de recrutamento técnico:

1.  **Para o Recrutador:** Atua como um co-piloto na criação de desafios de código personalizados e alinhados à vaga.
2.  **Para o Candidato:** Atua como um "Tutor Socrático" durante a resolução, fornecendo dicas conceituais sem revelar a resposta final.
3.  **Avaliação:** Foca no _processo de pensamento_ e na evolução do candidato, gerando relatórios de interação para o recrutador.

## 🚀 Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 3**
  - Spring Web (REST API)
  - Spring Security (Autenticação e Autorização)
  - Spring Data JPA (Persistência)
  - Spring Validation (Validação de DTOs)
- **Google Gemini AI SDK** (`google-genai`) - Integração com LLM
- **JSON Web Token (JWT)** - Autenticação Stateless
- **H2 Database** - Banco de dados em memória (para desenvolvimento ágil)
- **Flyway** - Versionamento e Migração de Banco de Dados
- **Lombok** - Redução de boilerplate
- **Maven** - Gerenciamento de dependências

## 📋 Pré-requisitos

- JDK 17 ou superior instalado.
- Maven instalado.
- Uma chave de API do **Google Gemini** (obtida no [Google AI Studio](https://aistudio.google.com/)).

## ⚙️ Configuração

1.  Clone este repositório.
2.  Abra o arquivo `src/main/resources/application.properties`.
3.  Insira sua chave de API do Google Gemini:

```properties
gemini.api.key=API_KEY
```

> **⚠️ Importante:** O banco de dados H2 é **em memória**. Isso significa que todos os dados (usuários, desafios, logs) são apagados sempre que a aplicação é reiniciada.

## 🏃‍♂️ Como Rodar

Abra o terminal na raiz do projeto e execute:

```bash
# Compila o projeto e baixa as dependências
mvn clean install

# Inicia a aplicação
mvn spring-boot:run
```

A API estará disponível em: http://localhost:8080

## 🧪 Guia de Teste (Fluxo Completo)

Devido à natureza volátil do banco H2, recomenda-se seguir esta ordem estrita de requisições (via Postman ou Insomnia) após iniciar a aplicação:

### 1. Autenticação & Setup

Primeiro, crie os atores do sistema.

- **Registrar Recrutador**

  - `POST /api/auth/register`
  - **Body:**
    ```json
    {
      "nome": "Recrutador",
      "email": "recrutador@empresa.com",
      "senha": "123",
      "role": "ROLE_RECRUITER"
    }
    ```

- **Registrar Candidato**

  - `POST /api/auth/register`
  - **Body:**
    ```json
    {
      "nome": "Candidato",
      "email": "candidato@teste.com",
      "senha": "123",
      "role": "ROLE_CANDIDATE"
    }
    ```

- **Login Recrutador**
  - `POST /api/auth/login`
  - **Body:**
    ```json
    { "email": "recrutador@empresa.com", "senha": "123" }
    ```
  - **Ação:** Copie o `token` JWT retornado.

### 2. Criação do Desafio (Face Recrutador)

O recrutador define o contexto, e a IA gera o problema técnico.

- **Criar Desafio**
  - `POST /api/recruiter/challenge`
  - **Header:** `Authorization: Bearer [TOKEN_DO_RECRUTADOR]`
  - **Body:**
    ```json
    {
      "jobDescription": "Desenvolvedor Java Sênior especialista em APIs REST.",
      "candidateResume": "5 anos de experiência com Spring Boot e AWS.",
      "candidateEmail": "candidato@teste.com"
    }
    ```
  - **Resultado:** Retorna o ID da sessão (`sessionId`).

### 3. A Entrevista (Face Candidato)

O candidato visualiza o problema e pede ajuda ao Tutor Socrático.

- **Login Candidato**

  - `POST /api/auth/login` (Use as credenciais do candidato).
  - **Ação:** Copie o `token` JWT do candidato.

- **Visualizar Sessão**

  - `GET /api/candidate/session`
  - **Header:** `Authorization: Bearer [TOKEN_DO_CANDIDATO]`

- **Pedir Dica (Interação com IA)**
  - `POST /api/candidate/session/{sessionId}/hint`
  - **Header:** `Authorization: Bearer [TOKEN_DO_CANDIDATO]`
  - **Body:**
    ```json
    {
      "question": "Estou travado na performance. Devo usar um loop aninhado?",
      "currentCode": "for (int i=0; i<n; i++) { ... }"
    }
    ```
  - **Resultado:** A IA retornará uma pergunta ou dica conceitual, sem dar o código pronto.

### 4. O Relatório (Face Avaliação)

O recrutador analisa como o candidato pensou.

- **Ver Relatório de Processo**
  - `GET /api/recruiter/session/{sessionId}/report`
  - **Header:** `Authorization: Bearer [TOKEN_DO_RECRUTADOR]`
  - **Resultado:** Um histórico completo com timestamps, perguntas do candidato e as orientações dadas pela IA.

## 🛠️ Estrutura do Banco de Dados

O projeto utiliza as seguintes tabelas (criadas via Flyway):

- `users`: Armazena recrutadores e candidatos.
- `challenge`: Armazena os desafios gerados.
- `interview_session`: Vincula candidato, desafio e status.
- `hint_log`: Registra cada interação com a IA para o relatório final.

Para acessar o console do banco de dados:

- **URL:** `http://localhost:8080/h2-console`
- **JDBC URL:** `jdbc:h2:mem:gswebservicesdb`
- **User:** `sa`
- **Password:** `password`

---

**Desenvolvido para a avaliação de Desenvolvimento Web em Java.**
