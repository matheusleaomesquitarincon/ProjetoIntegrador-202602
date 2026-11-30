package com.javastudio;

import com.javastudio.material.MaterialRepository;
import com.javastudio.quiz.PerguntaRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

class ConteudoImportadoTest extends TesteDeIntegracao {

    @Autowired
    private MaterialRepository materialRepository;

    @Autowired
    private PerguntaRepository perguntaRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void importaTodosOsMateriaisEPerguntas() {
        assertThat(materialRepository.count()).isEqualTo(15);
        assertThat(perguntaRepository.count()).isEqualTo(75);
        assertThat(jdbcTemplate.queryForObject("select count(*) from alternativa", Integer.class)).isEqualTo(300);
    }

    @Test
    void distribuiRespostasCorretasEntreTodasAsLetras() {
        List<String> letras = jdbcTemplate.queryForList(
                "select distinct resposta_correta from pergunta order by 1", String.class);
        assertThat(letras).containsExactly("A", "B", "C", "D");
    }

    @Test
    void removeMarcaDeOrdemDeBytesDosMateriais() {
        Integer comMarca = jdbcTemplate.queryForObject(
                "select count(*) from material where left(conteudo, 1) = chr(65279)", Integer.class);
        assertThat(comMarca).isZero();
    }
}
