package com.ctrlchaos.backend.config;

import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springdoc.core.customizers.OpenApiCustomizer;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.parameters.Parameter;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI configurarOpenAPI() {

        return new OpenAPI()

                .info(new Info()
                        .title("CTRL/CHAOS API REST")
                        .version("1.0.0")
                        .description(
                                "API REST para tienda online de ropa, "
                                + "accesorios y calzado de estilo "
                                + "alternativo, gamer y otaku.")
                        .contact(new Contact()
                                .name("Equipo CTRL/CHAOS")))

                .components(new Components()
                        .addSecuritySchemes(
                                "bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")))

                .addSecurityItem(
                        new SecurityRequirement()
                                .addList("bearerAuth"));
    }

    @Bean
    public OpenApiCustomizer configurarRutasPublicas() {

        return openApi -> {

            if (openApi.getPaths() == null) {
                return;
            }

            openApi.getPaths().forEach((ruta, item) ->

                    item.readOperationsMap()
                            .forEach((metodo, operacion) -> {

                boolean autenticacion =
                        ruta.startsWith("/api/auth/");

                boolean catalogoPublico =
                        metodo == PathItem.HttpMethod.GET
                        && (
                            ruta.startsWith("/api/productos")
                            || ruta.startsWith("/api/categorias")
                            || ruta.startsWith("/api/subcategorias")
                            || ruta.startsWith("/api/regiones")
                            || ruta.startsWith("/api/comunas")
                        );

                if (autenticacion || catalogoPublico) {

                    operacion.setSecurity(List.of());
                }

                if (autenticacion
                        && metodo == PathItem.HttpMethod.POST) {

                    operacion.addParametersItem(
                            new Parameter()
                                    .name("X-XSRF-TOKEN")
                                    .in("header")
                                    .required(true)
                                    .description(
                                            "Token obtenido desde "
                                            + "/api/auth/csrf"));
                }
            }));
        };
    }
}