package com.fittrackpro.activity.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI activityOpenApi() {
        return securedOpenApi("FitTrack Pro Activity Service",
                "Activity entry, step goal, daily activity, and weekly activity summary APIs.");
    }

    private OpenAPI securedOpenApi(String title, String description) {
        return new OpenAPI()
                .info(new Info().title(title).version("1.0.0").description(description))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
