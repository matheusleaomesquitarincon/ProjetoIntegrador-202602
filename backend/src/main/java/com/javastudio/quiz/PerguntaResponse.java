package com.javastudio.quiz;

import java.util.List;

public record PerguntaResponse(Long id, String enunciado, List<AlternativaResponse> alternativas) {

    static PerguntaResponse de(Pergunta pergunta) {
        return new PerguntaResponse(pergunta.getId(), pergunta.getEnunciado(),
                pergunta.getAlternativas().stream().map(AlternativaResponse::de).toList());
    }
}
