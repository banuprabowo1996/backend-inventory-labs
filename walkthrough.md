# Walkthrough: Sistem Peminjaman Barang — Spring Boot Backend API

## Summary

Built a complete REST API backend for a laboratory item borrowing system using **Spring Boot 3.2.5**, **Java 17**, **Spring Security + JWT**, **Spring Data JPA**, and **MySQL**. Added **OpenAPI/Swagger** documentation as requested.

**Build Result:** ✅ `BUILD SUCCESS` — 48 source files compiled without errors.

---

## Project Structure

```
src/main/java/com/app/peminjaman/
├── PeminjamanApplication.java
├── config/
│   ├── JwtConfig.java
│   ├── OpenApiConfig.java          ← Swagger UI + JWT Bearer auth
│   └── SecurityConfig.java
├── controller/
│   ├── AuthController.java
│   ├── BarangController.java
│   ├── DetailPeminjamanController.java
│   ├── KategoriController.java
│   ├── PeminjamanController.java
│   └── UserController.java
├── dto/
│   ├── request/  (6 files)
│   └── response/ (7 files)
├── entity/       (5 files)
├── enums/        (3 files)
├── exception/    (3 files)
├── repository/   (5 files)
├── security/     (3 files)
└── service/      (6 files)
```

---

## Key Features Implemented

### Authentication & Security
- JWT-based stateless authentication
- BCrypt password encoding
- Role-based access: `ADMIN`, `PETUGAS`, `PEMINJAM`
- Public endpoints: `/auth/login`, `/auth/register`
- Method-level security via `@PreAuthorize`

### Business Logic (PeminjamanService)
- **Create**: Status set to `MENUNGGU`, validates dates and stock availability, does NOT deduct stock
- **Approve**: Deducts `jumlah_tersedia`, sets `id_petugas`, status → `DISETUJUI`
- **Reject**: Status → `DITOLAK`, no stock changes
- **Return**: Restores `jumlah_tersedia`, updates `kondisi_kembali`, if `RUSAK_BERAT` → updates barang kondisi

### OpenAPI / Swagger
- Accessible at: `http://localhost:8080/api/swagger-ui.html`
- API docs at: `http://localhost:8080/api/v3/api-docs`
- JWT Bearer authentication configured in Swagger UI
- All controllers annotated with `@Tag` and `@Operation`

### Standard API Response
All endpoints return `ApiResponse<T>` wrapper:
```json
{
  "success": true,
  "message": "...",
  "data": { ... },
  "timestamp": "2024-01-15T10:30:00"
}
```

---

## How to Run

1. Create MySQL database: `CREATE DATABASE db_peminjaman;`
2. Update `application.properties` if your MySQL credentials differ from `root/root`
3. Run: `.\mvnw.cmd spring-boot:run`
4. Open Swagger UI: `http://localhost:8080/api/swagger-ui.html`

---

## Verification

- `.\mvnw.cmd clean compile -DskipTests` → **BUILD SUCCESS** (48 source files, 5.1s)
