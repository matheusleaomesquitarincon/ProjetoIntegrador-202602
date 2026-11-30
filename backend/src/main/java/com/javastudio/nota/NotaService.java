package com.javastudio.nota;

import com.javastudio.erro.ApiException;
import com.javastudio.usuario.UsuarioRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotaService {

    private final NotaRepository notaRepository;
    private final UsuarioRepository usuarioRepository;

    public NotaService(NotaRepository notaRepository, UsuarioRepository usuarioRepository) {
        this.notaRepository = notaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<NotaResponse> listar(Long usuarioId) {
        return notaRepository.findByUsuarioIdOrderByAtualizadaEmDescIdDesc(usuarioId).stream()
                .map(NotaResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public NotaResponse buscar(Long usuarioId, Long notaId) {
        return NotaResponse.de(notaDoUsuario(usuarioId, notaId));
    }

    @Transactional
    public NotaResponse criar(Long usuarioId, NotaRequest requisicao) {
        Nota nota = new Nota(usuarioRepository.getReferenceById(usuarioId), requisicao.titulo(), requisicao.conteudo());
        return NotaResponse.de(notaRepository.save(nota));
    }

    @Transactional
    public NotaResponse atualizar(Long usuarioId, Long notaId, NotaRequest requisicao) {
        Nota nota = notaDoUsuario(usuarioId, notaId);
        nota.atualizar(requisicao.titulo(), requisicao.conteudo());
        return NotaResponse.de(nota);
    }

    @Transactional
    public void apagar(Long usuarioId, Long notaId) {
        notaRepository.delete(notaDoUsuario(usuarioId, notaId));
    }

    private Nota notaDoUsuario(Long usuarioId, Long notaId) {
        return notaRepository.findByIdAndUsuarioId(notaId, usuarioId)
                .orElseThrow(() -> ApiException.naoEncontrado("Nota não encontrada."));
    }
}
