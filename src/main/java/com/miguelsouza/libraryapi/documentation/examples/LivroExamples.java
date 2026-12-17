package com.miguelsouza.libraryapi.documentation.examples;

public final class LivroExamples {

    private LivroExamples() {
    }

    public static final String CADASTRAR_LIVRO = """
            {
                "isbn": "9783161484100",
                "titulo": "A Biblioteca das Estrelas",
                "dataPublicacao": "2024-03-15",
                "genero": "FANTASIA",
                "preco": 89.90,
                "idAutor": "550e8400-e29b-41d4-a716-446655440001"
            }
            """;

    public static final String ATUALIZAR_LIVRO = """
            {
                "isbn": "9783161484100",
                "titulo": "A Biblioteca das Estrelas",
                "dataPublicacao": "2024-03-15",
                "genero": "FANTASIA",
                "preco": 79.90,
                "idAutor": "550e8400-e29b-41d4-a716-446655440001"
            }
            """;

    public static final String LIVRO_CADASTRADO = """
            {
                "id": "550e8400-e29b-41d4-a716-446655440000",
                "isbn": "9783161484100",
                "titulo": "A Biblioteca das Estrelas",
                "dataPublicacao": "2024-03-15",
                "genero": "FANTASIA",
                "preco": 89.90,
                "autor": {
                    "id": "550e8400-e29b-41d4-a716-446655440001",
                    "nome": "Helena Martins",
                    "dataNascimento": "1980-06-15",
                    "nacionalidade": "Brasileira"
                }
            }
            """;

    public static final String ERRO_ISBN_DUPLICADO = """
            {
                "status": 409,
                "mensage": "ISBN já cadastrado!",
                "erro": []
            }
            """;

    public static final String ERRO_AUTOR_NAO_ENCONTRADO = """
            {
                "status": 404,
                "mensage": "Autor não encontrado com o ID: 550e8400-e29b-41d4-a716-446655440001",
                "erro": []
            }
            """;

    public static final String ERRO_LIVRO_NAO_ENCONTRADO = """
            {
                "status": 404,
                "mensage": "Livro não encontrado com o ID: 550e8400-e29b-41d4-a716-446655440000",
                "erro": []
            }
            """;

    public static final String ERRO_VALIDACAO = """
            {
                "status": 422,
                "mensage": "Erro de validação",
                "erro": [
                    {
                        "camp": "preco",
                        "error": "Para livro com ano a partir de 2020, o preço obrigatório"
                    }
                ]
            }
            """;

    public static final String ERRO_ACESSO_NEGADO = """
            {
                "status": 403,
                "mensage": "Acesso negado.",
                "erro": []
            }
            """;

    public static final String ERRO_INTERNO = """
            {
                "status": 500,
                "mensage": "Ocorreu um erro inesperado entre em contato com a administração",
                "erro": []
            }
            """;
}
