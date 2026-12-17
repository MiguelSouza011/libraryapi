package com.miguelsouza.libraryapi.documentation.examples;

public final class UsuarioExamples {

    private UsuarioExamples() {
    }

    public static final String CADASTRO_USUARIO = """
            {
                "login": "joao.silva",
                "email": "joao@example.com",
                "senha": "ExemploNaoUsar@2026"
            }
            """;

    public static final String CADASTRO_GERENTE = """
            {
                "login": "maria.gerente",
                "email": "maria@example.com",
                "senha": "ExemploGerente@2026"
            }
            """;

    public static final String LOGIN_DUPLICADO = """
            {
                "status": 409,
                "mensage": "Login já cadastrado!",
                "erro": []
            }
            """;

    public static final String EMAIL_DUPLICADO = """
            {
                "status": 409,
                "mensage": "Email já cadastrado!",
                "erro": []
            }
            """;

    public static final String ERRO_VALIDACAO = """
            {
                "status": 422,
                "mensage": "Erro de validação",
                "erro": [
                    {
                        "camp": "email",
                        "error": "inválido"
                    }
                ]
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
