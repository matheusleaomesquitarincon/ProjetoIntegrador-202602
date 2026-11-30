package com.javastudio.app.ui;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class TextoExibicaoTest {

    @Test
    public void inicialEhPrimeiraLetraMaiuscula() {
        assertEquals("A", TextoExibicao.inicial("ana@exemplo.com"));
        assertEquals("?", TextoExibicao.inicial(""));
        assertEquals("?", TextoExibicao.inicial(null));
    }

    @Test
    public void previaJuntaLinhasEEspacos() {
        assertEquals("Classe é o molde; objeto é a instância.", TextoExibicao.previa("  Classe é o molde;\n\nobjeto é   a instância.  "));
        assertEquals("", TextoExibicao.previa(null));
    }
}
