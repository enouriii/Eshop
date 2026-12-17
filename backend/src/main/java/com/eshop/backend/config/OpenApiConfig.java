package com.eshop.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI eshopOpenApi() {
        return new OpenAPI().info(new Info()
                .title("eShop API")
                .description("API REST de la boutique en ligne eShop (Développement Web 1)")
                .version("0.1.0"));
    }
}