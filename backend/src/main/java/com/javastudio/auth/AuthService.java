package com.javastudio.auth;

import com.javastudio.erro.ApiException;
import com.javastudio.quiz.ResultadoQuizRepository;
import com.javastudio.seguranca.SenhaService;
import com.javastudio.seguranca.TokenService;
import com.javastudio.usuario.Usuario;
import com.javastudio.usuario.UsuarioRepository;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Pattern FORMATO_EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final int TAMANHO_MINIMO_SENHA = 8;
    private static final String EMAIL_JA_CADASTRADO = "Este e-mail já está cadastrado.";

    private final UsuarioRepository usuarioRepository;
    private final ResultadoQuizRepository resultadoQuizRepository;
    private final SenhaService senhaService;
    private final TokenService tokenService;

    public AuthService(UsuarioRepository usuarioRepository, ResultadoQuizRepository resultadoQuizRepository,
                       SenhaService senhaService, TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.resultadoQuizRepository = resultadoQuizRepository;
        this.senhaService = senhaService;
        this.tokenService = tokenService;
    }

    @Transactional
    public UsuarioResponse cadastrar(CadastroRequest requisicao) {
        String email = normalizarEmail(requisicao.email());
        String senha = requisicao.senha();
        if (!FORMATO_EMAIL.matcher(email).matches()) {
            throw ApiException.requisicaoInvalida("Informe um e-mail válido.");
        }
        if (senha == null || senha.length() < TAMANHO_MINIMO_SENHA) {
            throw ApiException.requisicaoInvalida("A senha deve ter pelo menos 8 caracteres.");
        }
        if (!senha.equals(requisicao.confirmacao())) {
            throw ApiException.requisicaoInvalida("As senhas precisam ser iguais.");
        }
        if (usuarioRepository.existsByEmail(email)) {
            throw ApiException.conflito(EMAIL_JA_CADASTRADO);
        }
        try {
            Usuario usuario = usuarioRepository.saveAndFlush(new Usuario(email, senhaService.gerarHash(senha)));
            return new UsuarioResponse(usuario.getEmail());
        } catch (DataIntegrityViolationException excecao) {
            throw ApiException.conflito(EMAIL_JA_CADASTRADO);
        }
    }

    @Transactional(readOnly = true)
    public LoginResponse entrar(LoginRequest requisicao) {
        String senha = requisicao.senha() == null ? "" : requisicao.senha();
        Optional<Usuario> encontrado = usuarioRepository.findByEmail(normalizarEmail(requisicao.email()));
        if (encontrado.isEmpty()) {
            senhaService.simularVerificacao(senha);
            throw credenciaisInvalidas();
        }
        Usuario usuario = encontrado.get();
        if (!senhaService.verificar(senha, usuario.getSenhaHash())) {
            throw credenciaisInvalidas();
        }
        return new LoginResponse(tokenService.gerar(usuario), usuario.getEmail());
    }

    @Transactional(readOnly = true)
    public PerfilResponse perfil(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> ApiException.naoAutorizado("Sessão inválida. Faça login novamente."));
        return new PerfilResponse(usuario.getEmail(), resultadoQuizRepository.somarPontos(usuarioId));
    }

    private ApiException credenciaisInvalidas() {
        return ApiException.naoAutorizado("E-mail ou senha inválidos.");
    }

    private String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
