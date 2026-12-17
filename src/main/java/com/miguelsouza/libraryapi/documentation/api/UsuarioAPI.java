package com.miguelsouza.libraryapi.documentation.api;

import com.miguelsouza.libraryapi.documentation.examples.UsuarioExamples;
import com.miguelsouza.libraryapi.dto.UsuarioDTO;
import com.miguelsouza.libraryapi.exceptions.ErrorResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;

@Tag(
        name = "Usuários",
        description = """
                Gerenciamento de usuários da Library API.

                Permite o cadastro público de operadores
                e o cadastro restrito de gerentes.

                As permissões são atribuídas pelo servidor
                conforme a operação executada.

                As senhas são armazenadas utilizando hash.
                """
)
@ApiResponse(
        responseCode = "422",
        description = "Erro de validação dos dados informados",
        content = @Content(
                mediaType = "application/json",
                schema = @Schema(
                        implementation = ErrorResponse.class
                ),
                examples = @ExampleObject(
                        name = "Dados inválidos",
                        value = UsuarioExamples.ERRO_VALIDACAO
                )
        )
)
@ApiResponse(
        responseCode = "409",
        description = "Login ou email já cadastrado",
        content = @Content(
                mediaType = "application/json",
                schema = @Schema(
                        implementation = ErrorResponse.class
                ),
                examples = {
                        @ExampleObject(
                                name = "Login duplicado",
                                value = UsuarioExamples.LOGIN_DUPLICADO
                        ),
                        @ExampleObject(
                                name = "Email duplicado",
                                value = UsuarioExamples.EMAIL_DUPLICADO
                        )
                }
        )
)
@ApiResponse(
        responseCode = "500",
        description = "Erro interno inesperado",
        content = @Content(
                mediaType = "application/json",
                schema = @Schema(
                        implementation = ErrorResponse.class
                ),
                examples = @ExampleObject(
                        value = UsuarioExamples.ERRO_INTERNO
                )
        )
)
public interface UsuarioAPI {

    // ========================================
    // CADASTRAR OPERADOR
    // ========================================

    @SecurityRequirements()
    @Operation(
            operationId = "cadastrarUsuario",
            summary = "Cadastrar usuário",
            description = """
                    Realiza o cadastro público de um usuário.

                    A conta é criada com provedor LOCAL
                    e perfil OPERADOR.

                    O login e o email devem ser únicos.

                    A senha é processada pelo PasswordEncoder
                    antes da persistência.

                    Não requer autenticação.
                    """,
            requestBody = @RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = UsuarioDTO.class
                            ),
                            examples = @ExampleObject(
                                    name = "Cadastro de operador",
                                    value = UsuarioExamples.CADASTRO_USUARIO
                            )
                    )
            )
    )
    @ApiResponse(
            responseCode = "201",
            description = "Usuário cadastrado com sucesso",
            headers = @Header(
                    name = "Location",
                    description = "URI do usuário cadastrado",
                    schema = @Schema(
                            type = "string",
                            format = "uri"
                    )
            ),
            content = @Content
    )
    ResponseEntity<Void> salvar(UsuarioDTO dto);


    // ========================================
    // CADASTRAR GERENTE
    // ========================================

    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            operationId = "cadastrarGerente",
            summary = "Cadastrar gerente",
            description = """
                    Cadastra um novo usuário com perfil GERENTE.

                    Operação administrativa restrita a usuários
                    autenticados que possuem ROLE_GERENTE.

                    A conta é criada com provedor LOCAL.

                    As permissões são atribuídas pelo servidor,
                    independentemente dos dados enviados.

                    O login e o email devem ser únicos.
                    """,
            requestBody = @RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = UsuarioDTO.class
                            ),
                            examples = @ExampleObject(
                                    name = "Cadastro de gerente",
                                    value = UsuarioExamples.CADASTRO_GERENTE
                            )
                    )
            )
    )
    @ApiResponse(
            responseCode = "201",
            description = "Gerente cadastrado com sucesso",
            headers = @Header(
                    name = "Location",
                    description = "URI do gerente cadastrado",
                    schema = @Schema(
                            type = "string",
                            format = "uri"
                    )
            ),
            content = @Content
    )
    @ApiResponse(
            responseCode = "401",
            description = "Token ausente, inválido ou expirado"
    )
    @ApiResponse(
            responseCode = "403",
            description = "Usuário sem perfil GERENTE"
    )
    ResponseEntity<Void> cadastrarGerente(UsuarioDTO dto);
}
