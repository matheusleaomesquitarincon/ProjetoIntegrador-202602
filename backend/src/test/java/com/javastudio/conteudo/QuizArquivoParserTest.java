package com.javastudio.conteudo;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QuizArquivoParserTest {

    @Test
    void parseiaBlocosSeparadosPorTracos() {
        String arquivo = """
                ﻿P: Pergunta um?
                A: alfa
                B: beta
                C: gama
                D: delta
                R: c
                E: Porque sim.
                ---
                P: Pergunta dois?
                A: 1
                B: 2
                C: 3
                D: 4
                R: A
                E: Explicação dois.
                ---
                """;

        List<PerguntaArquivo> perguntas = QuizArquivoParser.parsear(arquivo);

        assertThat(perguntas).hasSize(2);
        assertThat(perguntas.get(0).enunciado()).isEqualTo("Pergunta um?");
        assertThat(perguntas.get(0).respostaCorreta()).isEqualTo("C");
        assertThat(perguntas.get(0).alternativas()).containsExactly(
                java.util.Map.entry("A", "alfa"), java.util.Map.entry("B", "beta"),
                java.util.Map.entry("C", "gama"), java.util.Map.entry("D", "delta"));
        assertThat(perguntas.get(1).explicacao()).isEqualTo("Explicação dois.");
    }

    @Test
    void falhaQuandoFaltaAlternativa() {
        String arquivo = """
                P: Incompleta?
                A: 1
                B: 2
                C: 3
                R: A
                E: x
                """;

        assertThatThrownBy(() -> QuizArquivoParser.parsear(arquivo))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Pergunta 1");
    }

    @Test
    void todosOsArquivosDoRepositorioSaoValidos() {
        for (String topico : Catalogo.TOPICOS) {
            for (String dificuldade : Catalogo.DIFICULDADES) {
                String caminho = "conteudo/quiz/%s/%s.txt".formatted(topico, dificuldade);
                assertThat(QuizArquivoParser.parsear(RecursoTexto.ler(caminho))).as(caminho).hasSize(5);
            }
        }
    }
}
