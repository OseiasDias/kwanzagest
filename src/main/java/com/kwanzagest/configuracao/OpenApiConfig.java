package com.kwanzagest.configuracao;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI kwanzaGestOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("KwanzaGest API")
                        .description("""
                                API REST do KwanzaGest — Sistema de Gestão Financeira Pessoal.
                                
                                Funcionalidades principais:
                                - Autenticação com JWT (access + refresh tokens)
                                - Gestão de contas financeiras
                                - Registo de receitas e despesas
                                - Transferências atómicas entre contas
                                - Orçamentos com alertas configuráveis
                                - Metas financeiras e contribuições
                                - Relatórios e dashboard
                                - Auditoria de operações sensíveis
                                """)
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("Oséias Dias")
                                .url("https://github.com/OseiasDias/kwanzagest")
                                .email("oseias@kwanzagest.ao"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Servidor local de desenvolvimento")))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName, new SecurityScheme()
                                .name(securitySchemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Introduz o access token JWT no formato: Bearer <token>")));
    }
}