package com.miguelsouza.libraryapi.documentation.examples;

public final class AutorExamples {

    private AutorExamples() {
    }

    public static final String CADASTRO_AUTOR = """
            {
                "nome": "Machado de Assis",
                "dataNascimento": "1839-06-21",
                "nacionalidade": "Brasileira"
            }
            """;

    public static final String ATUALIZACAO_AUTOR = """
            {
                "nome": "Joaquim Maria Machado de Assis",
                "dataNascimento": "1839-06-21",
                "nacionalidade": "Brasileira"
            }
            """;

    public static final String AUTOR_ENCONTRADO = """
            {
                "id": "550e8400-e29b-41d4-a716-446655440000",
                "nome": "Machado de Assis",
                "dataNascimento": "1839-06-21",
                "nacionalidade": "Brasileira"
            }
            """;

    public static final String ERRO_VALIDACAO = """
            {
                "status": 422,
                "mensage": "Erro de validação",
                "erro": [
                    {
                        "camp": "nome",
                        "error": "campo obrigatorio"
                    }
                ]
            }
            """;

    public static final String AUTOR_DUPLICADO = """
            {
                "status": 409,
                "mensage": "Autor já cadastrado!",
                "erro": []
            }
            """;

    public static final String AUTOR_NAO_ENCONTRADO = """
            {
                "status": 404,
                "mensage": "Autor não encontrado com o ID: 550e8400-e29b-41d4-a716-446655440000",
                "erro": []
            }
            """;

    public static final String AUTOR_POSSUI_LIVROS = """
            {
                "status": 400,
                "mensage": "Não é permitido, Autor possui livros cadastrados!",
                "erro": []
            }
            """;
}
