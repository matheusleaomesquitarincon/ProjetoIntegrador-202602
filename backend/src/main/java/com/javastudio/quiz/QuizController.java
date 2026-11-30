package com.javastudio.quiz;

import com.javastudio.seguranca.UsuarioLogado;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/quiz")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @GetMapping("/pontuacao")
    public PontuacaoResponse pontuacao(@AuthenticationPrincipal Jwt jwt) {
        return quizService.pontuacao(UsuarioLogado.id(jwt));
    }

    @GetMapping("/{topico}/{dificuldade}")
    public List<PerguntaResponse> perguntas(@PathVariable String topico, @PathVariable String dificuldade) {
        return quizService.perguntas(topico, dificuldade);
    }

    @PostMapping("/{topico}/{dificuldade}/corrigir")
    public CorrecaoResponse corrigir(@AuthenticationPrincipal Jwt jwt, @PathVariable String topico,
                                     @PathVariable String dificuldade, @Valid @RequestBody CorrecaoRequest requisicao) {
        return quizService.corrigir(UsuarioLogado.id(jwt), topico, dificuldade, requisicao.respostas());
    }
}
