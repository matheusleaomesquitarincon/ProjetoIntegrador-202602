package com.javastudio.app.ui.auth;

import androidx.annotation.StringRes;
import com.javastudio.app.R;
import java.util.Locale;
import java.util.regex.Pattern;

public final class ValidadorCadastro {

    public static final int TAMANHO_MINIMO_SENHA = 8;
    private static final Pattern FORMATO_EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    public enum Campo { EMAIL, SENHA, CONFIRMACAO }

    public record Problema(Campo campo, @StringRes int mensagem) {
    }

    private ValidadorCadastro() {
    }

    public static String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    public static Problema validar(String email, String senha, String confirmacao) {
        if (!FORMATO_EMAIL.matcher(normalizarEmail(email)).matches()) {
            return new Problema(Campo.EMAIL, R.string.erro_email_invalido);
        }
        if (senha == null || senha.length() < TAMANHO_MINIMO_SENHA) {
            return new Problema(Campo.SENHA, R.string.erro_senha_curta);
        }
        if (!senha.equals(confirmacao)) {
            return new Problema(Campo.CONFIRMACAO, R.string.erro_senhas_diferentes);
        }
        return null;
    }
}
