package com.javastudio;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class NotaIntegracaoTest extends TesteDeIntegracao {

    @Test
    void fazCrudCompletoDaPropriaNota() throws Exception {
        String token = novoUsuarioLogado();
        long id = criarNota(token, "  Streams  ", "map, filter e collect");

        mockMvc.perform(get("/api/notas/" + id).header(AUTORIZACAO, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Streams"))
                .andExpect(jsonPath("$.atualizadaEm").isNotEmpty());

        mockMvc.perform(put("/api/notas/" + id)
                        .header(AUTORIZACAO, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("titulo", "Streams API", "conteudo", "reduce também"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Streams API"))
                .andExpect(jsonPath("$.conteudo").value("reduce também"));

        mockMvc.perform(delete("/api/notas/" + id).header(AUTORIZACAO, bearer(token)))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/notas/" + id).header(AUTORIZACAO, bearer(token)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Nota não encontrada."));
    }

    @Test
    void listaSomenteNotasDoUsuarioDaMaisRecenteParaAMaisAntiga() throws Exception {
        String token = novoUsuarioLogado();
        String outroToken = novoUsuarioLogado();
        criarNota(token, "Primeira", "a");
        criarNota(token, "Segunda", "b");
        criarNota(outroToken, "De outra pessoa", "c");

        mockMvc.perform(get("/api/notas").header(AUTORIZACAO, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].titulo").value("Segunda"))
                .andExpect(jsonPath("$[1].titulo").value("Primeira"));
    }

    @Test
    void naoPermiteAcessarNotaDeOutroUsuario() throws Exception {
        String dono = novoUsuarioLogado();
        String intruso = novoUsuarioLogado();
        long id = criarNota(dono, "Privada", "segredo");

        mockMvc.perform(get("/api/notas/" + id).header(AUTORIZACAO, bearer(intruso)))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/api/notas/" + id)
                        .header(AUTORIZACAO, bearer(intruso))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("titulo", "x", "conteudo", "y"))))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/notas/" + id).header(AUTORIZACAO, bearer(intruso)))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/notas/" + id).header(AUTORIZACAO, bearer(dono)))
                .andExpect(status().isOk());
    }

    @Test
    void validaCamposObrigatorios() throws Exception {
        String token = novoUsuarioLogado();
        notaDeveFalhar(token, Map.of("titulo", "  ", "conteudo", "algo"), "O título da nota é obrigatório.");
        notaDeveFalhar(token, Map.of("titulo", "Algo", "conteudo", ""), "O conteúdo da nota é obrigatório.");
        notaDeveFalhar(token, Map.of("titulo", "x".repeat(201), "conteudo", "algo"), "O título deve ter no máximo 200 caracteres.");
    }

    @Test
    void recusaCorpoMalformado() throws Exception {
        String token = novoUsuarioLogado();
        mockMvc.perform(post("/api/notas")
                        .header(AUTORIZACAO, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalido"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Requisição inválida."));
    }

    private long criarNota(String token, String titulo, String conteudo) throws Exception {
        return lerJson(mockMvc.perform(post("/api/notas")
                        .header(AUTORIZACAO, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("titulo", titulo, "conteudo", conteudo))))
                .andExpect(status().isCreated())
                .andReturn()).get("id").asLong();
    }

    private void notaDeveFalhar(String token, Map<String, String> corpo, String erro) throws Exception {
        mockMvc.perform(post("/api/notas")
                        .header(AUTORIZACAO, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(corpo)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value(erro));
    }
}
