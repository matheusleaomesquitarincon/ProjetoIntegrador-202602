package com.javastudio.app.dados;

import androidx.annotation.StringRes;
import com.javastudio.app.R;
import java.util.List;

public final class Catalogo {

    public record Topico(String chave, @StringRes int nome, @StringRes int nomeCurto) {
    }

    public record Dificuldade(String chave, @StringRes int nome) {
    }

    public static final List<Topico> TOPICOS = List.of(
            new Topico("fundamentos", R.string.topico_fundamentos, R.string.topico_fundamentos),
            new Topico("orientacao-a-objetos", R.string.topico_orientacao_objetos, R.string.topico_orientacao_objetos_curto),
            new Topico("collections", R.string.topico_collections, R.string.topico_collections),
            new Topico("excecoes", R.string.topico_excecoes, R.string.topico_excecoes),
            new Topico("spring", R.string.topico_spring, R.string.topico_spring));

    public static final List<Dificuldade> DIFICULDADES = List.of(
            new Dificuldade("iniciante", R.string.dificuldade_iniciante),
            new Dificuldade("intermediario", R.string.dificuldade_intermediario),
            new Dificuldade("avancado", R.string.dificuldade_avancado));

    private Catalogo() {
    }

    public static Topico topico(String chave) {
        return TOPICOS.stream().filter(topico -> topico.chave().equals(chave)).findFirst().orElse(TOPICOS.get(0));
    }

    public static Dificuldade dificuldade(String chave) {
        return DIFICULDADES.stream().filter(nivel -> nivel.chave().equals(chave)).findFirst().orElse(DIFICULDADES.get(0));
    }
}
