package com.javastudio.conteudo;

import java.util.Map;

public record PerguntaArquivo(String enunciado, Map<String, String> alternativas, String respostaCorreta, String explicacao) {
}
