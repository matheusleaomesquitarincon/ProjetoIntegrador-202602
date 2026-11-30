package com.javastudio.app.ui;

import android.view.View;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import com.google.android.material.snackbar.Snackbar;
import com.javastudio.app.R;

public final class Aviso {

    private Aviso() {
    }

    public static void mostrar(View raiz, @StringRes int mensagem, View ancora) {
        mostrar(raiz, raiz.getContext().getString(mensagem), ancora);
    }

    public static void mostrar(View raiz, CharSequence mensagem, View ancora) {
        Snackbar aviso = Snackbar.make(raiz, mensagem, Snackbar.LENGTH_LONG)
                .setBackgroundTint(ContextCompat.getColor(raiz.getContext(), R.color.aviso_fundo))
                .setTextColor(ContextCompat.getColor(raiz.getContext(), R.color.branco));
        if (ancora != null) {
            aviso.setAnchorView(ancora);
        }
        aviso.show();
    }
}
