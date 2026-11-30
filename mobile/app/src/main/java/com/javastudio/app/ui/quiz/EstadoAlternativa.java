package com.javastudio.app.ui.quiz;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import com.javastudio.app.R;

public enum EstadoAlternativa {
    NORMAL(R.drawable.fundo_alternativa, R.drawable.circulo_letra, R.color.verde_texto),
    MARCADA(R.drawable.fundo_alternativa_marcada, R.drawable.circulo_letra_marcada, R.color.branco),
    CORRETA(R.drawable.fundo_alternativa_marcada, R.drawable.circulo_letra_marcada, R.color.branco),
    ERRADA(R.drawable.fundo_alternativa_errada, R.drawable.circulo_letra_errada, R.color.branco);

    @DrawableRes
    final int fundo;
    @DrawableRes
    final int circulo;
    @ColorRes
    final int corLetra;

    EstadoAlternativa(@DrawableRes int fundo, @DrawableRes int circulo, @ColorRes int corLetra) {
        this.fundo = fundo;
        this.circulo = circulo;
        this.corLetra = corLetra;
    }

    public static EstadoAlternativa naCorrecao(String letra, String respostaCorreta, String respostaDada) {
        if (letra.equals(respostaCorreta)) {
            return CORRETA;
        }
        return letra.equals(respostaDada) ? ERRADA : NORMAL;
    }
}
