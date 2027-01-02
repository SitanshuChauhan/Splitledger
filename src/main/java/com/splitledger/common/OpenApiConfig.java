package com.splitledger.common;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

/** Title and description shown at the top of Swagger UI (http://localhost:8080/swagger-ui.html). */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "SplitLedger API",
        version = "1.0",
        description = "Group expense tracker with debt simplification"))
public class OpenApiConfig {
}
