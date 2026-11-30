package com.javastudio.auth;

import com.javastudio.seguranca.UsuarioLogado;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse cadastrar(@RequestBody CadastroRequest requisicao) {
        return authService.cadastrar(requisicao);
    }

    @PostMapping("/login")
    public LoginResponse entrar(@RequestBody LoginRequest requisicao) {
        return authService.entrar(requisicao);
    }

    @GetMapping("/me")
    public PerfilResponse perfil(@AuthenticationPrincipal Jwt jwt) {
        return authService.perfil(UsuarioLogado.id(jwt));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sair() {
    }
}
