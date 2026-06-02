# TicketFlow

Projeto backend Java/Spring Boot para estudo de API REST, persistencia, seguranca JWT, testes, microservicos e processamento assincrono.

## Servicos

- `ticketflow-api`: servico principal de usuarios, autenticacao, chamados e comentarios.
- `notification-service`: servico auxiliar para receber, persistir e processar notificacoes em background.

O dominio principal permanece na `ticketflow-api`. O `notification-service` nao concentra regras de negocio de chamados.

## Stack

- Java 21
- Spring Boot
- Spring Web MVC
- Spring Data JPA
- Spring Security
- JWT
- Flyway
- PostgreSQL
- Docker Compose
- JUnit 5 e Mockito

## Como rodar localmente

Suba o PostgreSQL:

```powershell
docker compose up -d postgres
```

Rode a API principal:

```powershell
.\mvnw.cmd spring-boot:run
```

Rode o servico de notificacoes:

```powershell
.\mvnw.cmd -f notification-service\pom.xml spring-boot:run
```

## Como rodar com Docker Compose

Para subir PostgreSQL, API principal e servico de notificacoes:

```powershell
docker compose up --build
```

Servicos expostos:

- `ticketflow-api`: `http://localhost:8080`
- `notification-service`: `http://localhost:8089`
- PostgreSQL: `localhost:55432`

Swagger:

- API principal: `http://localhost:8080/swagger-ui.html`
- Notificacoes: `http://localhost:8089/swagger-ui.html`

## Usuario local de teste

Ao subir pelo Docker Compose, o perfil `dev` cria um ADMIN local quando ele ainda nao existir:

```text
email: admin@ticketflow.local
senha: admin123
```

Esse usuario e apenas para desenvolvimento local.

## Variaveis principais

- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`
- `SERVER_PORT`
- `JWT_SECRET`
- `JWT_EXPIRATION_SECONDS`
- `NOTIFICATION_SERVICE_URL`
- `NOTIFICATION_SERVICE_CONNECT_TIMEOUT_MS`
- `NOTIFICATION_SERVICE_READ_TIMEOUT_MS`
- `NOTIFICATION_PROCESSING_DELAY_MS`

## Endpoints principais

- `POST /auth/login`
- `GET /usuarios`
- `POST /chamados`
- `GET /chamados`
- `GET /chamados/{id}`
- `PATCH /chamados/{id}/status`
- `PATCH /chamados/{id}/atribuir`
- `POST /chamados/{id}/comentarios`
- `GET /chamados/{id}/comentarios`
- `POST /notifications`
- `GET /notifications`
- `GET /notifications/{id}`

## Regras de negocio atuais

- Chamado novo nasce com status `ABERTO`.
- `CLIENTE` visualiza apenas os proprios chamados.
- `ADMIN` possui visibilidade ampla.
- Atribuicao de responsavel e restrita por perfil.
- Chamado `CANCELADO` nao recebe comentario.
- Chamado `RESOLVIDO` recebe `data_conclusao`.
- Falha no envio de notificacao nao desfaz a operacao principal.

## Testes

API principal:

```powershell
.\mvnw.cmd test
```

Servico de notificacoes:

```powershell
.\mvnw.cmd -f notification-service\pom.xml test
```
