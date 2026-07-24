package com.skypro.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Конфигурация Swagger/OpenAPI для документации API.
 * <p>
 * Настраивает заголовок, контактную информацию, лицензию и схему безопасности JWT.
 * </p>
 *
 * @author Artem
 * @version 1.0
 */
@Configuration
public class SwaggerConfig {

    /**
     * Создаёт кастомную конфигурацию OpenAPI.
     * <p>
     * Добавляет информацию об API, контактные данные, лицензию и схему безопасности JWT.
     * </p>
     *
     * @return объект OpenAPI с настройками
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Resale Platform API")
                        .version("1.0.0")
                        .description("API для платформы перепродажи вещей")
                        .contact(new Contact()
                                .name("SkyPro")
                                .email("support@skypro.com")
                                .url("https://skypro.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .components(new Components()
                        .addSecuritySchemes("JWT", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Введите JWT токен")))
                .addSecurityItem(new SecurityRequirement().addList("JWT"));
    }
}