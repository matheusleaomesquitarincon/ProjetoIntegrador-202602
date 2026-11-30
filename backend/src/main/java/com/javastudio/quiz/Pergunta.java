package com.javastudio.quiz;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pergunta")
public class Pergunta {

    @Id
    private Long id;

    @Column(nullable = false)
    private String topico;

    @Column(nullable = false)
    private String dificuldade;

    @Column(nullable = false)
    private int ordem;

    @Column(nullable = false)
    private String enunciado;

    @Column(name = "resposta_correta", nullable = false, length = 1)
    private String respostaCorreta;

    @Column(nullable = false)
    private String explicacao;

    @OneToMany(mappedBy = "pergunta")
    @OrderBy("letra")
    private List<Alternativa> alternativas = new ArrayList<>();

    protected Pergunta() {
    }

    public boolean acertou(String resposta) {
        return respostaCorreta.equals(resposta);
    }

    public Long getId() {
        return id;
    }

    public String getTopico() {
        return topico;
    }

    public String getDificuldade() {
        return dificuldade;
    }

    public int getOrdem() {
        return ordem;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public String getRespostaCorreta() {
        return respostaCorreta;
    }

    public String getExplicacao() {
        return explicacao;
    }

    public List<Alternativa> getAlternativas() {
        return alternativas;
    }
}
