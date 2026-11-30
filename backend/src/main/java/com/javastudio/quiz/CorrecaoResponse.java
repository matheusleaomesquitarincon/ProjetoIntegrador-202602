package com.javastudio.quiz;

import java.util.List;

public record CorrecaoResponse(int acertos, int total, int pontosGanhos, int pontuacaoTotal, List<DetalheCorrecao> detalhes) {
}
