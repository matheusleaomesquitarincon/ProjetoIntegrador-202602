package com.javastudio.app.dados.rede;

import java.util.Map;

public class CorrecaoRequisicao {

    private final Map<Long, String> respostas;

    public CorrecaoRequisicao(Map<Long, String> respostas) {
        this.respostas = respostas;
    }
}
