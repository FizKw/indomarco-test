# Indomarco Store API

Spring Boot service for provinces, branches, stores, store whitelists, JWT
authentication and audit logs.

## Prerequisites

- JDK 17 or newer (`java -version`)
- PostgreSQL 14 or newer, running and reachable
- Maven Wrapper is included, so a global Maven install is not required

## How to run

### 1. Create the database

```bash
psql -U postgres -c "CREATE DATABASE indomarco;"
```

Hibernate creates/updates the tables on startup (`ddl-auto=update`), so no
migration step is needed.

### 2. Configure the environment

Copy the template and fill in your local values:

```bash
cp .env.example .env
```

Windows:

```bat
copy .env.example .env
```

| Variable | Purpose | Example |
| --- | --- | --- |
| `SERVER_PORT` | HTTP port | `8080` |
| `DB_HOST` / `DB_PORT` | PostgreSQL host and port | `localhost` / `5432` |
| `DB_NAME` | Database name | `indomarco` |
| `DB_USERNAME` / `DB_PASSWORD` | Database credentials | `postgres` / `postgres` |
| `JWT_SECRET` | Signing key, **at least 32 characters** or startup fails | `change-this-to-at-least-32-characters-long` |
| `JWT_TYPE` | Authorization scheme | `Bearer` |
| `JWT_ACCESS_EXPIRATION` | Access-token lifetime in ms | `3600000` |
| `JWT_REFRESH_EXPIRATION` | Refresh-token lifetime in ms | `604800000` |
| `SPRING_PROFILES_ACTIVE` | Active profile | `dev` |

`.env` is imported automatically by `src/main/resources/application.yaml`.
The same values can be supplied as normal environment variables instead.

On the first start the application seeds master data and an admin account:

| Property | Default | Effect |
| --- | --- | --- |
| `app.seed.enabled` | `true` | Seed provinces, branches and stores |
| `app.seed.store-count` | `20` | Number of stores to create |
| `app.admin.email` | `admin@mail.com` | Seeded admin login |
| `app.admin.password` | `Admin123` | Seeded admin password |

Change the admin password and `JWT_SECRET` before using this outside a local
machine.

### 3. Start the application

```bash
./mvnw spring-boot:run
```

Windows:

```bat
mvnw.cmd spring-boot:run
```

Or build a jar and run it:

```bash
./mvnw clean package
java -jar target/serverapp-0.0.1-SNAPSHOT.jar
```

The API is then available at `http://localhost:8080` (or `SERVER_PORT`).

### 4. Verify it is running

Log in with the seeded admin account:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@mail.com","password":"Admin123"}'
```

Copy `access_token` from the response and call a protected endpoint:

```bash
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/branch?provinceId=1"
```

Available list endpoints and filters:

| Endpoint | Query parameters |
| --- | --- |
| `GET /api/province` | `keyword`, `active`, pagination |
| `GET /api/branch` | `keyword`, `active`, `provinceId`, pagination |
| `GET /api/store` | `keyword`, `province`, `active`, `branchId`, pagination |
| `GET /api/store/whitelist` | `keyword`, `active`, `branchId`, pagination |
| `GET /api/audit` | pagination |

Authentication endpoints:

| Endpoint | Body |
| --- | --- |
| `POST /api/auth/login` | `email`, `password` |
| `POST /api/auth/register` | `name`, `email`, `password` |
| `POST /api/auth/refresh-token` | `refresh_token` |
| `POST /api/auth/logout` | `refresh_token` |

## How to test

The test suite runs entirely on H2; PostgreSQL is not required.

### All tests

```bash
./mvnw clean test
```

Windows:

```bat
mvnw.cmd clean test
```

The suite uses the `test` profile from
`src/test/resources/application-test.yml`:

- H2 in-memory: `jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1`
- `spring.jpa.hibernate.ddl-auto=create-drop`
- Seeder disabled by default so tests control their own data
- H2 is test-scoped in `pom.xml`

### Only the performance test

```bash
./mvnw test -Dtest=StoreSearchPerformanceTest
```

It loads 20,000 stores with a SQL script, searches by province through the real
repository/specification, and fails if the search takes longer than 5 seconds.

### Only one class or method

```bash
./mvnw test -Dtest=StoreQueryRepositoryTest
./mvnw test -Dtest=StoreQueryRepositoryTest#whitelistAppliesBranchFilter
```

### Test report

Results are written to:

```
target/surefire-reports/
```

> Note: this repository is on the Spring Boot 4.1.3 / Java 17 line. Test slice
> annotations therefore use the Boot 4 packages
> (`org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest`,
> `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`).