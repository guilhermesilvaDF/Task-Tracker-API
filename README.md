# Task Manager API

API REST para gerenciamento de tarefas, feita com **Java 17** e **Spring Boot**.
Projeto de estudo com foco em boas práticas: arquitetura em camadas, DTOs, validação,
tratamento global de erros, migrations, testes automatizados e containerização.

## Tecnologias

- Java 17, Spring Boot (Web MVC, Data JPA, Validation)
- H2 (desenvolvimento) e PostgreSQL (produção)
- Flyway (migrations)
- springdoc-openapi (Swagger UI)
- JUnit 5, Mockito e MockMvc
- Docker, Docker Compose e GitHub Actions
- Lombok

## Como rodar

### Local (H2 em memória)

```bash
./mvnw spring-boot:run
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- Console H2: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:tasks`, usuário `sa`, senha vazia)

### Com Docker (app + PostgreSQL)

```bash
docker compose up --build
```

A API sobe em http://localhost:8080 usando o perfil `prod`.

### Testes

```bash
./mvnw verify
```

## Endpoints

| Método | Rota             | Descrição                                      | Sucesso        |
|--------|------------------|------------------------------------------------|----------------|
| GET    | `/tasks`         | Lista paginada. Filtro opcional `?completed=`  | 200            |
| GET    | `/tasks/{id}`    | Busca uma tarefa                               | 200            |
| POST   | `/tasks`         | Cria uma tarefa                                | 201            |
| PUT    | `/tasks/{id}`    | Atualiza uma tarefa                            | 200            |
| DELETE | `/tasks/{id}`    | Remove uma tarefa                              | 204            |

Paginação: `GET /tasks?page=0&size=10&sort=createdAt,desc`

### Exemplo

```bash
curl -X POST http://localhost:8080/tasks \
  -H "Content-Type: application/json" \
  -d '{"title": "Estudar Spring", "description": "Ler sobre JPA", "completed": false}'
```

Resposta (`201 Created`):

```json
{
  "id": 1,
  "title": "Estudar Spring",
  "description": "Ler sobre JPA",
  "completed": false,
  "createdAt": "2026-11-27T12:00:00Z"
}
```

Erro de validação (`400 Bad Request`):

```json
{
  "error": "Validation failed",
  "fields": { "title": "title is required" }
}
```

Tarefa inexistente (`404 Not Found`):

```json
{ "error": "Task not found with id 99" }
```

## Estrutura

```
src/main/java/com/example/demo
├── controller   # endpoints REST e tratamento global de erros
├── service      # regras de negócio e transações
├── repository   # acesso a dados (Spring Data JPA)
├── model        # entidades JPA
├── dto          # objetos de entrada e saída da API
└── exception    # exceções de domínio
```

## Próximos passos

- Autenticação com Spring Security + JWT e relação usuário ↔ tarefa
- Campos de prioridade e data limite
- Testes de integração com Testcontainers
