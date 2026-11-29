package com.ctrlchaos.backend.security;

import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private static final Integer EXPIRACION = 900;
    private static final String EMISOR = "CTRLCHAOS";

    private final SecretKey clave;
    private final JwtParser parser;

    public JwtService(
            @Value("${JWT_SECRET}") String secreto) {

        byte[] claveBytes = Decoders.BASE64.decode(secreto);

        if (claveBytes.length != 32) {
            throw new IllegalArgumentException(
                    "JWT_SECRET debe contener 32 bytes");
        }

        this.clave = Keys.hmacShaKeyFor(claveBytes);

        this.parser = Jwts.parser()
                .verifyWith(clave)
                .requireIssuer(EMISOR)
                .require("tipo", "access")
                .build();
    }

    public String generarToken(Integer usuarioId) {

        Instant ahora = Instant.now();

        return Jwts.builder()
                .subject(usuarioId.toString())
                .issuer(EMISOR)
                .claim("tipo", "access")
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(
                        ahora.plusSeconds(EXPIRACION)))
                .signWith(clave, Jwts.SIG.HS256)
                .compact();
    }

    public Integer obtenerUsuarioId(String token) {

        Claims claims = parser
                .parseSignedClaims(token)
                .getPayload();

        if (claims.getExpiration() == null
                || claims.getSubject() == null) {

            throw new MalformedJwtException(
                    "Token incompleto");
        }

        Integer usuarioId;

        try {

            usuarioId = Integer.valueOf(
                    claims.getSubject());

        } catch (NumberFormatException ex) {

            throw new MalformedJwtException(
                    "Identificador de usuario invalido");
        }

        if (usuarioId <= 0) {

            throw new MalformedJwtException(
                    "Identificador de usuario invalido");
        }

        return usuarioId;
    }

    public Integer obtenerExpiracion() {

        return EXPIRACION;
    }
}