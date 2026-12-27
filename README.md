# Sistema DSCommerce

Aplicação de e-commerce para tecnologia, com API REST em Java/Spring Boot e uma loja em Next.js. O front consulta o catálogo, mantém a sessão no servidor e encaminha pedidos à API. O painel administrativo permite gerenciar produtos e consultar os pedidos registrados.

**API pública:** [sistema-dscommerce-production.up.railway.app](https://sistema-dscommerce-production.up.railway.app). A loja em Next.js está na pasta `front end`; o site da Netlify ainda precisa ser publicado e então pode ser ligado a este repositório.

## O que o projeto faz

- Mostra produtos e categorias com busca, ordenação e paginação.
- Permite que clientes entrem, mantenham um carrinho e registrem pedidos.
- Permite que administradores cadastrem, editem e excluam produtos.
- Lista os pedidos para administradores, com filtro por situação e detalhes de itens e pagamento registrado.
- Protege a API com Spring Security, permissões e tokens JWT.
- Oferece a loja responsiva em português e fluxo autenticado pelo servidor do Next.js.

## Contas de demonstração

Estas contas de exemplo são inseridas por `src/main/resources/import.sql` e podem ser usadas localmente quando o banco está semeado. O projeto também as disponibilizou no Railway.

| Perfil | E-mail | Senha |
| --- | --- | --- |
| Cliente | `maria@gmail.com` | `123456` |
| Administrador | `alex@gmail.com` | `123456` |

As contas são públicas e a conta administrativa permite alterar o catálogo e excluir produtos. São para avaliação do projeto com dados de demonstração. Não reutilize essas credenciais nem conecte a demonstração a dados privados. Para oferecer o portfólio publicamente, substitua ou desative as contas compartilhadas.

## Tecnologias

| Área | Tecnologias |
| --- | --- |
| Back-end | Java 21, Spring Boot, Spring Web MVC, Spring Security, OAuth2 Authorization Server |
| Persistência | Spring Data JPA, Hibernate, PostgreSQL; H2 para testes |
| Front-end | Next.js App Router, React, TypeScript, CSS |
| Interface | Lucide, fontes DM Sans e Manrope, ilustrações SVG próprias |
| Testes | JUnit, Spring Boot Test, Playwright e Google Chrome |
| Build e CI | Maven Wrapper, npm, GitHub Actions |
| Deploy | Railway para a API e PostgreSQL; Netlify para o front Next.js |

## Executar o back-end

Requisitos: JDK 21 e acesso à internet na primeira execução para baixar o Maven e as dependências.

No perfil de teste a API usa H2 em memória e o conjunto de dados de demonstração:

**Windows PowerShell**

```powershell
$env:APP_PROFILE = 'test'
.\mvnw.cmd -B -ntp spring-boot:run
```

**Linux ou macOS**

```sh
APP_PROFILE=test bash ./mvnw -B -ntp spring-boot:run
```

Acesse a loja em `http://localhost:3000` depois de iniciar o front. Para verificar a API isoladamente, consulte `http://localhost:8080/products?name=PC&page=0&size=8`. Os dados H2 são apagados ao encerrar a API.

### PostgreSQL e pgAdmin locais

O [Docker Compose](docker-compose.yml) inicia PostgreSQL em `localhost:5433` e pgAdmin em `http://localhost:5050`:

```sh
docker compose up -d
```

O pgAdmin usa a conta de demonstração `me@example.com` / `1234567`. Na conexão com o servidor Docker, use `pg-docker` como host e `5432` como porta. O compose cria um banco chamado `mydatabase`.

**A configuração exige atenção:** `application-dev.properties` aponta para `localhost:5433/dscommerci`. O banco do Compose e o perfil dev usam nomes diferentes. Para usar esse perfil, crie o banco `dscommerci` dentro do contêiner (`CREATE DATABASE dscommerci;`) ou ajuste um dos nomes. A senha local do PostgreSQL configurada no Compose e em `application-dev.properties` é `1234567`. Essa senha serve apenas para desenvolvimento.

O perfil `dev` usa `ddl-auto=none` e não cria as tabelas por você. Para uma avaliação sem configurar o schema PostgreSQL, use o perfil `test` e H2.

### Variáveis do back-end

| Variável | Desenvolvimento | Produção |
| --- | --- | --- |
| `APP_PROFILE` | `test` para H2 ou `dev` para o PostgreSQL local | `prod` |
| `DB_URL` | Usa o valor de `application-dev.properties` | URL JDBC, por exemplo `jdbc:postgresql://HOST:PORT/railway` |
| `DB_USERNAME` / `DB_PASSWORD` | Definidos no perfil dev | Credenciais privadas do serviço PostgreSQL |
| `CLIENT_ID` / `CLIENT_SECRET` | `myclientid` / `myclientsecret` | Defina valores privados no Railway |
| `JWT_DURATION` | `86400` segundos | Valor definido pelo serviço |
| `CORS_ORIGINS` | `http://localhost:3000,http://localhost:5173` | Origem HTTPS do site, se outro cliente chamar o back diretamente |

O front Next.js usa o back por rotas próprias do servidor. Esse caminho passa pelo mesmo domínio do site e não precisa que o navegador atravesse o CORS do Railway. Mantenha a configuração CORS para outros clientes que consumam diretamente a API.

## Executar o front-end

Requisitos: Node.js 22 ou superior, npm e Google Chrome estável instalado para os testes Playwright.

```sh
cd "front end"
npm ci
npm run dev
```

Abra `http://localhost:3000`. A pasta `front end` é independente e pode ser movida para outro repositório. Copie `.env.example` para `.env.local` para configurar a integração com o Railway. Os valores devem ser definidos no servidor Next.js; as credenciais não usam o prefixo `NEXT_PUBLIC_`.

Os logins estão na tabela acima. Após entrar como `alex@gmail.com`, acesse **Minha conta → Acessar painel administrativo** ou abra `/admin`.

Para build e execução local de produção:

```sh
npm run build
npm start
```

## Painel e pedidos

O painel `/admin` exige `ROLE_ADMIN`, verificado no servidor antes de renderizar a página e novamente em cada rota administrativa. O formulário de produto usa as categorias existentes no back. Produtos ligados a itens de pedidos não podem ser excluídos.

O painel exibe o status de cada pedido (`WAITING_PAYMENT`, `PAID`, `SHIPPED`, `DELIVERED` ou `CANCELED`) e qualquer pagamento persistido. Este projeto não processa pagamentos nem marca pedidos como pagos: não há gateway de pagamento integrado. O status e o registro de pagamento aparecem conforme os dados devolvidos pelo back.

## Endpoints da API

Todos os caminhos são relativos a `http://localhost:8080` ou ao endereço da API no Railway.

| Método | Rota | Permissão |
| --- | --- | --- |
| `GET` | `/products?name=&page=&size=&sort=` | Pública |
| `GET` | `/products/{id}` | Pública |
| `POST`, `PUT`, `DELETE` | `/products[/{id}]` | Administrador |
| `GET` | `/categories` | Pública |
| `POST` | `/oauth2/token` | Cliente OAuth2 e conta de usuário |
| `GET` | `/users/me` | Cliente ou administrador autenticado |
| `POST` | `/orders` | Cliente autenticado |
| `GET` | `/orders/{id}` | Administrador ou proprietário do pedido |
| `GET` | `/orders?status=&page=&size=` | Administrador autenticado |

O grant personalizado da API recebe `grant_type=password`, `username` e `password` como formulário `application/x-www-form-urlencoded`. As rotas protegidas recebem `Authorization: Bearer <token>`. A listagem de pedidos respeita a ordem mais recente primeiro e aceita filtros pelos valores de status acima.

## Testes

### Back-end

O perfil `test` usa H2, carrega o conjunto de exemplo e não altera o banco no Railway:

```powershell
./mvnw -B -ntp test "-Dspring.profiles.active=test"
```

No Windows, use `.\mvnw.cmd -B -ntp test "-Dspring.profiles.active=test"`. A suíte testa a inicialização, a listagem paginada e filtrada de pedidos, e o CRUD de produtos incluindo permissões de cliente/admin e exclusões bloqueadas por pedidos.

### Front-end

Na pasta `front end`:

```sh
npm ci
npm run build
npx playwright install --with-deps chrome
npm run test:e2e
```

Os testes iniciam dois servidores Next.js e um back de teste local. Eles exercitam a loja, o login, os pedidos, o painel administrativo, o CRUD, as permissões, os pagamentos exibidos e o layout móvel; não criam, alteram nem excluem dados da demonstração no Railway.

Para validar ambos os projetos pelo Maven, npm ou CI, o front e o back usam conjuntos de testes separados, cada um com seus próprios dados locais.

## Deploy e portfólio

### API no Railway

Conecte o repositório e configure `APP_PROFILE=prod`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `CLIENT_ID`, `CLIENT_SECRET`, `JWT_DURATION` e `CORS_ORIGINS` no serviço. `DB_URL` precisa estar em formato JDBC. O [Dockerfile](Dockerfile) oferece uma imagem Java 21 com build Maven e usa a porta `PORT` do Railway. A produção exige que o PostgreSQL esteja inicializado com o schema e os dados desejados; não envie tabelas ou contas privadas no README.

A rota administrativa `GET /orders` faz parte desta versão do back. Faça commit e push em `master` (ou `main`, conforme a branch ligada ao Railway) e aguarde o deploy bem-sucedido antes de usar o filtro e a lista real no painel.

### Loja na Netlify

Conecte o repositório na Netlify e use **Base directory** `front end`, **Build command** `npm run build` e **Publish directory** `.next`. Configure `BACKEND_URL`, `OAUTH_CLIENT_ID` e `OAUTH_CLIENT_SECRET` nas variáveis privadas da Netlify; o front precisa ser executado com o adaptador de Next.js, incluindo as rotas de servidor `/api`.

Escolha `natan-commerce` como nome do site, se disponível. Depois da publicação, confirme o domínio fornecido pela Netlify e só então atualize `CORS_ORIGINS` se outros clientes acessarem o back diretamente. A documentação de publicação está no [README do front](<front end/README.md>).

### GitHub e integração contínua

A [CI](.github/workflows/ci.yml) verifica as mensagens de commit e o título das PRs, testa o back com Maven e executa o build e os testes Playwright do front. Rode os testes localmente e crie uma PR pela branch principal para exibir os checks junto ao projeto no GitHub.

Commits e títulos de PR seguem Conventional Commits. Consulte [CONTRIBUTING.md](CONTRIBUTING.md) para ver exemplos e o fluxo de merge.

## Estrutura

```text
src/main/java/com/devSuperior/DSCommerci/  # API, autenticação e regras de negócio
src/main/resources/                        # perfis e dados de exemplo
src/test/                                  # testes de integração Java
front end/                                 # Next.js, painel e Playwright
.github/workflows/ci.yml                   # checks de Java, Node.js e Chrome
Dockerfile                                 # build e execução da API em Java 21
docker-compose.yml                         # PostgreSQL e pgAdmin para desenvolvimento
```
