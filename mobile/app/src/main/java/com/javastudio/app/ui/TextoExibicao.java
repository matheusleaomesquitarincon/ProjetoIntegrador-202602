package com.javastudio.app.ui;

import java.util.Locale;

public final class TextoExibicao {

    private TextoExibicao() {
    }

    public static String inicial(String email) {
        if (email == null || email.isBlank()) {
            return "?";
        }
        return email.trim().substring(0, 1).toUpperCase(Locale.ROOT);
    }

    public static String previa(String conteudo) {
        if (conteudo == null) {
            return "";
        }
        return conteudo.trim().replaceAll("\\s+", " ");
    }
}
