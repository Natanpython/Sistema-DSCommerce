# Sistema DSCommerce

API REST de e-commerce desenvolvida em Java com Spring Boot. O projeto reúne
catálogo de produtos, categorias, criação e consulta de pedidos e autenticação
com JWT, com permissões para clientes e administradores.

## Funcionalidades

- Consulta de produtos com paginação e filtro por nome.
- Cadastro, atualização e exclusão de produtos por administradores.
- Listagem de categorias.
- Criação de pedidos por clientes.
- Consulta de pedidos com controle de acesso.
- Consulta dos dados do usuário autenticado.
- Validação de dados e tratamento de erros da API.

## Tecnologias

| Tecnologia | Uso |
| --- | --- |
| Java 21 | Versão definida para compilação e CI |
| Spring Boot `4.1.1-SNAPSHOT` | Base da aplicação |
| Spring Web MVC | Endpoints REST |
| Spring Data JPA / Hibernate | Persistência e mapeamento de entidades |
| Spring Security / OAuth2 Authorization Server | Autenticação, JWT e autorização |
| H2 | Banco em memória no perfil `test` |
| Maven Wrapper | Build e execução sem instalação manual do Maven |
| JUnit / Spring Boot Test | Testes da aplicação |
| Node.js 24 | Validação do padrão de commits e títulos de PR |
| GitHub Actions | Integração contínua |

## Executando localmente

Requisitos: Git e JDK 21, com `JAVA_HOME` configurado. Node.js 24 é necessário
somente para executar as verificações de mensagens; a API não depende dele.
Na primeira execução, o Maven Wrapper precisa de acesso à internet para baixar
o Maven e as dependências.

```sh
git clone https://github.com/Natanpython/Sistema-DSCommerce.git
cd Sistema-DSCommerce
```

No Windows (PowerShell):

```powershell
.\mvnw.cmd spring-boot:run
```

No Linux ou macOS:

```sh
bash ./mvnw spring-boot:run
```

A API fica disponível em `http://localhost:8080`. O perfil padrão é `test`, com
banco H2 em memória e dados de exemplo de [import.sql](src/main/resources/import.sql).
Os dados desse banco não persistem após encerrar a aplicação.

Exemplo de consulta pública no PowerShell:

```powershell
Invoke-RestMethod 'http://localhost:8080/products?name=Phone&page=0&size=10'
```

No Linux ou macOS:

```sh
curl 'http://localhost:8080/products?name=Phone&page=0&size=10'
```

### Console H2

Com a aplicação em execução no perfil `test`, acesse `http://localhost:8080/h2-console`:

| Campo | Valor |
| --- | --- |
| JDBC URL | `jdbc:h2:mem:testdb` |
| User Name | `sa` |
| Password | Deixar em branco |

### Configuração

As variáveis abaixo são lidas por [application.properties](src/main/resources/application.properties):

| Variável | Padrão | Finalidade |
| --- | --- | --- |
| `APP_PROFILE` | `test` | Perfil ativo do Spring |
| `CLIENT_ID` | `myclientid` | Identificação do cliente OAuth2 |
| `CLIENT_SECRET` | `myclientsecret` | Segredo do cliente OAuth2 para desenvolvimento |
| `JWT_DURATION` | `86400` | Duração do token em segundos |
| `CORS_ORIGINS` | `http://localhost:3000,http://localhost:5173` | Origens permitidas, separadas por vírgula |

Exemplo para alterar a duração do token antes de iniciar no PowerShell:

```powershell
$env:JWT_DURATION = '3600'
.\mvnw.cmd spring-boot:run
```

O repositório fornece configuração de banco para o perfil `test`. Outros ambientes
precisam de configuração própria de persistência e credenciais.

## Endpoints

Os caminhos abaixo são relativos a `http://localhost:8080`.

| Método | Caminho | Descrição | Acesso |
| --- | --- | --- | --- |
| GET | `/products` | Listar produtos; aceita `name`, `page`, `size` e `sort` | Público |
| GET | `/products/{id}` | Consultar produto | Público |
| POST | `/products` | Cadastrar produto | Administrador |
| PUT | `/products/{id}` | Atualizar produto | Administrador |
| DELETE | `/products/{id}` | Excluir produto | Administrador |
| GET | `/categories` | Listar categorias | Público |
| POST | `/orders` | Criar pedido | Cliente |
| GET | `/orders/{id}` | Consultar pedido | Administrador ou cliente dono do pedido |
| GET | `/users/me` | Consultar usuário autenticado | Cliente ou administrador |
| POST | `/oauth2/token` | Obter token | Credenciais do cliente OAuth2 e do usuário |

A autenticação implementa um grant customizado `password`. Para obter um token,
envie ao endpoint `/oauth2/token` uma requisição `application/x-www-form-urlencoded`
com `grant_type=password`, `username`, `password` e, opcionalmente, `scope=read write`.
Autentique o cliente OAuth2 com HTTP Basic usando `CLIENT_ID` e `CLIENT_SECRET`.
Nas rotas protegidas, envie o token retornado no cabeçalho:

```text
Authorization: Bearer <access_token>
```

## Estrutura do projeto

```text
.github/
  workflows/ci.yml           # Pipeline de validação e build
  pull_request_template.md  # Modelo de descrição de PR
scripts/                    # Validador de mensagens e seus testes
src/main/java/com/devSuperior/DSCommerci/
  config/                   # Segurança, OAuth2 e CORS
  controller/               # Endpoints e tratamento de exceções
  dto/                      # Objetos de entrada e saída da API
  entities/                 # Entidades do domínio
  projections/              # Projeções de consultas
  repositories/             # Acesso a dados
  services/                 # Regras de negócio
src/main/resources/         # Configurações e dados de exemplo
src/test/                   # Testes Java
CONTRIBUTING.md              # Convenções e fluxo de contribuição
pom.xml                     # Dependências e configuração Maven
```

## Build e testes

No Windows:

```powershell
.\mvnw.cmd -B -ntp verify
```

No Linux ou macOS:

```sh
bash ./mvnw -B -ntp verify
```

O comando compila, executa os testes e gera o JAR em
`target/DSCommerci-0.0.1-SNAPSHOT.jar`. Para executá-lo:

```sh
java -jar target/DSCommerci-0.0.1-SNAPSHOT.jar
```

Para testar o validador e conferir um título de commit ou PR:

```sh
node --test scripts/validate-commit.test.mjs
node scripts/validate-commit.mjs "feat(products): adicionar busca por nome"
```

A suíte Java atual verifica a inicialização do contexto Spring. Os testes do
validador cobrem mensagens válidas e inválidas, limite de tamanho e leitura de
arquivos de mensagem e eventos de PR. Testes de regras de negócio devem acompanhar
a evolução das funcionalidades.

## Integração contínua e contribuição

O workflow [CI](.github/workflows/ci.yml) possui dois checks:

- **Commit policy:** testa o validador e, nas PRs, verifica o título.
- **Build and tests:** executa Maven `verify` com Java 21.

Ele é acionado em abertura e atualização de PRs, inclusive edição de título,
pushes em `main` e `master`, eventos de fila de merge e execução manual.

O padrão de mensagem é `tipo(escopo): descrição`, por exemplo:

```text
feat(products): adicionar busca por nome
fix(orders): corrigir cálculo do total
docs: documentar execução local
```

O fluxo previsto usa **Squash and merge** com o título validado da PR. Para impedir
merges com checks reprovados, configure a proteção da branch no GitHub conforme
o guia [CONTRIBUTING.md](CONTRIBUTING.md).

O projeto utiliza uma versão `SNAPSHOT` do Spring Boot: a resolução do build depende
também da disponibilidade do repositório de snapshots configurado no POM.
