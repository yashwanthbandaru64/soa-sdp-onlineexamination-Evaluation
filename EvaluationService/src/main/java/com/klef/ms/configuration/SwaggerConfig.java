package com.klef.ms.configuration;



import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

/**
 * Swagger / OpenAPI 3.0 configuration for Exam Service.
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI examServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("evaluation Service API Specification")
                        .description("RESTful Microservice for managing exams and question banks in EduAssess Global.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("EduAssess Team")
                                .email("support@eduassess.global")));
    }
}