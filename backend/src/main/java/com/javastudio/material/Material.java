package com.javastudio.material;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "material")
public class Material {

    @Id
    private Long id;

    @Column(nullable = false)
    private String topico;

    @Column(nullable = false)
    private String dificuldade;

    @Column(nullable = false)
    private String conteudo;

    protected Material() {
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

    public String getConteudo() {
        return conteudo;
    }
}
