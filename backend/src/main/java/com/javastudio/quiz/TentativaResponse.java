package com.javastudio.quiz;

import java.time.Instant;

public record TentativaResponse(String topico, String dificuldade, int acertos, int total, int pontosGanhos, Instant data) {

    static TentativaResponse de(ResultadoQuiz resultado) {
        return new TentativaResponse(resultado.getTopico(), resultado.getDificuldade(), resultado.getAcertos(),
                resultado.getTotal(), resultado.getPontosGanhos(), resultado.getRealizadoEm());
    }
}
