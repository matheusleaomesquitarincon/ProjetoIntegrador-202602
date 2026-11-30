# Backend — Java Studio

API REST do Java Studio em **Spring Boot 3.5 / Java 21**, com **PostgreSQL 16**, migrations **Flyway** e autenticação **JWT**.

## Pré-requisitos

- JDK 21 e Maven 3.9+
- Docker (para o PostgreSQL e para os testes com Testcontainers)

## Executar

Na raiz do repositório, suba o banco:

```bash
docker compose up -d
```

Depois, na pasta `backend/`:

```bash
mvn spring-boot:run
```

A API fica em `http://localhost:8080` (no emulador Android: `http://10.0.2.2:8080`).
Na primeira execução o Flyway cria as tabelas e importa os 15 materiais e as 75 perguntas.

## Testes

```bash
mvn verify
```

Os testes de integração sobem um PostgreSQL descartável via Testcontainers (Docker precisa estar rodando).

## Configuração

| Variável | Padrão | Uso |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/javastudio` | URL JDBC |
| `DB_USUARIO` / `DB_SENHA` | `javastudio` / `javastudio` | Credenciais do banco |
| `JWT_SEGREDO` | valor de desenvolvimento | Segredo HS256 (mínimo 32 bytes). **Troque em produção.** |
| `JWT_EXPIRACAO` | `P7D` | Validade do token (ISO-8601) |
| `CORS_ORIGENS` | `http://localhost:5173,http://127.0.0.1:5173` | Origens web permitidas |

O `docker-compose.yml` lê `DB_NOME`, `DB_USUARIO` e `DB_SENHA` de um `.env` opcional (veja `.env.example`).

## Estrutura

```text
backend/
├── pom.xml
└── src/main/
    ├── java/com/javastudio/
    │   ├── auth/        cadastro, login, perfil
    │   ├── nota/        anotações do usuário
    │   ├── material/    materiais em Markdown
    │   ├── quiz/        perguntas, correção, pontuação e histórico
    │   ├── usuario/     entidade e repositório de usuário
    │   ├── seguranca/   Spring Security, JWT, hash de senha PBKDF2, CORS
    │   ├── conteudo/    leitura dos arquivos de conteúdo e parser do quiz
    │   └── erro/        respostas de erro padronizadas
    ├── java/db/migration/V2__importar_conteudo.java
    └── resources/
        ├── application.yml
        ├── db/migration/V1__criar_tabelas.sql
        └── conteudo/
            ├── materiais/{topico}/{dificuldade}.md
            └── quiz/{topico}/{dificuldade}.txt
```

Tópicos: `fundamentos`, `orientacao-a-objetos`, `collections`, `excecoes`, `spring`.
Dificuldades: `iniciante`, `intermediario`, `avancado`.

Os arquivos em `conteudo/` são a fonte do conteúdo e são importados pela migration `V2`. Para alterar conteúdo já
importado, crie uma nova migration.

## API

Rotas públicas: `POST /api/auth/cadastro` e `POST /api/auth/login`. As demais exigem o cabeçalho
`Authorization: Bearer <token>`. Erros sempre no formato `{"erro": "mensagem"}`.

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/auth/cadastro` | `{email, senha, confirmacao}` → `201 {email}` · `400` · `409` |
| POST | `/api/auth/login` | `{email, senha}` → `200 {token, email}` · `401` |
| GET | `/api/auth/me` | `{email, pontuacaoTotal}` |
| POST | `/api/auth/logout` | `204` (o cliente descarta o token) |
| GET | `/api/notas` | Notas do usuário, mais recente primeiro |
| GET | `/api/notas/{id}` | Uma nota · `404` |
| POST | `/api/notas` | `{titulo, conteudo}` → `201` · `400` |
| PUT | `/api/notas/{id}` | `{titulo, conteudo}` → `200` · `404` |
| DELETE | `/api/notas/{id}` | `204` · `404` |
| GET | `/api/materiais/{topico}/{dificuldade}` | `{topico, dificuldade, conteudo}` |
| GET | `/api/materiais/{topico}/{dificuldade}/md` | Download do `.md` |
| GET | `/api/quiz/{topico}/{dificuldade}` | Perguntas sem gabarito |
| POST | `/api/quiz/{topico}/{dificuldade}/corrigir` | `{respostas: {"<perguntaId>": "A"}}` → resultado detalhado |
| GET | `/api/quiz/pontuacao` | `{pontuacaoTotal, tentativas}` |

Cada acerto vale 10 pontos e cada correção é gravada no histórico.

### Exemplo com curl

```bash
curl -X POST localhost:8080/api/auth/cadastro -H 'Content-Type: application/json' \
  -d '{"email":"ana@exemplo.com","senha":"senha12345","confirmacao":"senha12345"}'

TOKEN=$(curl -s -X POST localhost:8080/api/auth/login -H 'Content-Type: application/json' \
  -d '{"email":"ana@exemplo.com","senha":"senha12345"}' | sed 's/.*"token":"\([^"]*\)".*/\1/')

curl localhost:8080/api/auth/me -H "Authorization: Bearer $TOKEN"
curl -X POST localhost:8080/api/notas -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"titulo":"Streams","conteudo":"map, filter e collect"}'
curl localhost:8080/api/quiz/fundamentos/iniciante -H "Authorization: Bearer $TOKEN"
```
