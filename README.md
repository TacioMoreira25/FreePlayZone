# FreePlayZone — Catálogo e Recomendação de Jogos com IA

> **Plataforma Web Full Stack para catálogo, gerenciamento de biblioteca pessoal e recomendação inteligente de jogos gratuitos utilizando IA Generativa (Google Gemini + RAWG API) e autenticação stateless JWT.**

[![FreePlayZone CI](https://github.com/TacioMoreira25/FreePlayZone/actions/workflows/ci.yml/badge.svg)](https://github.com/TacioMoreira25/FreePlayZone/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java_17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_3-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=spring-security&logoColor=white)
![React](https://img.shields.io/badge/React.js-20232A?style=for-the-badge&logo=react&logoColor=61DAFB)
![TailwindCSS](https://img.shields.io/badge/Tailwind_CSS-38B2AC?style=for-the-badge&logo=tailwind-css&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white)
![Google Gemini](https://img.shields.io/badge/Gemini_AI-4285F4?style=for-the-badge&logo=google&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)

---

## Arquitetura e Fluxo de Dados

O repositório segue uma arquitetura Full Stack desacoplada (`back/` e `front/`) com orquestração de APIs externas e proteção de rotas no backend:

```mermaid
flowchart LR
    User["SPA React + Vite\n(Axios + JWT Interceptor)"] -->|Bearer Token| Sec["Spring Security\n(JWT Filter + BCrypt)"]
    Sec --> API["Spring Boot 3 API\n(Controllers & Services)"]
    API -->|JPA / Hibernate| DB["PostgreSQL\n(Usuários & Biblioteca)"]
    API -->|Prompt NLP| Gemini["Google Gemini API\n(Extração de Preferências)"]
    API -->|Consulta Catálogo| RAWG["RAWG API\n(Metadados de Jogos)"]
```

```text
FreePlayZone/
├── .github/workflows/ci.yml  # Pipeline CI (Maven + JUnit 5/Mockito)
├── back/                     # Backend API RESTful em Java 17 e Spring Boot 3
│   └── Dockerfile
├── front/                    # Interface Web em React.js, Vite e Tailwind CSS
├── docker-compose.yml        # Orquestração PostgreSQL + Backend
└── .env.example              # Modelo de variáveis de ambiente
```

---

## Decisões Técnicas & Trade-offs

| Desafio Técnico | Decisão Adotada | Por que esta escolha (Trade-off)? |
| :--- | :--- | :--- |
| **Autenticação escalável** entre SPA e API | **JWT Stateless + BCrypt** via filtro customizado no Spring Security | Elimina estado de sessão em memória no servidor (facilitando escala horizontal) e protege senhas com hashing adaptativo. |
| **Segurança de chaves externas** (Gemini & RAWG) | **Orquestração 100% no Backend** | Evita expor API Keys no bundle JavaScript do navegador e permite normalizar os DTOs antes de entregar ao React. |
| **Busca por intenção em texto livre** | **Gemini API (NLP) + Cruzamento com RAWG API** | Permite que o usuário descreva preferências em linguagem natural em vez de filtros rígidos, cruzando parâmetros extraídos com um catálogo real. |
| **Controle de rotas autenticadas no cliente** | **Axios Interceptors + React Router DOM** | Centraliza a injeção do header `Authorization` e o tratamento de respostas `401 Unauthorized` sem duplicar lógica nos componentes. |

---

## Como Executar o Projeto

### Pré-requisitos
- JDK 17+ e Maven 3.8+
- Node.js 18+ e npm
- PostgreSQL (ou MySQL)
- Chaves de API da [RAWG](https://rawg.io/apidocs) e do [Google AI Studio (Gemini)](https://aistudio.google.com/)

### 1. Clonar o repositório
```bash
git clone https://github.com/TacioMoreira25/FreePlayZone.git
cd FreePlayZone
```

### 2. Rodando com Docker Compose (PostgreSQL + Backend)
```bash
cp .env.example .env
docker compose up --build
```
> O PostgreSQL e a API Spring Boot sobem integrados na porta `8080`.

### 3. Configurar e Iniciar o Backend (`back/`, sem Docker)
Defina as variáveis de ambiente utilizadas pelo `back/src/main/resources/application.properties`:
```env
DB_HOST=localhost
DB_USER=postgres
DB_PASSWORD=postgres
DBNAME=freeplayzone
rawg=SUA_CHAVE_RAWG
GOOGLE_API_KEY=SUA_CHAVE_GEMINI
```
*(Opcional: ajuste `api.security.token.secret` em `application.properties` para produção.)*

Execute a API:
```bash
cd back
./mvnw clean install
./mvnw spring-boot:run
```
> A API ficará disponível em `http://localhost:8080`.

### 4. Configurar e Iniciar o Frontend (`front/`)
Em outro terminal:
```bash
cd front
npm install
npm run dev
```
> A aplicação web estará acessível em `http://localhost:5173`.

### 5. Testes Automatizados (JUnit 5 + Mockito)
```bash
cd back
./mvnw test
```
