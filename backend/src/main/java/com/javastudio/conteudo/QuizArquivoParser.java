package com.javastudio.conteudo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class QuizArquivoParser {

    public static final Set<String> LETRAS = Set.of("A", "B", "C", "D");
    private static final String SEPARADOR_DE_BLOCOS = "(?m)^---\\s*$";

    private QuizArquivoParser() {
    }

    public static List<PerguntaArquivo> parsear(String conteudo) {
        List<PerguntaArquivo> perguntas = new ArrayList<>();
        for (String bloco : RecursoTexto.removerMarcaDeOrdem(conteudo).split(SEPARADOR_DE_BLOCOS)) {
            if (!bloco.isBlank()) {
                perguntas.add(parsearBloco(bloco, perguntas.size() + 1));
            }
        }
        return perguntas;
    }

    private static PerguntaArquivo parsearBloco(String bloco, int posicao) {
        String enunciado = null;
        String respostaCorreta = null;
        String explicacao = null;
        Map<String, String> alternativas = new LinkedHashMap<>();
        for (String linhaBruta : bloco.split("\\R")) {
            String linha = linhaBruta.trim();
            if (linha.length() < 2 || linha.charAt(1) != ':') {
                continue;
            }
            String chave = linha.substring(0, 1).toUpperCase();
            String valor = linha.substring(2).trim();
            switch (chave) {
                case "P" -> enunciado = valor;
                case "R" -> respostaCorreta = valor.toUpperCase();
                case "E" -> explicacao = valor;
                default -> {
                    if (LETRAS.contains(chave)) {
                        alternativas.put(chave, valor);
                    }
                }
            }
        }
        if (enunciado == null || explicacao == null || alternativas.size() != LETRAS.size() || !LETRAS.contains(respostaCorreta)) {
            throw new IllegalStateException("Pergunta " + posicao + " do quiz está malformada.");
        }
        return new PerguntaArquivo(enunciado, alternativas, respostaCorreta, explicacao);
    }
}
