# ServiceHub API

API REST de marketplace de serviços. Java 21, Spring Boot 3.3, PostgreSQL.

## Como rodar

```bash
docker compose up -d --build
```

- API: http://localhost:8090/api/v1/info
- Swagger: http://localhost:8090/docs

## Como testar

```bash
./mvnw test
```

O teste com PostgreSQL real (Testcontainers) exige o Docker ligado.

## Variáveis de ambiente

Opcionais no Compose, que tem valores padrão só para desenvolvimento. Para trocar, copie `.env.example` para `.env`.

| Variável | Para que serve |
|---|---|
| `DB_USERNAME`, `DB_PASSWORD` | Credenciais do PostgreSQL |
| `JWT_SECRET` | Segredo do JWT (mínimo de 32 caracteres) |
| `CORS_ALLOWED_ORIGINS` | Origens liberadas no CORS (padrão `http://localhost:5173`) |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Criam o primeiro administrador, se definidas |
