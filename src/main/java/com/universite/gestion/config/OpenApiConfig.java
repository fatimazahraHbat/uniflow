package com.universite.gestion.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI uniflowOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("UniFlow API")
                        .description("Gestion des étudiants, des formations et des inscriptions")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Fatima Zahra Hbat et Fatima Zeroual")));
    }
}