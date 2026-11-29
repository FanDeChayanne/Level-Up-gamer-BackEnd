package com.example.Backend_ev3.config;


import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;

import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    // Nombre interno del esquema; los controladores lo referencian con @SecurityRequirement
    public static final String ESQUEMA_JWT = "bearerAuth";

    @Bean
    public OpenAPI levelUpOpenAPI() {
        return new OpenAPI()
                // Datos que se ven en la cabecera de Swagger
                .info(new Info()
                        .title("Level-Up Gamer API")
                        .version("v1")
                        .description("API REST de la tienda Level-Up Gamer: productos, categorías, "
                                + "usuarios y boletas. Autenticación mediante JWT con roles "
                                + "(ADMINISTRADOR, VENDEDOR, CLIENTE)."))
                // Declara que existe autenticación "Bearer" con tokens JWT
                .components(new Components().addSecuritySchemes(ESQUEMA_JWT,
                        new SecurityScheme()
                                .name(ESQUEMA_JWT)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}