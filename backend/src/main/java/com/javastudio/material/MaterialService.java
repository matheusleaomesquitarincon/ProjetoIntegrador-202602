package com.javastudio.material;

import com.javastudio.erro.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MaterialService {

    private final MaterialRepository materialRepository;

    public MaterialService(MaterialRepository materialRepository) {
        this.materialRepository = materialRepository;
    }

    @Transactional(readOnly = true)
    public MaterialResponse buscar(String topico, String dificuldade) {
        return materialRepository.findByTopicoAndDificuldade(topico, dificuldade)
                .map(material -> new MaterialResponse(material.getTopico(), material.getDificuldade(), material.getConteudo()))
                .orElseThrow(() -> ApiException.naoEncontrado("Material não encontrado."));
    }
}
