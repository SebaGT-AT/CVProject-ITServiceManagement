package com.sebag.itsm.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI itsmOpenApi() {
        return new OpenAPI().info(new Info()
                .title("ITSM API")
                .description("Professional incident and service desk management platform")
                .version("v1")
                .contact(new Contact().name("Sebastian").email("portfolio@example.com"))
                .license(new License().name("Private Portfolio Project")));
    }
}
