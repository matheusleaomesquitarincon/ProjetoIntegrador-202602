package com.javastudio.seguranca;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("javastudio.cors")
public record CorsPropriedades(List<String> origensPermitidas) {
}
