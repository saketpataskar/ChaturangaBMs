package com.chess.JChess.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI chessOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("JChess 3-Player API")
                        .description("Backend API for the 3-Player Hexagonal Chess Game.")
                        .version("1.0.0"));
    }
}