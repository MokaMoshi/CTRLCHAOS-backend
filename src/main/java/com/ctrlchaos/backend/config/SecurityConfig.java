package com.ctrlchaos.backend.config;

import java.util.List;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import com.ctrlchaos.backend.security.JwtService;
import com.ctrlchaos.backend.security.JwtAuthenticationFilter;
import com.ctrlchaos.backend.service.UsuarioService;
import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtService jwtService;
    private final UsuarioService usuarioService;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            @Value("${COOKIE_SECURE:false}") boolean cookieSecure)
            throws Exception {

        JwtAuthenticationFilter jwtFilter =
                new JwtAuthenticationFilter(
                        jwtService, usuarioService);

        CookieCsrfTokenRepository csrfRepository =
                new CookieCsrfTokenRepository();

        csrfRepository.setCookieCustomizer(cookie ->
                cookie
                        .httpOnly(true)
                        .secure(cookieSecure)
                        .sameSite("Lax")
                        .path("/api/auth")
        );

        http

            .csrf(csrf -> csrf
                    .csrfTokenRepository(csrfRepository)
                    .ignoringRequestMatchers(
                            "/api/admin/**",
                            "/api/productos/**",
                            "/api/categorias/**",
                            "/api/subcategorias/**",
                            "/api/usuarios/**",
                            "/api/pedidos/**",
                            "/api/detalles/**",
                            "/api/roles/**",
                            "/api/estados/**"
                    )
            )

            .cors(cors -> {})

            .formLogin(form -> form.disable())

            .httpBasic(basic -> basic.disable())

            .logout(logout -> logout.disable())

            .sessionManagement(session ->
                    session.sessionCreationPolicy(
                            SessionCreationPolicy.STATELESS))

            .exceptionHandling(exception -> exception

                    .authenticationEntryPoint(
                            (request, response, ex) ->
                                    response.sendError(
                                            HttpServletResponse.SC_UNAUTHORIZED,
                                            "Autenticacion requerida"))

                    .accessDeniedHandler(
                            (request, response, ex) ->
                                    response.sendError(
                                            HttpServletResponse.SC_FORBIDDEN,
                                            "Acceso denegado"))
            )

            .authorizeHttpRequests(auth -> auth

                    .dispatcherTypeMatchers(
                            DispatcherType.ERROR)
                    .permitAll()

                    .requestMatchers(
                            "/swagger-ui.html",
                            "/swagger-ui/**",
                            "/v3/api-docs/**")
                    .permitAll()

                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/auth/csrf")
                    .permitAll()

                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/auth/login",
                            "/api/auth/registro",
                            "/api/auth/refresh",
                            "/api/auth/logout")
                    .permitAll()

                    .requestMatchers("/api/admin/**")
                    .hasRole("ADMIN")

                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/productos/**",
                            "/api/categorias/**",
                            "/api/subcategorias/**",
                            "/api/regiones/**",
                            "/api/comunas/**")
                    .permitAll()

                    .requestMatchers("/api/usuarios/me")
                    .hasAnyRole("ADMIN", "USUARIO")

                    .requestMatchers(
                            "/api/pedidos/mis-pedidos",
                            "/api/pedidos/mis-pedidos/**")
                    .hasRole("USUARIO")

                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/pedidos")
                    .hasRole("USUARIO")

                    .requestMatchers(
                            "/api/productos/**",
                            "/api/categorias/**",
                            "/api/subcategorias/**",
                            "/api/usuarios/**",
                            "/api/pedidos/**",
                            "/api/detalles/**",
                            "/api/roles/**",
                            "/api/estados/**")
                    .hasRole("ADMIN")

                    .anyRequest()
                    .denyAll()
            )

            .addFilterBefore(
                    jwtFilter,
                    UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${FRONTEND_ORIGIN:http://localhost:5173}")
            String frontendOrigin) {

        CorsConfiguration configuration =
                new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of(
                        "http://localhost:5173",
                        frontendOrigin
                ));

        configuration.setAllowedMethods(
                List.of(
                        "GET",
                        "POST",
                        "PUT",
                        "PATCH",
                        "DELETE",
                        "OPTIONS"
                ));

        configuration.setAllowedHeaders(
                List.of(
                        "Authorization",
                        "Content-Type",
                        "X-CSRF-TOKEN",
                        "X-XSRF-TOKEN"
                ));

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**", configuration);

        return source;
    }
}