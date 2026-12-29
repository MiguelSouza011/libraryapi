# Library API

API REST para gerenciamento de catálogo de livros e autores, usuários e clientes OAuth2. A aplicação é construída com Java 25 e Spring Boot; usa PostgreSQL para persistência, Redis para cache, rate limiting e sessões web, e Spring Security para autenticação e autorização.

## Sumário

- [Tecnologias e arquitetura](#tecnologias-e-arquitetura)
- [Recursos e modelo de dados](#recursos-e-modelo-de-dados)
- [Autenticação e autorização](#autenticação-e-autorização)
- [Endpoints](#endpoints)
- [Executar localmente](#executar-localmente)
- [Configuração](#configuração)
- [Testes](#testes)
- [CI/CD](#cicd)

## Tecnologias e arquitetura

- Java 25, Spring Boot 4.1.1 e Maven Wrapper.
- Spring MVC, Bean Validation, Spring Data JPA e Hibernate.
- PostgreSQL e Flyway para esquema e dados iniciais.
- Spring Security, OAuth2 Authorization Server/Resource Server, JWT e login Google.
- Redis, Spring Cache, Spring Session e Bucket4j.
- MapStruct e Lombok.
- Springdoc OpenAPI/Swagger UI, Actuator, JUnit 5, Mockito e MockMvc.
- Docker e GitHub Actions.

O código fica em `src/main/java/com/miguelsouza/libraryapi` e segue principalmente este fluxo:

```text
Controller → Service → Repository → PostgreSQL
```

| Pacote | Responsabilidade |
| --- | --- |
| `controller` | Endpoints REST e página de login web |
| `service` | Regras de negócio, transações e cache |
| `repository` | Persistência JPA e buscas dinâmicas |
| `model` | Entidades e enums do domínio |
| `dto`, `mappers` | Contratos HTTP e conversão entre DTOs e entidades |
| `validator` | Validações de negócio |
| `security`, `config` | Autenticação, autorização, OAuth2, JWT, Redis e OpenAPI |
| `handler`, `exceptions` | Conversão de erros em respostas HTTP |
| `documentation` | Descrições e exemplos OpenAPI |

As migrações SQL estão em `src/main/resources/db/migration`. `V1` cria tabelas e restrições, `V2` insere registros iniciais e `V3` adiciona suporte aos provedores de autenticação. O Hibernate não atualiza o esquema automaticamente (`ddl-auto: none`).

## Recursos e modelo de dados

- **Autor:** nome, nascimento, nacionalidade e vínculo opcional com o usuário que cadastrou.
- **Livro:** ISBN único, título, data de publicação, gênero, preço e associação obrigatória a um autor.
- **Usuário:** login, senha local opcional para contas sociais, email, roles e identidade do provedor (`LOCAL` ou `GOOGLE`).
- **Cliente OAuth2:** `client_id`, segredo protegido, redirect URI e escopos autorizados.

Os gêneros aceitos são `FICCAO`, `FANTASIA`, `MISTERIO`, `ROMANCE`, `BIOGRAFIA` e `CIENCIA`. As pesquisas do catálogo aceitam filtros e paginação. Não é permitido excluir um autor que ainda tenha livros associados. As entradas usam DTOs e validação; erros de domínio são tratados pelo handler global.

## Autenticação e autorização

- `POST /auth/login` autentica login e senha e retorna um JWT de usuário. O token identifica o usuário pelo subject UUID e inclui tipo e authorities.
- O token é enviado à API no cabeçalho `Authorization: Bearer <token>`. Os endpoints REST são stateless.
- O Authorization Server também disponibiliza OAuth2/OIDC, incluindo `/oauth2/token` e `/oauth2/jwks`. Clientes podem obter access tokens via `client_credentials`; a API verifica assinatura, issuer e audience.
- `GET /livros` e `GET /autores` aceitam roles `OPERADOR`/`GERENTE` ou a authority `SCOPE_catalogo.read`.
- Usuários locais registrados em `/usuarios` recebem a role `OPERADOR`. O cadastro de gerente é restrito a `GERENTE`.
- O login web com Google usa sessão HTTP armazenada no Redis. A identidade Google precisa ter email verificado; uma conta já existente com o mesmo email exige vinculação, que não é implementada pelo fluxo atual.
- O filtro de rate limit usa Bucket4j/Redis por IP remoto: padrão de 60 requisições por 60 segundos. Limite excedido retorna `429` e `Retry-After`; indisponibilidade do Redis retorna `503` (sem fallback local).

## Endpoints

Todas as rotas REST da tabela abaixo são protegidas por JWT, exceto onde indicado como público. O controle por role/authority indicado também é aplicado pelo method security.

| Método | Rota | Acesso | Descrição |
| --- | --- | --- | --- |
| `POST` | `/auth/login` | Público | Autentica usuário e emite JWT |
| `POST` | `/usuarios` | Público | Cadastra usuário local `OPERADOR` |
| `POST` | `/usuarios/gerentes` | `GERENTE` | Cadastra usuário `GERENTE` |
| `GET` | `/autores` | `OPERADOR`, `GERENTE` ou `SCOPE_catalogo.read` | Pesquisa por nome/nacionalidade, paginada |
| `GET` | `/autores/{id}` | `OPERADOR`, `GERENTE` ou `SCOPE_catalogo.read` | Consulta autor |
| `POST` | `/autores` | `GERENTE` | Cadastra autor |
| `PUT` | `/autores/{id}` | `GERENTE` | Atualiza autor |
| `DELETE` | `/autores/{id}` | `GERENTE` | Exclui autor sem livros associados |
| `GET` | `/livros` | `OPERADOR`, `GERENTE` ou `SCOPE_catalogo.read` | Pesquisa por ISBN, título, nome do autor, gênero e ano |
| `GET` | `/livros/{id}` | `OPERADOR`, `GERENTE` ou `SCOPE_catalogo.read` | Consulta livro |
| `POST` | `/livros` | `OPERADOR` ou `GERENTE` | Cadastra livro |
| `PUT` | `/livros/{id}` | `OPERADOR` ou `GERENTE` | Atualiza livro |
| `DELETE` | `/livros/{id}` | `GERENTE` | Exclui livro |
| `POST` | `/clients` | `GERENTE` | Registra cliente OAuth2 |

Na pesquisa de livros, os parâmetros são `isbn`, `titulo`, `nome-autor`, `genero`, `ano-publicacao`, `pagina` (padrão `0`) e `tamanho-pagina` (padrão `10`). A pesquisa de autores usa `nome`, `nacionalidade` e os parâmetros padrão `page`, `size` e `sort` do Spring Data.

Endpoints web/OAuth2 adicionais:

| Rota | Uso |
| --- | --- |
| `/`, `/login`, `/logout` | Fluxo de sessão web |
| `/oauth2/authorization/google` | Inicia login Google |
| `/oauth2/authorize`, `/oauth2/token` | Autorização e emissão de tokens |
| `/oauth2/jwks`, `/oauth2/introspect`, `/oauth2/revoke` | Chaves públicas, introspecção e revogação |

Documentação OpenAPI local: `http://localhost:8080/swagger-ui/index.html`; especificação: `http://localhost:8080/v3/api-docs`. O Actuator é exposto na porta `9090`, com `health` e `info` habilitados.

## Executar localmente

### Pré-requisitos

- JDK 25.
- Docker e Docker Compose (recomendados para PostgreSQL e Redis).
- Um keystore PKCS12 RSA para assinatura/verificação JWT.
- Credenciais OAuth do Google para habilitar o login social.

Clone o projeto:

```bash
git clone https://github.com/MiguelSouza011/libraryapi.git
cd libraryapi
```

Inicie a infraestrutura local:

```bash
docker compose up -d postgres redis
```

O Compose cria o banco `libraryapi` e publica PostgreSQL em `5432` e Redis em `127.0.0.1:6379`. Os valores padrão de usuário/senha do Compose são apenas para desenvolvimento local. Flyway aplica as migrações ao iniciar a aplicação.

Configure as variáveis de ambiente da seção seguinte e execute:

```bash
# Linux/macOS
./mvnw spring-boot:run

# Windows PowerShell
.\mvnw.cmd spring-boot:run
```

Para empacotar:

```bash
./mvnw clean package
```

Também é possível construir uma imagem e iniciá-la com as mesmas variáveis de configuração:

```bash
docker build -t libraryapi .
docker run --env-file .env -p 8080:8080 -p 9090:9090 libraryapi
```

Não versione `.env`, senhas, keystores ou credenciais reais.

## Configuração

As propriedades obrigatórias não têm valores padrão na configuração principal, salvo quando indicado:

| Variável | Obrigatória | Descrição |
| --- | --- | --- |
| `DB_URL` | Sim | JDBC URL PostgreSQL, por exemplo `jdbc:postgresql://localhost:5432/libraryapi` |
| `DB_USERNAME` | Sim | Usuário do PostgreSQL |
| `DB_PASSWORD` | Sim | Senha do PostgreSQL |
| `DB_DRIVER` | Sim | Driver, normalmente `org.postgresql.Driver` |
| `JWT_KEYSTORE_PATH` | Sim | Caminho/recurso para keystore PKCS12 |
| `JWT_KEYSTORE_PASSWORD` | Sim | Senha do keystore |
| `GOOGLE_CLIENT_ID` | Sim | Client ID OAuth Google |
| `GOOGLE_CLIENT_SECRET` | Sim | Client secret OAuth Google |
| `REDIS_URL` | Não | URL Redis; padrão `redis://localhost:6379` |
| `JWT_ISSUER` | Não | Issuer dos JWTs; padrão `http://localhost:8080` |
| `RATE_LIMIT_REQUESTS` | Não | Requisições permitidas por janela; padrão `60` |
| `RATE_LIMIT_WINDOW_SECONDS` | Não | Duração da janela em segundos; padrão `60` |

O keystore deve conter uma chave RSA no formato PKCS12 com alias `libraryapi`. `JWT_ISSUER` deve corresponder ao issuer público usado pelo Authorization Server e pelo Resource Server, especialmente atrás de proxy. Em produção, habilite o perfil `production`, use HTTPS e configure o cookie de sessão seguro. O perfil também desativa o SQL logging.

## Redis

Redis é necessário para a aplicação: rate limiting distribuído, cache do catálogo e sessões web usam o mesmo serviço, com namespaces separados.

| Uso | Prefixo | Expiração/configuração |
| --- | --- | --- |
| Rate limit | `libraryapi:rate:v1:` | Por IP; padrão 60 requisições/60 segundos |
| Cache de detalhe | `libraryapi:cache:v1:livro::`, `autor::` | 5 minutos |
| Cache de pesquisa | `libraryapi:cache:v1:livros::`, `autores::` | 1 minuto |
| Sessões web | `libraryapi:session:v1:` | 30 minutos de inatividade |

Para executar a aplicação dentro de outro container na rede Compose, use `REDIS_URL=redis://redis:6379`. Em produção, configure Redis privado e protegido, compartilhe a mesma configuração entre réplicas e não exponha a porta `6379` à internet.

## Testes

Os testes ficam em `src/test/java` e cobrem validadores, serviços, segurança/JWT, filtros, cache, tratamento de erros, controllers com MockMvc, PostgreSQL, Redis e emissão/validação de tokens OAuth2.

Executar a suíte unitária e MockMvc:

```bash
./mvnw -B -ntp clean verify -Dskip.integration.tests=true
```

No Windows, use `.\mvnw.cmd` no lugar de `./mvnw`.

Os testes de integração executam pelo Failsafe no perfil Maven `integration`; exigem PostgreSQL e Redis em `localhost:5432` e `localhost:6379`. A configuração de teste fornece valores locais padrão para banco e credenciais Google, mas a inicialização do Authorization Server ainda precisa de um keystore PKCS12 válido com alias `libraryapi`. Configure `JWT_KEYSTORE_PATH` e `JWT_KEYSTORE_PASSWORD` antes de executar:

```bash
./mvnw -B -ntp -Pintegration -Dspring.profiles.active=integration clean verify
```

`AutorRepositoryIT` e `LivroRepositoryIT` criam seus próprios dados e fazem rollback transacional. `RedisIntegrationIT` conecta diretamente a `localhost:6379`. A CI gera um keystore temporário e provisiona os dois serviços antes de executar os testes. Relatórios são escritos em `target/surefire-reports/` e `target/failsafe-reports/`; JaCoCo aplica um limite mínimo de 20% de cobertura de linhas no build normal.

## CI/CD

O workflow [`.github/workflows/ci.yml`](.github/workflows/ci.yml) roda em push e pull request para `main`, `master` e `develop`. Ele executa Java 25, testes unitários/MockMvc e testes de integração com serviços PostgreSQL e Redis. Os relatórios de testes e JaCoCo são disponibilizados como artefatos.

Após sucesso dos dois jobs, um push para `main` também constrói e publica uma imagem Docker e faz deploy em EC2 via SSH, com tentativa de rollback se a inicialização falhar. Para habilitar essa etapa, o repositório requer os secrets `DOCKERHUB_USERNAME`, `DOCKERHUB_TOKEN`, `EC2_HOST` e `EC2_SSH_KEY`; o host precisa ter Docker, o arquivo de ambiente de produção e acesso ao Redis e banco configurados.

## Contribuição e suporte

Abra uma [issue](https://github.com/MiguelSouza011/libraryapi/issues) para relatar problemas ou sugerir melhorias. Consulte o [código-fonte](https://github.com/MiguelSouza011/libraryapi) para detalhes de implementação.
