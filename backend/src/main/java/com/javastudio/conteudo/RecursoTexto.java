package com.javastudio.conteudo;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

public final class RecursoTexto {

    private static final char MARCA_DE_ORDEM_DE_BYTES = '﻿';

    private RecursoTexto() {
    }

    public static String ler(String caminho) {
        try (InputStream entrada = RecursoTexto.class.getClassLoader().getResourceAsStream(caminho)) {
            if (entrada == null) {
                throw new IllegalStateException("Conteúdo não encontrado: " + caminho);
            }
            return removerMarcaDeOrdem(new String(entrada.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException excecao) {
            throw new UncheckedIOException("Não foi possível ler " + caminho, excecao);
        }
    }

    public static String removerMarcaDeOrdem(String texto) {
        return !texto.isEmpty() && texto.charAt(0) == MARCA_DE_ORDEM_DE_BYTES ? texto.substring(1) : texto;
    }
}
