package com.javastudio.app.dados;

import static org.junit.Assert.assertEquals;

import com.javastudio.app.R;
import org.junit.Test;

public class CatalogoTest {

    @Test
    public void temCincoTopicosETresDificuldadesNaOrdemDoBackend() {
        assertEquals(5, Catalogo.TOPICOS.size());
        assertEquals("fundamentos", Catalogo.TOPICOS.get(0).chave());
        assertEquals("spring", Catalogo.TOPICOS.get(4).chave());
        assertEquals(3, Catalogo.DIFICULDADES.size());
        assertEquals("avancado", Catalogo.DIFICULDADES.get(2).chave());
    }

    @Test
    public void buscaPorChaveComPadraoParaChaveDesconhecida() {
        assertEquals(R.string.topico_orientacao_objetos_curto, Catalogo.topico("orientacao-a-objetos").nomeCurto());
        assertEquals("fundamentos", Catalogo.topico("kotlin").chave());
        assertEquals(R.string.dificuldade_intermediario, Catalogo.dificuldade("intermediario").nome());
        assertEquals("iniciante", Catalogo.dificuldade("expert").chave());
    }
}
