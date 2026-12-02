package com.ryanmansano.estadoscidades.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI().info(new Info()
                .title("API de Estados e Cidades")
                .description("API REST com os estados e cidades do Brasil: consultas, filtros, paginação e cadastro.")
                .version("1.0.0")
                .license(new License().name("MIT")));
    }
}
