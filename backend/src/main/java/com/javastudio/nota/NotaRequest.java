package com.javastudio.nota;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NotaRequest(
        @NotBlank(message = "O título da nota é obrigatório.")
        @Size(max = 200, message = "O título deve ter no máximo 200 caracteres.")
        String titulo,
        @NotBlank(message = "O conteúdo da nota é obrigatório.")
        String conteudo) {
}
