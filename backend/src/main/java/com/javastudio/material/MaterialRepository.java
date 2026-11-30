package com.javastudio.material;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaterialRepository extends JpaRepository<Material, Long> {

    Optional<Material> findByTopicoAndDificuldade(String topico, String dificuldade);
}
