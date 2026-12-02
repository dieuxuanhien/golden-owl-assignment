package com.Application.Gscore.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI gScoresOpenApi() {
        return new OpenAPI().info(new Info()
                .title("G-Scores API")
                .version("1.0.0")
                .description("2024 national high-school exam scores: lookup, level report, top students"));
    }
}