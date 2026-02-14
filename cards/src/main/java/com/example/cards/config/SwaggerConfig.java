package com.example.cards.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
  info = @Info(
    title = "Cards microservice REST API Documentation",
    description = "KaerBank Cards microservice REST API Documentation",
    version = "v1",
    contact = @Contact(name = "Myroslav Kosiuk"),
    license = @License(name = "Apache 2.0")
  )
)
public class SwaggerConfig {
}
