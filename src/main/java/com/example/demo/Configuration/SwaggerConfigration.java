package com.example.demo.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfigration {

    @Bean
    public OpenAPI customOpenAPI() {
        // Define the security scheme for Bearer Authentication (JWT)
        SecurityScheme securityScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .in(SecurityScheme.In.HEADER)
                .name("Authorization");

        // Define security requirements for endpoints (use bearer token)
        SecurityRequirement securityRequirement = new SecurityRequirement()
                .addList("bearerAuth");

        return new OpenAPI()
                .info(new Info()
                        .title("Filpkart Management API")
                        .description("API documentation for Filpkart Login, Registration, and Management")
                        .version("2.0.0")
                        .contact(new Contact()
                                .name("Ranjit Mane")
                                .email("hr@example.com")
                                .url("https://google.com")
                        )
                )
                .addSecurityItem(securityRequirement) // Apply the security requirement globally
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("bearerAuth", securityScheme)); // Add security scheme to components
    }
}
