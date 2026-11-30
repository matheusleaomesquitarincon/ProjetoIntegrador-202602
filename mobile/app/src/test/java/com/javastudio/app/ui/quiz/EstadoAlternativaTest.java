package com.javastudio.app.ui.quiz;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class EstadoAlternativaTest {

    @Test
    public void corretaSempreVerdeEscolhidaErradaEmTerracota() {
        assertEquals(EstadoAlternativa.CORRETA, EstadoAlternativa.naCorrecao("B", "B", "A"));
        assertEquals(EstadoAlternativa.ERRADA, EstadoAlternativa.naCorrecao("A", "B", "A"));
        assertEquals(EstadoAlternativa.NORMAL, EstadoAlternativa.naCorrecao("C", "B", "A"));
        assertEquals(EstadoAlternativa.CORRETA, EstadoAlternativa.naCorrecao("B", "B", "B"));
        assertEquals(EstadoAlternativa.NORMAL, EstadoAlternativa.naCorrecao("A", "B", null));
    }
}
