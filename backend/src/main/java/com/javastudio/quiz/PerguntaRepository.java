package com.javastudio.quiz;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PerguntaRepository extends JpaRepository<Pergunta, Long> {

    @EntityGraph(attributePaths = "alternativas")
    List<Pergunta> findByTopicoAndDificuldadeOrderByOrdem(String topico, String dificuldade);
}
