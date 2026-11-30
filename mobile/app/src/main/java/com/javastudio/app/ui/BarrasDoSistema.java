package com.javastudio.app.ui;

import android.view.View;
import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public final class BarrasDoSistema {

    private BarrasDoSistema() {
    }

    public static void ajustar(ComponentActivity atividade, View raiz) {
        aplicar(atividade, raiz, true);
    }

    public static void ajustarSemBase(ComponentActivity atividade, View raiz) {
        aplicar(atividade, raiz, false);
    }

    private static void aplicar(ComponentActivity atividade, View raiz, boolean incluirBase) {
        EdgeToEdge.enable(atividade);
        int esquerda = raiz.getPaddingLeft();
        int topo = raiz.getPaddingTop();
        int direita = raiz.getPaddingRight();
        int base = raiz.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(raiz, (visao, recuos) -> {
            Insets barras = recuos.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            visao.setPadding(esquerda + barras.left, topo + barras.top, direita + barras.right,
                    base + (incluirBase ? barras.bottom : 0));
            return incluirBase ? WindowInsetsCompat.CONSUMED : recuos;
        });
    }
}
