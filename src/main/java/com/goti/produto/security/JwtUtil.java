package com.goti.produto.security;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.*;
import com.nimbusds.jwt.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {
    private final byte[] chave;
    public JwtUtil(@Value("${jwt.secret}") String secret) {
        if ("true".equalsIgnoreCase(System.getenv("RENDER")) && secret.equals("local-development-only-change-this-32bytes"))
            throw new IllegalStateException("Configure JWT_SECRET no Render antes de iniciar.");
        this.chave = secret.getBytes(StandardCharsets.UTF_8);
        if (chave.length < 32) throw new IllegalArgumentException("JWT_SECRET deve ter no mínimo 32 bytes");
    }
    public JWTClaimsSet validar(String token) {
        try {
            if (token == null || token.isBlank()) throw new IllegalArgumentException();
            var jwt = SignedJWT.parse(token);
            if (!JWSAlgorithm.HS256.equals(jwt.getHeader().getAlgorithm()) || !jwt.verify(new MACVerifier(chave))) throw new IllegalArgumentException();
            var claims = jwt.getJWTClaimsSet();
            if (!"gotreams".equals(claims.getIssuer()) || claims.getExpirationTime() == null || !claims.getExpirationTime().after(new Date()) || claims.getSubject() == null || claims.getSubject().isBlank()) throw new IllegalArgumentException();
            return claims;
        } catch (Exception e) { throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sessão inválida ou expirada"); }
    }
}
