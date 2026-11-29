package com.ctrlchaos.backend.controller;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.CookieValue;
import com.ctrlchaos.backend.dto.LoginRequest;
import com.ctrlchaos.backend.dto.RegistroRequest;
import com.ctrlchaos.backend.dto.TokenDTO;
import com.ctrlchaos.backend.service.AuthService;
import com.ctrlchaos.backend.service.AuthService.ResultadoAuth;
import com.ctrlchaos.backend.service.RefreshTokenService.Sesion;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String COOKIE_NOMBRE = "refresh_token";

    private final AuthService authService;

    @Value("${COOKIE_SECURE:false}")
    private boolean cookieSecure;

    @GetMapping("/csrf")
    public ResponseEntity<Map<String, String>> csrf(
            CsrfToken csrfToken) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(Map.of(
                        "token", csrfToken.getToken(),
                        "headerName", csrfToken.getHeaderName()
                ));
    }

    @PostMapping("/registro")
    public ResponseEntity<TokenDTO> registrar(
            @Valid @RequestBody RegistroRequest request) {

        ResultadoAuth resultado =
                authService.registrar(request);

        return generarRespuesta(
                resultado, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<TokenDTO> login(
            @Valid @RequestBody LoginRequest request) {

        ResultadoAuth resultado =
                authService.login(request);

        return generarRespuesta(
                resultado, HttpStatus.OK);
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenDTO> renovar(
            @CookieValue(
                    name = COOKIE_NOMBRE,
                    required = false)
            String refreshToken) {

        ResultadoAuth resultado =
                authService.renovar(refreshToken);

        return generarRespuesta(
                resultado, HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> cerrarSesion(
            @CookieValue(
                    name = COOKIE_NOMBRE,
                    required = false)
            String refreshToken) {

        authService.cerrarSesion(refreshToken);

        ResponseCookie cookie =
                construirCookie("", Duration.ZERO);

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE,
                        cookie.toString())
                .cacheControl(CacheControl.noStore())
                .build();
    }

    private ResponseEntity<TokenDTO> generarRespuesta(
            ResultadoAuth resultado,
            HttpStatus estado) {

        Sesion sesion = resultado.sesion();

        Duration duracion = Duration.between(
                Instant.now(),
                sesion.expiraEn()
        );

        if (duracion.isNegative()) {
            duracion = Duration.ZERO;
        }

        ResponseCookie cookie = construirCookie(
                sesion.token(),
                duracion
        );

        return ResponseEntity.status(estado)
                .header(HttpHeaders.SET_COOKIE,
                        cookie.toString())
                .cacheControl(CacheControl.noStore())
                .body(resultado.respuesta());
    }

    private ResponseCookie construirCookie(
            String valor, Duration duracion) {

        return ResponseCookie.from(COOKIE_NOMBRE, valor)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/api/auth")
                .maxAge(duracion)
                .build();
    }
}