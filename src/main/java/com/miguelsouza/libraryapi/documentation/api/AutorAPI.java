package com.miguelsouza.libraryapi.documentation.api;

import com.miguelsouza.libraryapi.documentation.examples.AutorExamples;
import com.miguelsouza.libraryapi.dto.AtualizacaoAutorDTO;
import com.miguelsouza.libraryapi.dto.AutorDTO;
import com.miguelsouza.libraryapi.dto.CadastroAutorDTO;
import com.miguelsouza.libraryapi.exceptions.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

@Tag(
        name = "Autores",
        description = """
                Gerenciamento do catálogo de autores.

                Permite cadastrar, consultar, pesquisar,
                atualizar e excluir autores.

                A exclusão é permitida somente quando
                o autor não possui livros cadastrados.
                """
)
@SecurityRequirement(name = "bearerAuth")

@ApiResponse(
        responseCode = "401",
        description = "Token ausente, inválido ou expirado"
)
@ApiResponse(
        responseCode = "403",
        description = "Usuário sem permissão"
)
@ApiResponse(
        responseCode = "500",
        description = "Erro interno inesperado",
        content = @Content(
                schema = @Schema(
                        implementation = ErrorResponse.class
                )
        )
)
public interface AutorAPI {

    // ========================================
    // CADASTRAR AUTOR
    // ========================================

    @Operation(
            operationId = "cadastrarAutor",
            summary = "Cadastrar autor",
            description = """
                    Cadastra um novo autor no catálogo.

                    Valida os dados informados e impede
                    registros duplicados considerando nome,
                    data de nascimento e nacionalidade.

                    Associa o registro ao usuário autenticado.

                    Requer perfil GERENTE.
                    """,
            requestBody =
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = CadastroAutorDTO.class
                            ),
                            examples = @ExampleObject(
                                    name = "Cadastro de autor",
                                    value = AutorExamples.CADASTRO_AUTOR
                            )
                    )
            )
    )
    @ApiResponse(
            responseCode = "201",
            description = "Autor cadastrado com sucesso",
            headers = @Header(
                    name = "Location",
                    description = "URI do autor cadastrado",
                    schema = @Schema(type = "string", format = "uri")
            ),
            content = @Content
    )
    @ApiResponse(
            responseCode = "422",
            description = "Erro de validação",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(
                            implementation = ErrorResponse.class
                    ),
                    examples = @ExampleObject(
                            value = AutorExamples.ERRO_VALIDACAO
                    )
            )
    )
    @ApiResponse(
            responseCode = "409",
            description = "Autor já cadastrado",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(
                            implementation = ErrorResponse.class
                    ),
                    examples = @ExampleObject(
                            value = AutorExamples.AUTOR_DUPLICADO
                    )
            )
    )
    ResponseEntity<Void> salvar(CadastroAutorDTO dto);


    // ========================================
    // CONSULTAR AUTOR
    // ========================================

    @Operation(
            operationId = "obterAutor",
            summary = "Consultar autor por ID",
            description = """
                    Retorna os dados de um autor por seu UUID.

                    Permite acesso aos perfis OPERADOR e GERENTE,
                    além de aplicações OAuth2 autorizadas.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Autor encontrado",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(
                            implementation = AutorDTO.class
                    ),
                    examples = @ExampleObject(
                            value = AutorExamples.AUTOR_ENCONTRADO
                    )
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Autor não encontrado",
            content = @Content
    )
    ResponseEntity<AutorDTO> obterDetalhes(

            @Parameter(
                    name = "id",
                    in = ParameterIn.PATH,
                    required = true,
                    description = "Identificador único do autor",
                    example = "550e8400-e29b-41d4-a716-446655440000"
            )
            UUID id
    );


    // ========================================
    // PESQUISAR AUTORES
    // ========================================

    @Operation(
            operationId = "pesquisarAutores",
            summary = "Pesquisar autores",
            description = """
                    Pesquisa autores por filtros opcionais.

                    Permite pesquisar por nome e nacionalidade,
                    com busca parcial e sem diferenciação
                    entre maiúsculas e minúsculas.

                    Suporta paginação e ordenação.

                    Sem filtros, retorna os autores cadastrados
                    de forma paginada.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Pesquisa realizada com sucesso"
    )
    ResponseEntity<Page<AutorDTO>> pesquisar(

            @Parameter(
                    description = "Nome completo ou parcial do autor",
                    example = "Machado"
            )
            String nome,

            @Parameter(
                    description = "Nacionalidade do autor",
                    example = "Brasileira"
            )
            String nacionalidade,

            Pageable pageable
    );


    // ========================================
    // ATUALIZAR AUTOR
    // ========================================

    @Operation(
            operationId = "atualizarAutor",
            summary = "Atualizar autor",
            description = """
                    Atualiza os dados de um autor existente.

                    Valida os novos dados e verifica
                    possíveis registros duplicados.

                    Requer perfil GERENTE.
                    """,
            requestBody =
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = AtualizacaoAutorDTO.class
                            ),
                            examples = @ExampleObject(
                                    value = AutorExamples.ATUALIZACAO_AUTOR
                            )
                    )
            )
    )
    @ApiResponse(
            responseCode = "204",
            description = "Autor atualizado com sucesso",
            content = @Content
    )
    @ApiResponse(
            responseCode = "422",
            description = "Erro de validação",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(
                            implementation = ErrorResponse.class
                    ),
                    examples = @ExampleObject(
                            value = AutorExamples.ERRO_VALIDACAO
                    )
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Autor não encontrado",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(
                            implementation = ErrorResponse.class
                    ),
                    examples = @ExampleObject(
                            value = AutorExamples.AUTOR_NAO_ENCONTRADO
                    )
            )
    )
    @ApiResponse(
            responseCode = "409",
            description = "Autor já cadastrado",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(
                            implementation = ErrorResponse.class
                    ),
                    examples = @ExampleObject(
                            value = AutorExamples.AUTOR_DUPLICADO
                    )
            )
    )
    ResponseEntity<Void> update(

            @Parameter(
                    description = "Identificador único do autor",
                    example = "550e8400-e29b-41d4-a716-446655440000"
            )
            UUID id,

            AtualizacaoAutorDTO dto
    );


    // ========================================
    // EXCLUIR AUTOR
    // ========================================

    @Operation(
            operationId = "excluirAutor",
            summary = "Excluir autor",
            description = """
                    Exclui um autor existente.

                    A operação não é permitida quando
                    existem livros associados ao autor.

                    Requer perfil GERENTE.
                    """
    )
    @ApiResponse(
            responseCode = "204",
            description = "Autor excluído com sucesso",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Autor não encontrado",
            content = @Content
    )
    @ApiResponse(
            responseCode = "400",
            description = "Autor possui livros cadastrados",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(
                            implementation = ErrorResponse.class
                    ),
                    examples = @ExampleObject(
                            value = AutorExamples.AUTOR_POSSUI_LIVROS
                    )
            )
    )
    ResponseEntity<Void> deletar(

            @Parameter(
                    description = "Identificador único do autor",
                    example = "550e8400-e29b-41d4-a716-446655440000"
            )
            UUID id
    );
}
