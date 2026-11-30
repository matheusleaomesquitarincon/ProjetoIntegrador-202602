package com.javastudio.app.dados;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.appcompat.app.AppCompatDelegate;

public class PreferenciasTema {

    private static final String ARQUIVO = "javastudio_preferencias";
    private static final String CHAVE_MODO_ESCURO = "modo_escuro";

    private final SharedPreferences preferencias;

    public PreferenciasTema(Context contexto) {
        preferencias = contexto.getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE);
    }

    public boolean modoEscuro() {
        return preferencias.getBoolean(CHAVE_MODO_ESCURO, false);
    }

    public void aplicar() {
        AppCompatDelegate.setDefaultNightMode(modoEscuro()
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO);
    }

    public void alternar() {
        preferencias.edit().putBoolean(CHAVE_MODO_ESCURO, !modoEscuro()).apply();
        aplicar();
    }
}
