package db.migration;

import com.javastudio.conteudo.Catalogo;
import com.javastudio.conteudo.PerguntaArquivo;
import com.javastudio.conteudo.QuizArquivoParser;
import com.javastudio.conteudo.RecursoTexto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V2__importar_conteudo extends BaseJavaMigration {

    private static final String INSERIR_MATERIAL =
            "INSERT INTO material (topico, dificuldade, conteudo) VALUES (?, ?, ?)";
    private static final String INSERIR_PERGUNTA =
            "INSERT INTO pergunta (topico, dificuldade, ordem, enunciado, resposta_correta, explicacao) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String INSERIR_ALTERNATIVA =
            "INSERT INTO alternativa (pergunta_id, letra, texto) VALUES (?, ?, ?)";

    @Override
    public void migrate(Context context) throws Exception {
        Connection conexao = context.getConnection();
        try (PreparedStatement material = conexao.prepareStatement(INSERIR_MATERIAL);
             PreparedStatement pergunta = conexao.prepareStatement(INSERIR_PERGUNTA, new String[] {"id"});
             PreparedStatement alternativa = conexao.prepareStatement(INSERIR_ALTERNATIVA)) {
            for (String topico : Catalogo.TOPICOS) {
                for (String dificuldade : Catalogo.DIFICULDADES) {
                    importarMaterial(material, topico, dificuldade);
                    importarQuiz(pergunta, alternativa, topico, dificuldade);
                }
            }
        }
    }

    private void importarMaterial(PreparedStatement material, String topico, String dificuldade) throws SQLException {
        material.setString(1, topico);
        material.setString(2, dificuldade);
        material.setString(3, RecursoTexto.ler("conteudo/materiais/%s/%s.md".formatted(topico, dificuldade)));
        material.executeUpdate();
    }

    private void importarQuiz(PreparedStatement pergunta, PreparedStatement alternativa, String topico, String dificuldade)
            throws SQLException {
        List<PerguntaArquivo> perguntas = QuizArquivoParser.parsear(
                RecursoTexto.ler("conteudo/quiz/%s/%s.txt".formatted(topico, dificuldade)));
        int ordem = 1;
        for (PerguntaArquivo arquivo : perguntas) {
            pergunta.setString(1, topico);
            pergunta.setString(2, dificuldade);
            pergunta.setInt(3, ordem++);
            pergunta.setString(4, arquivo.enunciado());
            pergunta.setString(5, arquivo.respostaCorreta());
            pergunta.setString(6, arquivo.explicacao());
            pergunta.executeUpdate();
            long perguntaId = idGerado(pergunta);
            for (Map.Entry<String, String> opcao : arquivo.alternativas().entrySet()) {
                alternativa.setLong(1, perguntaId);
                alternativa.setString(2, opcao.getKey());
                alternativa.setString(3, opcao.getValue());
                alternativa.addBatch();
            }
            alternativa.executeBatch();
        }
    }

    private long idGerado(PreparedStatement comando) throws SQLException {
        try (ResultSet chaves = comando.getGeneratedKeys()) {
            if (!chaves.next()) {
                throw new IllegalStateException("Pergunta inserida sem id gerado.");
            }
            return chaves.getLong(1);
        }
    }
}
