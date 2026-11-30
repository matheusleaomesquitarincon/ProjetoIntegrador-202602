package com.javastudio.app.ui.quiz;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class RespostasQuiz {

    private final Map<Long, String> escolhidas = new HashMap<>();

    public void marcar(long perguntaId, String letra) {
        escolhidas.put(perguntaId, letra);
    }

    public String escolhida(long perguntaId) {
        return escolhidas.get(perguntaId);
    }

    public int respondidas() {
        return escolhidas.size();
    }

    public boolean completas(Collection<Long> perguntaIds) {
        return !perguntaIds.isEmpty() && escolhidas.keySet().containsAll(perguntaIds);
    }

    public Map<Long, String> paraEnvio() {
        return new HashMap<>(escolhidas);
    }

    public void restaurar(Map<Long, String> anteriores) {
        escolhidas.clear();
        escolhidas.putAll(anteriores);
    }
}
