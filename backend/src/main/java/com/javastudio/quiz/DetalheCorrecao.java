package com.javastudio.quiz;

import java.util.List;

public record DetalheCorrecao(Long perguntaId, String enunciado, List<AlternativaResponse> alternativas,
                              String respostaDada, String respostaCorreta, boolean correta, String explicacao) {

    static DetalheCorrecao de(RespostaQuiz resposta) {
        Pergunta pergunta = resposta.getPergunta();
        return new DetalheCorrecao(pergunta.getId(), pergunta.getEnunciado(),
                pergunta.getAlternativas().stream().map(AlternativaResponse::de).toList(),
                resposta.getRespostaDada(), pergunta.getRespostaCorreta(), resposta.isCorreta(), pergunta.getExplicacao());
    }
}
