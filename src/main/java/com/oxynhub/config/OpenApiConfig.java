package com.oxynhub.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI oxynHubOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("OxynHub API")
                        .description("Painel de Gestao e Integracao de Chamados Internos")
                        .version("v1.0.0")
                        .contact(new Contact().name("Equipe OxynHub")));
    }
}
