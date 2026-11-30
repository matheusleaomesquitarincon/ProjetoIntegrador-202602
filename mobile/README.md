# Mobile — Java Studio

Aplicativo Android do Java Studio em **Java + layouts XML**.

- minSdk 26 · compileSdk/targetSdk 37 · Java 17
- Android Gradle Plugin 9.3 · Gradle 9.5 (wrapper incluído)
- Material Components 3, Retrofit 3 + OkHttp + Gson, Markwon (Markdown)
- Fontes Manrope e DM Mono incluídas em `res/font` (licença SIL Open Font License)

## Executar

1. Suba o banco e o backend (veja `backend/README.md`):

   ```bash
   docker compose up -d
   cd backend && mvn spring-boot:run
   ```

2. Abra a pasta `mobile/` no Android Studio e rode no emulador.

   Ou, pela linha de comando (com um emulador já aberto):

   ```bash
   cd mobile
   ./gradlew installDebug
   ```

O app acessa o backend em `http://10.0.2.2:8080/`, que é o `localhost` da máquina vista de dentro do emulador.
HTTP sem TLS está liberado apenas para `10.0.2.2` e `localhost` (`res/xml/network_security_config.xml`).

Se o Android Studio não criar o `local.properties`, crie-o com o caminho do SDK:

```properties
sdk.dir=/caminho/para/Android/Sdk
```

## Testes

```bash
./gradlew testDebugUnitTest
```

## Estrutura

```text
app/src/main/java/com/javastudio/app/
├── JavaStudioApp.java        sessão, cliente da API e tratamento de sessão expirada
├── dados/
│   ├── SessaoArmazenamento   token JWT e e-mail em SharedPreferences
│   ├── PreferenciasTema      modo claro/escuro persistente
│   ├── Catalogo              tópicos e dificuldades
│   └── rede/                 Retrofit (ApiService), DTOs, ChamadaApi e mensagens de erro
└── ui/
    ├── RoteadorActivity      abertura: logado → Principal, senão → Login
    ├── BarrasDoSistema       recuos das barras do sistema (edge-to-edge)
    ├── auth/                 Login, Criar conta, Cadastro concluído e validação
    ├── principal/            shell com top bar e navegação inferior (abas em fragments)
    ├── inicio/               aba Início
    ├── anotacoes/            lista de anotações e editor
    ├── conteudo/             seletor de tópico e dificuldade (Materiais e Quiz)
    ├── materiais/            materiais em Markdown e download para a pasta Downloads
    ├── quiz/                 seleção, perguntas, correção e histórico
    └── perfil/               perfil do usuário
```
