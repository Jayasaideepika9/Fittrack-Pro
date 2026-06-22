package com.fittrackpro.registry.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI serviceRegistryOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("FitTrack Pro Service Registry")
                        .version("1.0.0")
                        .description("Eureka registry used by FitTrack Pro microservices for service discovery."));
    }
}
