package com.example.demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("REST API для управления магазином")
                        .version("1.0.0")
                        .description("Полный REST API для работы со всеми сущностями системы: продукты, категории, клиенты, заказы, позиции заказов, платежи, отзывы и пользователи"));
    }
}

