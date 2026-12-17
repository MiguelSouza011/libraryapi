package com.miguelsouza.libraryapi.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Library API",
                version = "1.0",
                description = """
                        API REST para gerenciamento de
                        livros, autores e usuários.

                        Recursos:
                        - Autenticação JWT
                        - Autorização baseada em permissões
                        - Integração OAuth2 com Google
                        - Pesquisa e paginação do catálogo
                        """,
                contact = @Contact(
                        name = "Miguel Souza",
                        url = "https://github.com/MiguelSouza011"
                )
        )
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Access Token JWT da aplicação"
)
public class OpenApiConfig {
}
