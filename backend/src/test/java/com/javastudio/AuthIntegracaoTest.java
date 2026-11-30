package com.javastudio;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthIntegracaoTest extends TesteDeIntegracao {

    @Test
    void cadastraNormalizandoEmailELogaRecebendoToken() throws Exception {
        String email = emailUnico();
        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", "  " + email.toUpperCase() + " ", "senha", SENHA_PADRAO, "confirmacao", SENHA_PADRAO))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "senha", SENHA_PADRAO))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.token").value(not(emptyString())));
    }

    @Test
    void recusaCadastroInvalido() throws Exception {
        cadastroDeveFalhar(Map.of("email", "invalido", "senha", SENHA_PADRAO, "confirmacao", SENHA_PADRAO), 400, "Informe um e-mail válido.");
        cadastroDeveFalhar(Map.of("email", emailUnico(), "senha", "curta", "confirmacao", "curta"), 400, "A senha deve ter pelo menos 8 caracteres.");
        cadastroDeveFalhar(Map.of("email", emailUnico(), "senha", SENHA_PADRAO, "confirmacao", "outraSenha123"), 400, "As senhas precisam ser iguais.");
    }

    @Test
    void recusaEmailDuplicado() throws Exception {
        String email = emailUnico();
        cadastrarELogar(email);
        cadastroDeveFalhar(Map.of("email", email, "senha", SENHA_PADRAO, "confirmacao", SENHA_PADRAO), 409, "Este e-mail já está cadastrado.");
    }

    @Test
    void recusaLoginComSenhaErradaOuUsuarioInexistente() throws Exception {
        String email = emailUnico();
        cadastrarELogar(email);
        loginDeveFalhar(email, "senhaErrada123");
        loginDeveFalhar(emailUnico(), SENHA_PADRAO);
    }

    @Test
    void meDevolvePerfilComPontuacaoZerada() throws Exception {
        String email = emailUnico();
        String token = cadastrarELogar(email);
        mockMvc.perform(get("/api/auth/me").header(AUTORIZACAO, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.pontuacaoTotal").value(0));
    }

    @Test
    void rotasProtegidasExigemTokenValido() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("Faça login para continuar."));
        mockMvc.perform(get("/api/notas").header(AUTORIZACAO, "Bearer token.invalido.aqui"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("Faça login para continuar."));
    }

    @Test
    void logoutResponde204() throws Exception {
        String token = novoUsuarioLogado();
        mockMvc.perform(post("/api/auth/logout").header(AUTORIZACAO, bearer(token)))
                .andExpect(status().isNoContent());
    }

    @Test
    void permitePreflightCorsDoFrontend() throws Exception {
        mockMvc.perform(options("/api/notas")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
        mockMvc.perform(options("/api/notas")
                        .header("Origin", "http://malicioso.com")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }

    private void cadastroDeveFalhar(Map<String, String> corpo, int status, String erro) throws Exception {
        mockMvc.perform(post("/api/auth/cadastro").contentType(MediaType.APPLICATION_JSON).content(json(corpo)))
                .andExpect(status().is(status))
                .andExpect(jsonPath("$.erro").value(erro));
    }

    private void loginDeveFalhar(String email, String senha) throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "senha", senha))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("E-mail ou senha inválidos."));
    }
}
