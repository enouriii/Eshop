package com.eshop.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String SCHEMA_JWT = "bearerAuth";

    @Bean
    public OpenAPI eshopOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("eShop API")
                        .description("API REST de la boutique en ligne eShop (Développement Web 1)")
                        .version("0.1.0"))
                .addSecurityItem(new SecurityRequirement().addList(SCHEMA_JWT))
                .components(new Components().addSecuritySchemes(SCHEMA_JWT,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}