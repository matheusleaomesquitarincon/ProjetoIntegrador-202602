package com.javastudio.quiz;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "alternativa")
public class Alternativa {

    @Id
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pergunta_id", nullable = false)
    private Pergunta pergunta;

    @Column(nullable = false, length = 1)
    private String letra;

    @Column(nullable = false)
    private String texto;

    protected Alternativa() {
    }

    public Long getId() {
        return id;
    }

    public String getLetra() {
        return letra;
    }

    public String getTexto() {
        return texto;
    }
}
