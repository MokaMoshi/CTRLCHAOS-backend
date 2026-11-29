package com.ctrlchaos.backend.security;

import java.io.IOException;
import java.util.List;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;
import com.ctrlchaos.backend.dto.UsuarioDTO;
import com.ctrlchaos.backend.service.UsuarioService;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioService usuarioService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorization =
                request.getHeader("Authorization");

        if (authorization == null
                || !authorization.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token = authorization.substring(7);

        Integer usuarioId;

        try {

            usuarioId = jwtService.obtenerUsuarioId(token);

        } catch (JwtException | IllegalArgumentException ex) {

            rechazarToken(response);
            return;
        }

        UsuarioDTO usuario;

        try {

            usuario = usuarioService.buscarPorId(usuarioId);

        } catch (ResponseStatusException ex) {

            if (ex.getStatusCode().value() == 404) {
                rechazarToken(response);
                return;
            }

            throw ex;
        }

        if (!Boolean.TRUE.equals(usuario.getActivo())) {

            rechazarToken(response);
            return;
        }

        SimpleGrantedAuthority autoridad =
                new SimpleGrantedAuthority(
                        "ROLE_" + usuario.getRolNombre());

        UsernamePasswordAuthenticationToken autenticacion =
                new UsernamePasswordAuthenticationToken(
                        usuario.getId(),
                        null,
                        List.of(autoridad)
                );

        SecurityContextHolder.getContext()
                .setAuthentication(autenticacion);

        filterChain.doFilter(request, response);
    }

    private void rechazarToken(
            HttpServletResponse response) throws IOException {

        SecurityContextHolder.clearContext();

        response.sendError(
                HttpServletResponse.SC_UNAUTHORIZED,
                "Token invalido o expirado");
    }
}