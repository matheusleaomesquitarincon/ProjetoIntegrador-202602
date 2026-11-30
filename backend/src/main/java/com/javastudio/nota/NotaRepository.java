package com.javastudio.nota;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotaRepository extends JpaRepository<Nota, Long> {

    List<Nota> findByUsuarioIdOrderByAtualizadaEmDescIdDesc(Long usuarioId);

    Optional<Nota> findByIdAndUsuarioId(Long id, Long usuarioId);
}
