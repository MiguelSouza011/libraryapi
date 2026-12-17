package com.miguelsouza.libraryapi.documentation.api;

import com.miguelsouza.libraryapi.documentation.examples.LivroExamples;
import com.miguelsouza.libraryapi.dto.CadastroLivroDTO;
import com.miguelsouza.libraryapi.dto.PesquisaLivroDTO;
import com.miguelsouza.libraryapi.exceptions.ErrorResponse;
import com.miguelsouza.libraryapi.model.enums.GeneroLivro;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;

@Tag(
        name = "Livros",
        description = """
                Gerenciamento do catálogo de livros.

                Permite cadastrar, consultar, pesquisar,
                atualizar e excluir registros.

                As operações são protegidas por autenticação
                JWT e controle de permissões.
                """
)
@SecurityRequirement(name = "bearerAuth")

@ApiResponse(
        responseCode = "401",
        description = "Token ausente, inválido ou expirado",
        content = @Content
)
@ApiResponse(
        responseCode = "403",
        description = "Usuário sem permissão",
        content = @Content(
                mediaType = "application/json",
                schema = @Schema(
                        implementation = ErrorResponse.class
                ),
                examples = @ExampleObject(
                        value = LivroExamples.ERRO_ACESSO_NEGADO
                )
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
                        value = LivroExamples.ERRO_INTERNO
                )
        )
)
public interface LivroApi {

    // ========================================
    // CADASTRAR LIVRO
    // ========================================

    @Operation(
            operationId = "cadastrarLivro",
            summary = "Cadastrar novo livro",
            description = """
                    Cadastra um novo livro no catálogo.

                    Regras de negócio:
                    - O ISBN deve ser válido e único.
                    - O autor deve estar previamente cadastrado.
                    - A data de publicação não pode ser futura.
                    - Livros publicados a partir de 2020
                      devem possuir preço informado.

                    Após o cadastro, o recurso criado é
                    identificado pelo header Location.
                    """
    )
    @ApiResponse(
            responseCode = "201",
            description = "Livro cadastrado com sucesso",
            headers = @Header(
                    name = "Location",
                    description = "URL do recurso criado",
                    schema = @Schema(
                            type = "string",
                            format = "uri"
                    )
            ),
            content = @Content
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
                            value = LivroExamples.ERRO_AUTOR_NAO_ENCONTRADO
                    )
            )
    )
    @ApiResponse(
            responseCode = "409",
            description = "ISBN já cadastrado",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(
                            implementation = ErrorResponse.class
                    ),
                    examples = @ExampleObject(
                            value = LivroExamples.ERRO_ISBN_DUPLICADO
                    )
            )
    )
    @ApiResponse(
            responseCode = "422",
            description = "Erro de validação dos dados",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(
                            implementation = ErrorResponse.class
                    ),
                    examples = @ExampleObject(
                            value = LivroExamples.ERRO_VALIDACAO
                    )
            )
    )
    ResponseEntity<Void> salvar(

            @RequestBody(
                    required = true,
                    description = "Dados necessários para cadastrar um livro",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = CadastroLivroDTO.class
                            ),
                            examples = @ExampleObject(
                                    name = "Cadastro de livro",
                                    value = LivroExamples.CADASTRAR_LIVRO
                            )
                    )
            )
            CadastroLivroDTO dto
    );

    // ========================================
    // CONSULTAR LIVRO POR ID
    // ========================================

    @Operation(
            operationId = "consultarLivroPorId",
            summary = "Consultar livro por ID",
            description = """
                    Recupera os detalhes de um livro cadastrado
                    utilizando seu identificador UUID.

                    Retorna as informações do livro e
                    do autor associado.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Livro encontrado",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(
                            implementation = PesquisaLivroDTO.class
                    ),
                    examples = @ExampleObject(
                            name = "Livro cadastrado",
                            value = LivroExamples.LIVRO_CADASTRADO
                    )
            )
    )
    @ApiResponse(
            responseCode = "404",
            description = "Livro não encontrado",
            content = @Content
    )
    ResponseEntity<PesquisaLivroDTO> obterDetalhes(

            @Parameter(
                    name = "id",
                    in = ParameterIn.PATH,
                    required = true,
                    description = "Identificador único do livro",
                    schema = @Schema(
                            type = "string",
                            format = "uuid"
                    ),
                    example = "550e8400-e29b-41d4-a716-446655440000"
            )
            String id
    );

    // ========================================
    // EXCLUIR LIVRO
    // ========================================

    @Operation(
            operationId = "excluirLivro",
            summary = "Excluir livro",
            description = """
                    Remove um livro existente do catálogo.

                    A operação utiliza o UUID do livro
                    como identificador.

                    Em caso de sucesso, retorna HTTP 204
                    sem conteúdo no corpo da resposta.
                    """
    )
    @ApiResponse(
            responseCode = "204",
            description = "Livro excluído com sucesso",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Livro não encontrado",
            content = @Content
    )
    ResponseEntity<Object> deletar(

            @Parameter(
                    name = "id",
                    in = ParameterIn.PATH,
                    required = true,
                    description = "Identificador do livro a ser excluído",
                    schema = @Schema(
                            type = "string",
                            format = "uuid"
                    ),
                    example = "550e8400-e29b-41d4-a716-446655440000"
            )
            String id
    );

    // ========================================
    // PESQUISAR LIVROS
    // ========================================

    @Operation(
            operationId = "pesquisarLivros",
            summary = "Pesquisar livros",
            description = """
                    Realiza uma pesquisa paginada no catálogo.

                    Todos os filtros são opcionais e podem
                    ser combinados.

                    A consulta permite filtrar por:
                    - ISBN
                    - Título
                    - Nome do autor
                    - Gênero
                    - Ano de publicação

                    A numeração das páginas começa em zero.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Pesquisa realizada com sucesso",
            useReturnTypeSchema = true
    )
    ResponseEntity<Page<PesquisaLivroDTO>> pesquisa(

            @Parameter(
                    name = "isbn",
                    description = "ISBN do livro",
                    example = "9783161484100"
            )
            String isbn,

            @Parameter(
                    name = "titulo",
                    description = "Título parcial ou completo do livro",
                    example = "Biblioteca"
            )
            String titulo,

            @Parameter(
                    name = "nome-autor",
                    description = "Nome do autor",
                    example = "Helena Martins"
            )
            String nomeAutor,

            @Parameter(
                    name = "genero",
                    description = "Gênero literário",
                    example = "FANTASIA"
            )
            GeneroLivro genero,

            @Parameter(
                    name = "ano-publicacao",
                    description = "Ano de publicação do livro",
                    example = "2024"
            )
            Integer anoPublicacao,

            @Parameter(
                    name = "pagina",
                    description = "Número da página, iniciando em zero",
                    schema = @Schema(defaultValue = "0"),
                    example = "0",
                    required = false
            )
            Integer pagina,

            @Parameter(
                    name = "tamanho-pagina",
                    description = "Quantidade de registros por página",
                    schema = @Schema(defaultValue = "10"),
                    example = "10",
                    required = false
            )
            Integer tamanhoPagina
    );

    // ========================================
    // ATUALIZAR LIVRO
    // ========================================

    @Operation(
            operationId = "atualizarLivro",
            summary = "Atualizar livro",
            description = """
                    Atualiza os dados de um livro existente.

                    O identificador original é preservado.

                    As regras de validação de ISBN, autor,
                    data de publicação e preço são aplicadas
                    durante a atualização.
                    """
    )
    @ApiResponse(
            responseCode = "204",
            description = "Livro atualizado com sucesso",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Livro ou autor não encontrado",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(
                            implementation = ErrorResponse.class
                    ),
                    examples = {

                            @ExampleObject(
                                    name = "Livro não encontrado",
                                    value = LivroExamples.ERRO_LIVRO_NAO_ENCONTRADO
                            ),

                            @ExampleObject(
                                    name = "Autor não encontrado",
                                    value = LivroExamples.ERRO_AUTOR_NAO_ENCONTRADO
                            )
                    }
            )
    )
    @ApiResponse(
            responseCode = "409",
            description = "ISBN em utilização por outro livro",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(
                            implementation = ErrorResponse.class
                    ),
                    examples = @ExampleObject(
                            value = LivroExamples.ERRO_ISBN_DUPLICADO
                    )
            )
    )
    @ApiResponse(
            responseCode = "422",
            description = "Erro de validação dos dados",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(
                            implementation = ErrorResponse.class
                    ),
                    examples = @ExampleObject(
                            value = LivroExamples.ERRO_VALIDACAO
                    )
            )
    )
    ResponseEntity<Object> atualizar(

            @Parameter(
                    name = "id",
                    in = ParameterIn.PATH,
                    required = true,
                    description = "Identificador do livro a ser atualizado",
                    schema = @Schema(
                            type = "string",
                            format = "uuid"
                    ),
                    example = "550e8400-e29b-41d4-a716-446655440000"
            )
            String id,

            @RequestBody(
                    required = true,
                    description = "Novos dados do livro",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = CadastroLivroDTO.class
                            ),
                            examples = @ExampleObject(
                                    name = "Atualização de livro",
                                    value = LivroExamples.ATUALIZAR_LIVRO
                            )
                    )
            )
            CadastroLivroDTO dto
    );
}
