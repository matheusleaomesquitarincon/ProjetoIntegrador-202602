package com.javastudio.app.ui.quiz;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.Test;

public class RespostasQuizTest {

    @Test
    public void contaRespondidasETrocaDeResposta() {
        RespostasQuiz respostas = new RespostasQuiz();
        respostas.marcar(10L, "A");
        respostas.marcar(10L, "C");
        respostas.marcar(11L, "B");
        assertEquals(2, respostas.respondidas());
        assertEquals("C", respostas.escolhida(10L));
        assertEquals(Map.of(10L, "C", 11L, "B"), respostas.paraEnvio());
    }

    @Test
    public void soFicaCompletaComTodasAsPerguntasRespondidas() {
        RespostasQuiz respostas = new RespostasQuiz();
        List<Long> perguntas = List.of(1L, 2L, 3L);
        assertFalse(respostas.completas(perguntas));
        respostas.marcar(1L, "A");
        respostas.marcar(2L, "B");
        assertFalse(respostas.completas(perguntas));
        respostas.marcar(3L, "D");
        assertTrue(respostas.completas(perguntas));
        assertFalse(respostas.completas(List.of()));
    }

    @Test
    public void restauraRespostasSalvas() {
        RespostasQuiz respostas = new RespostasQuiz();
        respostas.marcar(1L, "A");
        respostas.restaurar(Map.of(5L, "B"));
        assertEquals(1, respostas.respondidas());
        assertEquals("B", respostas.escolhida(5L));
    }
}
