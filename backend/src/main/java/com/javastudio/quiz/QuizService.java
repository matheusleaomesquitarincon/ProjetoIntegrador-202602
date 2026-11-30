package com.javastudio.quiz;

import com.javastudio.conteudo.QuizArquivoParser;
import com.javastudio.erro.ApiException;
import com.javastudio.usuario.UsuarioRepository;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QuizService {

    private final PerguntaRepository perguntaRepository;
    private final ResultadoQuizRepository resultadoRepository;
    private final UsuarioRepository usuarioRepository;

    public QuizService(PerguntaRepository perguntaRepository, ResultadoQuizRepository resultadoRepository,
                       UsuarioRepository usuarioRepository) {
        this.perguntaRepository = perguntaRepository;
        this.resultadoRepository = resultadoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<PerguntaResponse> perguntas(String topico, String dificuldade) {
        return perguntasDoQuiz(topico, dificuldade).stream().map(PerguntaResponse::de).toList();
    }

    @Transactional
    public CorrecaoResponse corrigir(Long usuarioId, String topico, String dificuldade, Map<Long, String> respostas) {
        List<Pergunta> perguntas = perguntasDoQuiz(topico, dificuldade);
        ResultadoQuiz resultado = new ResultadoQuiz(usuarioRepository.getReferenceById(usuarioId), topico, dificuldade);
        for (Pergunta pergunta : perguntas) {
            resultado.registrar(pergunta, normalizarLetra(respostas.get(pergunta.getId())));
        }
        resultadoRepository.saveAndFlush(resultado);
        return new CorrecaoResponse(resultado.getAcertos(), resultado.getTotal(), resultado.getPontosGanhos(),
                resultadoRepository.somarPontos(usuarioId),
                resultado.getRespostas().stream().map(DetalheCorrecao::de).toList());
    }

    @Transactional(readOnly = true)
    public PontuacaoResponse pontuacao(Long usuarioId) {
        List<TentativaResponse> tentativas = resultadoRepository.findByUsuarioIdOrderByRealizadoEmDescIdDesc(usuarioId)
                .stream()
                .map(TentativaResponse::de)
                .toList();
        return new PontuacaoResponse(resultadoRepository.somarPontos(usuarioId), tentativas);
    }

    private List<Pergunta> perguntasDoQuiz(String topico, String dificuldade) {
        List<Pergunta> perguntas = perguntaRepository.findByTopicoAndDificuldadeOrderByOrdem(topico, dificuldade);
        if (perguntas.isEmpty()) {
            throw ApiException.naoEncontrado("Quiz não encontrado.");
        }
        return perguntas;
    }

    private String normalizarLetra(String resposta) {
        if (resposta == null) {
            return null;
        }
        String letra = resposta.trim().toUpperCase(Locale.ROOT);
        return QuizArquivoParser.LETRAS.contains(letra) ? letra : null;
    }
}
