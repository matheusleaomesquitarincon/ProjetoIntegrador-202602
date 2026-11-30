package com.javastudio.nota;

import com.javastudio.seguranca.UsuarioLogado;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notas")
public class NotaController {

    private final NotaService notaService;

    public NotaController(NotaService notaService) {
        this.notaService = notaService;
    }

    @GetMapping
    public List<NotaResponse> listar(@AuthenticationPrincipal Jwt jwt) {
        return notaService.listar(UsuarioLogado.id(jwt));
    }

    @GetMapping("/{id}")
    public NotaResponse buscar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return notaService.buscar(UsuarioLogado.id(jwt), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NotaResponse criar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody NotaRequest requisicao) {
        return notaService.criar(UsuarioLogado.id(jwt), requisicao);
    }

    @PutMapping("/{id}")
    public NotaResponse atualizar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                  @Valid @RequestBody NotaRequest requisicao) {
        return notaService.atualizar(UsuarioLogado.id(jwt), id, requisicao);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        notaService.apagar(UsuarioLogado.id(jwt), id);
    }
}
