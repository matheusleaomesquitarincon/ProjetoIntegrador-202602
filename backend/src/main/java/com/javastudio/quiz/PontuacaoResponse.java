package com.javastudio.quiz;

import java.util.List;

public record PontuacaoResponse(int pontuacaoTotal, List<TentativaResponse> tentativas) {
}
