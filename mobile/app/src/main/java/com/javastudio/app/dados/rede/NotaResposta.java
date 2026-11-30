package com.javastudio.app.dados.rede;

import java.util.Objects;

public class NotaResposta {

    private long id;
    private String titulo;
    private String conteudo;
    private String atualizadaEm;

    public long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getConteudo() {
        return conteudo;
    }

    public String getAtualizadaEm() {
        return atualizadaEm;
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof NotaResposta nota)) {
            return false;
        }
        return id == nota.id && Objects.equals(titulo, nota.titulo) && Objects.equals(conteudo, nota.conteudo)
                && Objects.equals(atualizadaEm, nota.atualizadaEm);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, titulo, conteudo, atualizadaEm);
    }
}
