package com.Projects.NotificationService.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class SwaggerConfig {
    	private static final String BEARER_AUTH = "bearerAuth";//Authorization
    	private static final String API_KEY_AUTH = "apiKeyAuth";//X-API-KEY

		@Bean
	    public OpenAPI customOpenAPI() {
	        return new OpenAPI()
	                .info(new Info()
	                        .title("NotificationService API")
	                        .version("1.0")
	                        .description("REST APIs for Sending Notifications via email")
	                        .contact(new Contact()
	                                .name("Logeshwaran")
	                                .email("sivalogesh218@gmail.com")))
	                .components(new Components()

	                        // JWT Authentication
	                        .addSecuritySchemes(BEARER_AUTH,
	                                new SecurityScheme()
	                                        .name(BEARER_AUTH)
	                                        .type(SecurityScheme.Type.HTTP)
	                                        .scheme("bearer")
	                                        .bearerFormat("JWT"))

	                        // API Key Authentication
	                        .addSecuritySchemes(API_KEY_AUTH,
	                                new SecurityScheme()
	                                        .name("X-API-KEY")
	                                        .type(SecurityScheme.Type.APIKEY)
	                                        .in(SecurityScheme.In.HEADER)))

	                // Optional: Global security requirements
	                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH))
	                .addSecurityItem(new SecurityRequirement().addList(API_KEY_AUTH));    		
	    }
}
