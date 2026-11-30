package com.javastudio.quiz;

import jakarta.validation.constraints.NotNull;
import java.util.Map;

public record CorrecaoRequest(@NotNull(message = "Informe as respostas.") Map<Long, String> respostas) {
}
