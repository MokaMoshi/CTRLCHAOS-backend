package com.ctrlchaos.backend.service;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.ctrlchaos.backend.entity.RefreshToken;
import com.ctrlchaos.backend.entity.Usuario;
import com.ctrlchaos.backend.repository.RefreshTokenRepository;
import com.ctrlchaos.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final Integer DURACION_DIAS = 7;

    private final SecureRandom secureRandom = new SecureRandom();

    private final RefreshTokenRepository refreshTokenRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public Sesion emitir(Integer usuarioId) {

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(this::sesionInvalida);

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw sesionInvalida();
        }

        Instant expiracion = Instant.now()
                .plus(DURACION_DIAS, ChronoUnit.DAYS);

        return guardarToken(usuario, expiracion);
    }

    @Transactional
    public Sesion renovar(String token) {

        if (!formatoValido(token)) {
            throw sesionInvalida();
        }

        RefreshToken registro = refreshTokenRepository
                .findByTokenHash(generarHash(token))
                .orElseThrow(this::sesionInvalida);

        if (!registro.getExpiraEn().isAfter(Instant.now())) {
            throw sesionInvalida();
        }

        Usuario usuario = registro.getUsuario();

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw sesionInvalida();
        }

        Instant expiracion = registro.getExpiraEn();

        refreshTokenRepository.delete(registro);

        return guardarToken(usuario, expiracion);
    }

    @Transactional
    public void revocar(String token) {

        if (!formatoValido(token)) {
            return;
        }

        refreshTokenRepository
                .findByTokenHash(generarHash(token))
                .ifPresent(refreshTokenRepository::delete);
    }

    private Sesion guardarToken(
            Usuario usuario, Instant expiracion) {

        String token = generarTokenAleatorio();

        RefreshToken registro = new RefreshToken();

        registro.setTokenHash(generarHash(token));
        registro.setExpiraEn(expiracion);
        registro.setUsuario(usuario);

        refreshTokenRepository.save(registro);

        return new Sesion(
                usuario.getId(),
                token,
                expiracion
        );
    }

    private String generarTokenAleatorio() {

        byte[] bytes = new byte[32];

        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private String generarHash(String token) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException ex) {

            throw new IllegalStateException(
                    "No se pudo generar el hash", ex);
        }
    }

    private boolean formatoValido(String token) {

        return token != null
                && token.matches("[A-Za-z0-9_-]{43}");
    }

    private ResponseStatusException sesionInvalida() {

        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Sesion invalida o expirada");
    }

    public record Sesion(
            Integer usuarioId,
            String token,
            Instant expiraEn
    ) {
    }
}