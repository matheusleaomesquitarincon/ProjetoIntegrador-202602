package com.javastudio.quiz;

public record AlternativaResponse(String letra, String texto) {

    static AlternativaResponse de(Alternativa alternativa) {
        return new AlternativaResponse(alternativa.getLetra(), alternativa.getTexto());
    }
}
