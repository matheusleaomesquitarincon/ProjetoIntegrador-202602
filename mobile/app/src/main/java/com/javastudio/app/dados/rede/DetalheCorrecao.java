package com.javastudio.app.dados.rede;

import java.util.List;

public class DetalheCorrecao {

    private long perguntaId;
    private String enunciado;
    private List<AlternativaResposta> alternativas;
    private String respostaDada;
    private String respostaCorreta;
    private boolean correta;
    private String explicacao;

    public long getPerguntaId() {
        return perguntaId;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public List<AlternativaResposta> getAlternativas() {
        return alternativas;
    }

    public String getRespostaDada() {
        return respostaDada;
    }

    public String getRespostaCorreta() {
        return respostaCorreta;
    }

    public boolean isCorreta() {
        return correta;
    }

    public String getExplicacao() {
        return explicacao;
    }
}
