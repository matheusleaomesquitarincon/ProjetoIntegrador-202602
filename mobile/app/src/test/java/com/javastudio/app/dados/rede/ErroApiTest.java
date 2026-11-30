package com.javastudio.app.dados.rede;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ErroApiTest {

    @Test
    public void usaMensagemDoBackend() {
        assertEquals("E-mail ou senha inválidos.", ErroApi.mensagem(401, "{\"erro\":\"E-mail ou senha inválidos.\"}"));
    }

    @Test
    public void usaMensagemGenericaQuandoCorpoNaoEhJson() {
        assertEquals("Erro 502 ao falar com o servidor.", ErroApi.mensagem(502, "<html>Bad gateway</html>"));
    }

    @Test
    public void usaMensagemGenericaQuandoNaoHaCampoErro() {
        assertEquals("Erro 500 ao falar com o servidor.", ErroApi.mensagem(500, "{}"));
        assertEquals("Erro 500 ao falar com o servidor.", ErroApi.mensagem(500, ""));
    }
}
