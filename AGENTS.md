# AGENTS.md — backend-inventory-labs

## Stack
- Java 17, Spring Boot 3.2.5, Maven (wrapper `./mvnw`), PostgreSQL 16
- JWT auth (jjwt 0.11.5), Lombok, Spring Data JPA, springdoc-openapi 2.5.0

## Quick commands
| Action | Command |
|---|---|
| Build | `./mvnw compile` |
| Run | `./mvnw spring-boot:run` |
| Test | `./mvnw test` |
| Package | `./mvnw package -DskipTests` |

## App config (`application.properties`)
- Port: **4000**, context-path: `/api` → all endpoints at `http://localhost:4000/api/...`
- DB: PostgreSQL `jdbc:postgresql://localhost:5432/db_peminjaman`, user `postgres`, password `postgres` (or via env vars `DB_HOST`, `DB_PORT`, `DB_USER`, `DB_PASSWORD`)
- JWT secret: `peminjaman_secret_key_yang_panjang_dan_aman_minimal_256bit`, expiration 24h
- DDL: `spring.jpa.hibernate.ddl-auto=update` — schema auto-created; do NOT commit a migration tool
- Swagger: `/api/swagger-ui.html`, API docs at `/api/v3/api-docs`

## Architecture
- Single-module Maven project, package `com.app.peminjaman`
- Layered: `controller/` → `service/` → `repository/` (Spring Data JPA)
- Controllers never return entities — always map to DTOs (`dto/request/`, `dto/response/`)
- `@RequiredArgsConstructor` for DI (no `@Autowired`)
- `@PreAuthorize` for method-level security (roles: ADMIN, PETUGAS, PEMINJAM)
- `@Transactional` on multi-write service methods
- All responses wrapped in `ApiResponse<T>` (success + message + data + timestamp)

## Business logic quirks (PeminjamanService)
- `createPeminjaman`: status `MENUNGGU`, validates stock/date, does NOT deduct
- `approvePeminjaman`: deducts `jumlah_tersedia`, status `DISETUJUI`
- `returnPeminjamanWithKondisi`: restores stock; if `RUSAK_BERAT` → updates barang's `kondisi`

## Testing
- Single smoke test (`PeminjamanApplicationTests`) — `@SpringBootTest` with context loading
- Requires a running PostgreSQL instance with database `db_peminjaman`
- No linter, formatter, or CI configured
- HTTP request snippets in `test.http` (VS Code REST Client format)

## Deploy with Docker Compose
```bash
docker compose up -d
```
- Starts PostgreSQL 16 on port **5433** + the app on port **4000**
- Schema auto-created via `ddl-auto=update`
- DB credentials configured via env vars (`DB_HOST`, `DB_PORT`, `DB_USER`, `DB_PASSWORD`)
- Expose publicly with `ngrok http 4000` (or deploy compose to a cloud VM)

## Java version note
- Code targets Java 17, but compiles/runs on Java 25 with Lombok **1.18.46** and explicit `annotationProcessorPaths` in `maven-compiler-plugin`

## Entity relationships
- `Barang` → `Kategori` (many-to-one)
- `Peminjaman` → `User` as peminjam (many-to-one), `User` as petugas (many-to-one)
- `DetailPeminjaman` → `Peminjaman` (many-to-one), `Barang` (many-to-one)

## Important files
- `walkthrough.md` — developer guide (note: port listed as 8080 is stale; actual port is 4000)
- `test.http` — REST Client test snippets
- `prompt_springboot_peminjaman.md` — original specification (Indonesian)
- `openapi-documentation.html` — static Swagger UI
