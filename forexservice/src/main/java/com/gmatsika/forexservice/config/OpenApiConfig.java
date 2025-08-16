package com.gmatsika.forexservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Forex Rate Service API",
                version = "1.0.0",
                description = """
                    Forex Rate Service provides real-time and historical exchange rates.
              
                    **Authentication Required**: 
                    1. First login at: http://localhost:8081/api/auth/login
                    2. Copy the JWT token from the response
                    3. Click 'Authorize' button below and enter: Bearer <your-token>
                    """,
                contact = @Contact(
                        name = "Wiremit Team",
                        email = "support@wiremit.com"
                ),
                license = @License(
                        name = "MIT License",
                        url = "https://opensource.org/licenses/MIT"
                )
        ),
        servers = {
                @Server(url = "http://localhost:8082", description = "Local Development")
        },
        security = @SecurityRequirement(name = "BearerAuth")
)
@SecurityScheme(
        name = "BearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Enter JWT token obtained from Auth Service"
)
public class OpenApiConfig {
}