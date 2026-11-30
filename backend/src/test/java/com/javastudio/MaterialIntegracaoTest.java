package com.javastudio;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MaterialIntegracaoTest extends TesteDeIntegracao {

    @Test
    void devolveMaterialEmJson() throws Exception {
        String token = novoUsuarioLogado();
        mockMvc.perform(get("/api/materiais/fundamentos/iniciante").header(AUTORIZACAO, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.topico").value("fundamentos"))
                .andExpect(jsonPath("$.dificuldade").value("iniciante"))
                .andExpect(jsonPath("$.conteudo").value(startsWith("# Nível Iniciante")));
    }

    @Test
    void baixaMaterialComoMarkdown() throws Exception {
        String token = novoUsuarioLogado();
        mockMvc.perform(get("/api/materiais/spring/avancado/md").header(AUTORIZACAO, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", containsString("text/markdown")))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"spring-avancado.md\""))
                .andExpect(content().string(startsWith("#")));
    }

    @Test
    void respondeNaoEncontradoParaMaterialInexistente() throws Exception {
        String token = novoUsuarioLogado();
        mockMvc.perform(get("/api/materiais/kotlin/iniciante").header(AUTORIZACAO, bearer(token)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Material não encontrado."));
    }

    @Test
    void exigeLogin() throws Exception {
        mockMvc.perform(get("/api/materiais/fundamentos/iniciante")).andExpect(status().isUnauthorized());
    }
}
