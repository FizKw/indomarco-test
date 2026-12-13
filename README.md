# Indomarco Store API

Spring Boot service for provinces, branches, stores, store whitelists, JWT
authentication and audit logs.

## User story coverage

| Story | How it is delivered |
| --- | --- |
| Search stores by province name | `GET /api/store?province=jawa` — case-insensitive substring match on the branch's province name (`StoreSpecification.province`). |
| Update or delete branch data | `PUT /api/branch/{id}` and `DELETE /api/branch/{id}`, both audited and guarded by `version`. |
| Only active, non-deleted data in responses | Soft delete on province/branch/store plus an `active` filter that is forced on every read; see "Data visibility rules". |
| Manage a whitelist shown across all provinces | `GET /api/store/whitelist` to read it and `PUT /api/store/whitelist` to replace it. The whitelist ignores the province filter and is excluded from the normal store list. |
| API access only after login | JWT filter on every request except `/api/auth/**`, with per-endpoint authorities (`SecurityConfig`, `@PreAuthorize`). |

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

## API reference

Every endpoint except `/api/auth/**` requires
`Authorization: Bearer <access_token>`. A missing or expired token answers
`401`; a valid token without the required authority answers `403`.

| Method | Path | Authority | Example | Purpose |
| --- | --- | --- | --- | --- |
| `POST` | `/api/auth/login` | public | `{"email":"admin@mail.com","password":"Admin123"}` | Issue an access + refresh token pair |
| `POST` | `/api/auth/register` | public | `{"name":"Budi","email":"budi@mail.com","password":"Budi12345"}` | Create an account with the `EMPLOYEE` role |
| `POST` | `/api/auth/refresh-token` | public | `{"refresh_token":"eyJhbGciOi..."}` | Exchange a refresh token for a new access token |
| `POST` | `/api/auth/logout` | public | `{"refresh_token":"eyJhbGciOi..."}` | Revoke a refresh token |
| `GET` | `/api/province` | `GET:PROVINCES` | `?keyword=jawa&active=true&page=0&size=10` | List provinces |
| `GET` | `/api/province/{id}` | `GET:PROVINCE` | `id = 1` | Get one province |
| `POST` | `/api/province` | `CREATE:PROVINCE` | `{"code":"PRV-01","name":"Provinsi Contoh","active":true}` | Create a province |
| `PUT` | `/api/province/{id}` | `UPDATE:PROVINCE` | `id = 1`, `{"code":"PRV-01","name":"DKI Jakarta","version":0}` | Update a province |
| `DELETE` | `/api/province/{id}` | `DELETE:PROVINCE` | `id = 1` | Delete a province |
| `GET` | `/api/branch` | `GET:BRANCHES` | `?provinceId=1&keyword=cabang&page=0&size=10` | List branches |
| `GET` | `/api/branch/{id}` | `GET:BRANCH` | `id = 3` | Get one branch |
| `POST` | `/api/branch` | `CREATE:BRANCH` | `{"code":"CBG-003","name":"Cabang Bandung","province_id":1}` | Create a branch |
| `PUT` | `/api/branch/{id}` | `UPDATE:BRANCH` | `id = 3`, `{"code":"CBG-003","name":"Cabang Bandung","province_id":1,"version":0}` | Update a branch |
| `DELETE` | `/api/branch/{id}` | `DELETE:BRANCH` | `id = 3` | Delete a branch |
| `GET` | `/api/store` | `GET:STORES` | `?province=jawa&active=true&branchId=3&page=0&size=10` | List stores, searchable by province |
| `GET` | `/api/store/whitelist` | `GET:STORES` | `?page=0&size=10` | List this account's whitelisted stores |
| `PUT` | `/api/store/whitelist` | `UPDATE:STORE` | `{"store_ids":[12,15,21]}` | Replace this account's whitelist |
| `GET` | `/api/store/{id}` | `GET:STORE` | `id = 12` | Get one store |
| `POST` | `/api/store` | `CREATE:STORE` | `{"code":"STR-012","name":"Toko Melati","branch_id":3}` | Create a store |
| `PUT` | `/api/store/{id}` | `UPDATE:STORE` | `id = 12`, `{"code":"STR-012","name":"Toko Melati","branch_id":3,"version":0}` | Update a store |
| `DELETE` | `/api/store/{id}` | `DELETE:STORE` | `id = 12` | Delete a store |
| `GET` | `/api/audit` | `GET:AUDIT_LOGS` | `?entityType=STORE&action=UPDATE&page=0&size=20` | List audit entries, newest first |

Path ids and the codes in bodies above are illustrative. Take the real `id`
and `version` from a `GET` response before calling `PUT`/`DELETE`; the seeded
data gives you 38 provinces (2 branches each) and 20 stores to try them on.
Bodies leave out `active` where it is optional — send `"active": false` to
deactivate instead of deleting. `entityType` accepts `PROVINCE`, `BRANCH`,
`STORE`, `USER`, `USER_WHITELIST`; `action` accepts `CREATE`, `UPDATE`,
`DELETE` (both exact match, case-insensitive).

### Query parameters

List endpoints share `page` (0-based, default `0`), `size` (default `10`,
`/api/audit` uses `20`) and `sort` (default `id`, `/api/audit` uses
`createdAt,desc`).

| Endpoint | Extra query parameters |
| --- | --- |
| `GET /api/province` | `keyword` (code or name contains), `active` |
| `GET /api/branch` | `keyword`, `active`, `provinceId` |
| `GET /api/store` | `keyword` (code or name contains), `province` (province **name** contains), `active`, `branchId` |
| `GET /api/store/whitelist` | `keyword`, `branchId` |
| `GET /api/audit` | `entityType`, `entityId`, `action` |

### Data visibility rules

These rules apply to every response, so no client has to filter anything:

- **Deleted rows never appear.** Provinces, branches and stores use soft
  delete: `DELETE` sets a `deleted` flag, the row stays in the database, and
  Hibernate excludes it from every query afterwards.
- **`active` is honoured but defaults to active-only.** Omitting `active`
  returns active rows only. `active=false` lists the deactivated rows and is
  the only way to see them; `active=true` is the default.
- **Store search by province** matches the branch's province name, case
  insensitively, anywhere in the name: `?province=jawa` returns stores in
  Jawa Barat, Jawa Tengah and Jawa Timur.
- **The whitelist is separate from the normal store list.** `GET /api/store`
  excludes the whitelisted stores so a store cannot appear twice on one screen,
  and `GET /api/store/whitelist` returns them regardless of province — the
  `province` filter is ignored there. The whitelist is always active-only.
- **The whitelist is per account, and `PUT` replaces it.** The body is the
  complete new selection; omitting a store id removes that store. The set
  belongs to the authenticated account, not to the store. All ids must exist
  and be active, otherwise the whole call fails with `404` and the previous
  selection is left untouched.

### Request and response bodies

JSON is `snake_case`. List endpoints return the same envelope:

```json
{
  "content": [
    {
      "id": 12,
      "code": "STR-012",
      "name": "Toko Melati",
      "branch_id": 3,
      "branch_name": "Cabang Bandung",
      "whitelisted": false,
      "active": true,
      "version": 0
    }
  ],
  "page": {
    "page_number": 0,
    "page_size": 10,
    "total_elements": 1,
    "total_pages": 1
  }
}
```

Request bodies per endpoint are in the `Example` column above.

`version` is optimistic locking. On `PUT` send the `version` you received from
the last read; a stale or missing value is rejected with `409`, so two admins
editing the same row cannot silently overwrite each other. Omit it on `POST`.

`POST` answers `201` with the created row, `PUT` answers `200` with the updated
row, and `DELETE` answers `204` with no body.

Error bodies share one shape (`errors` is present on validation failures only):

```json
{
  "timestamp": "2026-12-13T03:15:22.481Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/branch",
  "errors": [{ "field": "name", "message": "Name is required" }]
}
```

| Status | When |
| --- | --- |
| `400` | Validation failure, unreadable body, malformed query string |
| `401` | No token, bad token, wrong credentials |
| `403` | Authenticated but missing the required authority |
| `404` | Row does not exist, is inactive, or is soft deleted |
| `409` | Duplicate code or email, stale `version`, row locked by another transaction |

### Roles

Seeded on first start:

| Role | Privileges |
| --- | --- |
| `ADMIN` | Every `GET:*`, `CREATE:*`, `UPDATE:*`, `DELETE:*` privilege |
| `EMPLOYEE` | Read-only: every `GET:*` privilege |

`POST /api/auth/register` always creates an `EMPLOYEE`. To exercise
`PUT`/`DELETE` endpoints, log in as the seeded admin (`admin@mail.com` /
`Admin123`) instead of a self-registered account.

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

#### What each test class proves

| Test class | Rule it proves |
| --- | --- |
| `StoreQueryRepositoryTest` | Province search, active/deleted filtering, whitelist search ignoring the province filter, branch filter, and page 2 not repeating page 1. |
| `StoreSearchPerformanceTest` | A province search over 20,000 stores (seeded by `sql/seed-20000-stores.sql`) returns within 5 seconds. |
| `BranchQueryRepositoryTest` | The branch list honours the `provinceId` filter. |
| `FetchStrategyTest` | A branch page with its province is fetched in at most two queries (no N+1). |
| `StoreWhitelistServiceTest` | Whitelist add, replace, clear, and rejection of unknown/inactive store ids without losing the current selection. |
| `BranchServiceAuditTest` | Branch update/delete persist the change and an audit row with actor and timestamp; stale versions and inactive deletes are rejected; delete leaves no visible row. |
| `ProvinceControllerSecurityTest` | Protected endpoint returns 401 without a token, 200 with the right authority, and 403 with an authenticated but under-privileged token. |
| `BranchFilterBindingTest` | The `provinceId` query parameter reaches the controller filter. |
| `JwtConfigValidationTest` | A short or missing JWT secret / non-positive expiration fails context startup instead of degrading silently. |
| `SeederDisabledConfigTest` | `app.seed.enabled=false` leaves master data empty. |
| `SeederStoreCountConfigTest` | `app.seed.store-count=5` seeds exactly five stores, with no code change. |

## Test report

Results are written to:

```
target/surefire-reports/
```

> Note: this repository is on the Spring Boot 4.1.3 / Java 17 line. Test slice
> annotations therefore use the Boot 4 packages
> (`org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest`,
> `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`).