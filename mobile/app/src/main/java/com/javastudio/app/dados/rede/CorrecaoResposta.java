package com.javastudio.app.dados.rede;

import java.util.List;

public class CorrecaoResposta {

    private int acertos;
    private int total;
    private int pontosGanhos;
    private int pontuacaoTotal;
    private List<DetalheCorrecao> detalhes;

    public int getAcertos() {
        return acertos;
    }

    public int getTotal() {
        return total;
    }

    public int getPontosGanhos() {
        return pontosGanhos;
    }

    public int getPontuacaoTotal() {
        return pontuacaoTotal;
    }

    public List<DetalheCorrecao> getDetalhes() {
        return detalhes;
    }
}
