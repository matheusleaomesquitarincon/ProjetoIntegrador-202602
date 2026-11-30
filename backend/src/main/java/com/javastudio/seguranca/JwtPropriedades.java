package com.javastudio.seguranca;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("javastudio.jwt")
public record JwtPropriedades(String segredo, Duration expiracao) {

    private static final int TAMANHO_MINIMO_DO_SEGREDO = 32;

    public JwtPropriedades {
        if (segredo == null || segredo.getBytes(StandardCharsets.UTF_8).length < TAMANHO_MINIMO_DO_SEGREDO) {
            throw new IllegalStateException("javastudio.jwt.segredo precisa ter pelo menos 32 bytes.");
        }
        if (expiracao == null || expiracao.isNegative() || expiracao.isZero()) {
            throw new IllegalStateException("javastudio.jwt.expiracao precisa ser positiva.");
        }
    }
}
