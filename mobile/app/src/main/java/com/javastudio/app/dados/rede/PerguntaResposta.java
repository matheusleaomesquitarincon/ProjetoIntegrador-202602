package com.javastudio.app.dados.rede;

import java.util.List;

public class PerguntaResposta {

    private long id;
    private String enunciado;
    private List<AlternativaResposta> alternativas;

    public long getId() {
        return id;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public List<AlternativaResposta> getAlternativas() {
        return alternativas;
    }
}
