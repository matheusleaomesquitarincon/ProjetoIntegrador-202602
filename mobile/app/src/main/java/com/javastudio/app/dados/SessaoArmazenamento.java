package com.javastudio.app.dados;

import android.content.Context;
import android.content.SharedPreferences;

public class SessaoArmazenamento {

    private static final String ARQUIVO = "javastudio_sessao";
    private static final String CHAVE_TOKEN = "token";
    private static final String CHAVE_EMAIL = "email";

    private final SharedPreferences preferencias;

    public SessaoArmazenamento(Context contexto) {
        preferencias = contexto.getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE);
    }

    public void salvar(String token, String email) {
        preferencias.edit().putString(CHAVE_TOKEN, token).putString(CHAVE_EMAIL, email).apply();
    }

    public String token() {
        return preferencias.getString(CHAVE_TOKEN, null);
    }

    public String email() {
        return preferencias.getString(CHAVE_EMAIL, "");
    }

    public boolean estaLogado() {
        return token() != null;
    }

    public void limpar() {
        preferencias.edit().clear().apply();
    }
}
