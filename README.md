# Java Studio

Plataforma web e mobile para estudar a linguagem Java: materiais teóricos por tópico e dificuldade, anotações pessoais
e quizzes com pontuação e histórico.

## Funcionalidades

- Cadastro e login com e-mail e senha (JWT)
- Anotações por usuário: criar, editar e apagar
- Materiais em Markdown para 5 tópicos × 3 dificuldades, com download do arquivo `.md`
- Quiz de 5 perguntas por tópico e dificuldade, com correção comentada, 10 pontos por acerto e histórico de tentativas
- Modo claro e escuro
- Mesma API atendendo o site e o aplicativo Android

Tópicos: Fundamentos, Orientação a Objetos, Collections, Exceções e Spring.
Dificuldades: Iniciante, Intermediário e Avançado.

## Estrutura

```text
ProjetoIntegrador-202602/
├── backend/            API REST em Spring Boot 3.5 + PostgreSQL + Flyway + JWT
├── frontend/           Site em React + Vite
├── mobile/             App Android em Java com layouts XML
├── docker-compose.yml  PostgreSQL 16 para desenvolvimento
└── .env.example        Variáveis opcionais do banco e do JWT
```

## Tecnologias

| Parte | Tecnologias |
|---|---|
| Backend | Java 21, Spring Boot 3.5, Spring Security (JWT), Spring Data JPA, Flyway, PostgreSQL 16, Maven, Testcontainers |
| Web | React 19, Vite 8, marked |
| Mobile | Java 17, layouts XML, Material Components 3, Retrofit + OkHttp + Gson, Markwon; minSdk 26 |
| Infra | Docker Compose |

## Como executar

Pré-requisitos: Docker, JDK 21, Maven, Node 22 e Android Studio (para o app).

### 1. Banco de dados

Na raiz do repositório:

```bash
docker compose up -d
```

### 2. Backend

```bash
cd backend
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`. Na primeira execução o Flyway cria as tabelas e importa os materiais e as
perguntas. Detalhes, variáveis e rotas em [`backend/README.md`](backend/README.md).

### 3. Site

```bash
cd frontend
npm install
npm run dev
```

Abra `http://localhost:5173`. Para apontar para outra API, copie `frontend/.env.example` para `frontend/.env` e ajuste
`VITE_API_URL`.

### 4. App Android

Abra a pasta `mobile/` no Android Studio e rode em um emulador. O app acessa a API em `http://10.0.2.2:8080/`
(o `localhost` do computador visto de dentro do emulador). Detalhes em [`mobile/README.md`](mobile/README.md).

## Testes

```bash
cd backend && mvn verify          # testes de unidade e de integração (Docker ligado)
cd frontend && npm run build      # build de produção do site
cd mobile && ./gradlew testDebugUnitTest lintDebug
```

## Repositório

[Projeto Integrador 2026.02](https://github.com/matheusleaomesquitarincon/ProjetoIntegrador-202602)
