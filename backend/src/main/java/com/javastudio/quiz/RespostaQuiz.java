package com.javastudio.quiz;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "resposta_quiz")
public class RespostaQuiz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resultado_id", nullable = false)
    private ResultadoQuiz resultado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pergunta_id", nullable = false)
    private Pergunta pergunta;

    @Column(name = "resposta_dada", length = 1)
    private String respostaDada;

    @Column(nullable = false)
    private boolean correta;

    protected RespostaQuiz() {
    }

    RespostaQuiz(ResultadoQuiz resultado, Pergunta pergunta, String respostaDada, boolean correta) {
        this.resultado = resultado;
        this.pergunta = pergunta;
        this.respostaDada = respostaDada;
        this.correta = correta;
    }

    public Long getId() {
        return id;
    }

    public Pergunta getPergunta() {
        return pergunta;
    }

    public String getRespostaDada() {
        return respostaDada;
    }

    public boolean isCorreta() {
        return correta;
    }
}
