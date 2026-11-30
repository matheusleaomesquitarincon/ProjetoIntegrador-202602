package com.javastudio.app.ui.auth;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.javastudio.app.R;
import org.junit.Test;

public class ValidadorCadastroTest {

    @Test
    public void aceitaDadosValidos() {
        assertNull(ValidadorCadastro.validar("  Ana@Exemplo.com ", "senha123", "senha123"));
    }

    @Test
    public void recusaEmailInvalido() {
        ValidadorCadastro.Problema problema = ValidadorCadastro.validar("ana@", "senha123", "senha123");
        assertEquals(ValidadorCadastro.Campo.EMAIL, problema.campo());
        assertEquals(R.string.erro_email_invalido, problema.mensagem());
    }

    @Test
    public void recusaSenhaCurta() {
        ValidadorCadastro.Problema problema = ValidadorCadastro.validar("ana@exemplo.com", "1234567", "1234567");
        assertEquals(ValidadorCadastro.Campo.SENHA, problema.campo());
        assertEquals(R.string.erro_senha_curta, problema.mensagem());
    }

    @Test
    public void recusaConfirmacaoDiferente() {
        ValidadorCadastro.Problema problema = ValidadorCadastro.validar("ana@exemplo.com", "senha123", "senha124");
        assertEquals(ValidadorCadastro.Campo.CONFIRMACAO, problema.campo());
        assertEquals(R.string.erro_senhas_diferentes, problema.mensagem());
    }

    @Test
    public void normalizaEmail() {
        assertEquals("ana@exemplo.com", ValidadorCadastro.normalizarEmail("  ANA@Exemplo.COM "));
        assertEquals("", ValidadorCadastro.normalizarEmail(null));
    }
}
