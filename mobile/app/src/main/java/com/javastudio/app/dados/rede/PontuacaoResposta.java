package com.javastudio.app.dados.rede;

import java.util.List;

public class PontuacaoResposta {

    private int pontuacaoTotal;
    private List<TentativaResposta> tentativas;

    public int getPontuacaoTotal() {
        return pontuacaoTotal;
    }

    public List<TentativaResposta> getTentativas() {
        return tentativas;
    }
}
