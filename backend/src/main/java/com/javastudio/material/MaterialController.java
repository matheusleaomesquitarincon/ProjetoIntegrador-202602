package com.javastudio.material;

import java.nio.charset.StandardCharsets;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/materiais/{topico}/{dificuldade}")
public class MaterialController {

    private static final MediaType MARKDOWN = new MediaType("text", "markdown", StandardCharsets.UTF_8);

    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @GetMapping
    public MaterialResponse buscar(@PathVariable String topico, @PathVariable String dificuldade) {
        return materialService.buscar(topico, dificuldade);
    }

    @GetMapping("/md")
    public ResponseEntity<byte[]> baixar(@PathVariable String topico, @PathVariable String dificuldade) {
        MaterialResponse material = materialService.buscar(topico, dificuldade);
        ContentDisposition anexo = ContentDisposition.attachment()
                .filename(material.topico() + "-" + material.dificuldade() + ".md")
                .build();
        return ResponseEntity.ok()
                .contentType(MARKDOWN)
                .header(HttpHeaders.CONTENT_DISPOSITION, anexo.toString())
                .body(material.conteudo().getBytes(StandardCharsets.UTF_8));
    }
}
