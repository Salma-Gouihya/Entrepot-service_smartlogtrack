package com.smartlogtrack.entrepot.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {  // Removed the type parameter <OpenAPI>
        return new OpenAPI()
                .info(new Info()
                        .title("API Entrepôt-Service")
                        .version("1.0")
                        .description("Documentation des API pour la gestion des entrepôts"));
    }
}