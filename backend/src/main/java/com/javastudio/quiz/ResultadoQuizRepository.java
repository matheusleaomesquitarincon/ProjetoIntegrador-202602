package com.javastudio.quiz;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ResultadoQuizRepository extends JpaRepository<ResultadoQuiz, Long> {

    List<ResultadoQuiz> findByUsuarioIdOrderByRealizadoEmDescIdDesc(Long usuarioId);

    @Query("select coalesce(sum(r.pontosGanhos), 0) from ResultadoQuiz r where r.usuario.id = :usuarioId")
    int somarPontos(@Param("usuarioId") Long usuarioId);
}
