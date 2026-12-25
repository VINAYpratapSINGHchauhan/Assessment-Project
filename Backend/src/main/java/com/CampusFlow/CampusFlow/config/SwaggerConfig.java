package com.CampusFlow.CampusFlow.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI campusFlowOpenAPI() {

        return new OpenAPI()

            .info(new Info()
                .title("CampusFlow API")
                .version("1.0")
                .description("CampusFlow Academic Platform REST APIs"))

            .addSecurityItem(
                new SecurityRequirement().addList("BearerAuth"))

            .components(new Components()
                .addSecuritySchemes(
                    "BearerAuth",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
    }
}