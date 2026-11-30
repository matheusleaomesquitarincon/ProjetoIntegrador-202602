package com.javastudio.seguranca;

import com.javastudio.usuario.Usuario;
import java.time.Instant;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    private static final String EMISSOR = "javastudio";

    private final JwtEncoder encoder;
    private final JwtPropriedades propriedades;

    public TokenService(JwtEncoder encoder, JwtPropriedades propriedades) {
        this.encoder = encoder;
        this.propriedades = propriedades;
    }

    public String gerar(Usuario usuario) {
        Instant agora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(EMISSOR)
                .subject(usuario.getId().toString())
                .claim("email", usuario.getEmail())
                .issuedAt(agora)
                .expiresAt(agora.plus(propriedades.expiracao()))
                .build();
        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(cabecalho, claims)).getTokenValue();
    }
}
