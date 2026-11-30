package com.javastudio;

import com.fasterxml.jackson.databind.JsonNode;
import com.javastudio.quiz.Pergunta;
import com.javastudio.quiz.PerguntaRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class QuizIntegracaoTest extends TesteDeIntegracao {

    @Autowired
    private PerguntaRepository perguntaRepository;

    @Test
    void listaPerguntasSemGabarito() throws Exception {
        String token = novoUsuarioLogado();
        JsonNode perguntas = lerJson(mockMvc.perform(get("/api/quiz/collections/intermediario").header(AUTORIZACAO, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[0].alternativas", hasSize(4)))
                .andExpect(jsonPath("$[0].alternativas[0].letra").value("A"))
                .andReturn());
        assertThat(perguntas.toString()).doesNotContain("respostaCorreta", "explicacao");
    }

    @Test
    void corrigePontuaEGravaHistorico() throws Exception {
        String token = novoUsuarioLogado();
        List<Pergunta> perguntas = perguntaRepository.findByTopicoAndDificuldadeOrderByOrdem("fundamentos", "iniciante");
        String primeiraCorreta = perguntas.get(0).getRespostaCorreta();
        String segundaErrada = letraErrada(perguntas.get(1));
        Map<String, String> respostas = new HashMap<>();
        respostas.put(perguntas.get(0).getId().toString(), primeiraCorreta.toLowerCase());
        respostas.put(perguntas.get(1).getId().toString(), segundaErrada);

        mockMvc.perform(post("/api/quiz/fundamentos/iniciante/corrigir")
                        .header(AUTORIZACAO, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("respostas", respostas))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.acertos").value(1))
                .andExpect(jsonPath("$.total").value(5))
                .andExpect(jsonPath("$.pontosGanhos").value(10))
                .andExpect(jsonPath("$.pontuacaoTotal").value(10))
                .andExpect(jsonPath("$.detalhes", hasSize(5)))
                .andExpect(jsonPath("$.detalhes[0].respostaDada").value(primeiraCorreta))
                .andExpect(jsonPath("$.detalhes[0].respostaCorreta").value(primeiraCorreta))
                .andExpect(jsonPath("$.detalhes[0].correta").value(true))
                .andExpect(jsonPath("$.detalhes[0].explicacao").isNotEmpty())
                .andExpect(jsonPath("$.detalhes[1].respostaDada").value(segundaErrada))
                .andExpect(jsonPath("$.detalhes[1].correta").value(false))
                .andExpect(jsonPath("$.detalhes[2].respostaDada").doesNotExist());

        mockMvc.perform(post("/api/quiz/fundamentos/iniciante/corrigir")
                        .header(AUTORIZACAO, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("respostas", Map.of(perguntas.get(0).getId().toString(), primeiraCorreta)))))
                .andExpect(jsonPath("$.pontuacaoTotal").value(20));

        mockMvc.perform(get("/api/quiz/pontuacao").header(AUTORIZACAO, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pontuacaoTotal").value(20))
                .andExpect(jsonPath("$.tentativas", hasSize(2)))
                .andExpect(jsonPath("$.tentativas[0].topico").value("fundamentos"))
                .andExpect(jsonPath("$.tentativas[0].acertos").value(1))
                .andExpect(jsonPath("$.tentativas[0].data").isNotEmpty());

        mockMvc.perform(get("/api/auth/me").header(AUTORIZACAO, bearer(token)))
                .andExpect(jsonPath("$.pontuacaoTotal").value(20));
    }

    @Test
    void pontuacaoEhIsoladaPorUsuario() throws Exception {
        String token = novoUsuarioLogado();
        mockMvc.perform(get("/api/quiz/pontuacao").header(AUTORIZACAO, bearer(token)))
                .andExpect(jsonPath("$.pontuacaoTotal").value(0))
                .andExpect(jsonPath("$.tentativas", hasSize(0)));
    }

    @Test
    void respondeNaoEncontradoParaQuizInexistente() throws Exception {
        String token = novoUsuarioLogado();
        mockMvc.perform(get("/api/quiz/fundamentos/expert").header(AUTORIZACAO, bearer(token)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Quiz não encontrado."));
    }

    @Test
    void exigeRespostasNoCorpo() throws Exception {
        String token = novoUsuarioLogado();
        mockMvc.perform(post("/api/quiz/fundamentos/iniciante/corrigir")
                        .header(AUTORIZACAO, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Informe as respostas."));
    }

    private String letraErrada(Pergunta pergunta) {
        return List.of("A", "B", "C", "D").stream()
                .filter(letra -> !letra.equals(pergunta.getRespostaCorreta()))
                .findFirst()
                .orElseThrow();
    }
}
