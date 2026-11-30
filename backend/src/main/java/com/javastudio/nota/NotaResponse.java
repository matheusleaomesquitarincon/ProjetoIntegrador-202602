package com.javastudio.nota;

import java.time.Instant;

public record NotaResponse(Long id, String titulo, String conteudo, Instant atualizadaEm) {

    static NotaResponse de(Nota nota) {
        return new NotaResponse(nota.getId(), nota.getTitulo(), nota.getConteudo(), nota.getAtualizadaEm());
    }
}
