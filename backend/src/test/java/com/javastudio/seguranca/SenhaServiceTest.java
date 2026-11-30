package com.javastudio.seguranca;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SenhaServiceTest {

    private static final String HASH_GERADO_PELO_MVP =
            "120000:LOxhTEwTKA7DWc/rBsRmXA==:1/D6Gh61ggmt7ODrOFSIFZrjhKWPvltjAfUu8oFjYgY=";

    private final SenhaService senhaService = new SenhaService();

    @Test
    void verificaSenhaComHashGeradoPorEleMesmo() {
        String hash = senhaService.gerarHash("minhaSenha123");

        assertThat(hash).startsWith("120000:");
        assertThat(senhaService.verificar("minhaSenha123", hash)).isTrue();
        assertThat(senhaService.verificar("outraSenha123", hash)).isFalse();
    }

    @Test
    void geraSaltsDiferentesParaAMesmaSenha() {
        assertThat(senhaService.gerarHash("mesmaSenha123")).isNotEqualTo(senhaService.gerarHash("mesmaSenha123"));
    }

    @Test
    void aceitaHashNoFormatoDoMvp() {
        assertThat(senhaService.verificar("senhaDoMvp123", HASH_GERADO_PELO_MVP)).isTrue();
        assertThat(senhaService.verificar("senhaErrada123", HASH_GERADO_PELO_MVP)).isFalse();
    }

    @Test
    void recusaHashMalformado() {
        assertThat(senhaService.verificar("qualquer", "lixo")).isFalse();
    }
}
