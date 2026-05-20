# PROMPT: Generate Spring Boot Backend API — Sistem Peminjaman Barang

---

## 🎯 TUJUAN

Buat **REST API backend lengkap** untuk sistem peminjaman barang menggunakan:
- **Java 17**
- **Spring Boot 3.x**
- **Maven** (build tool)
- **MySQL 8.x** (database)
- **Spring Security + JWT** (autentikasi)
- **Spring Data JPA + Hibernate** (ORM)

Hasilkan **semua file** dengan kode lengkap, tidak boleh ada kode yang disingkat (jangan tulis `// ... rest of code`).

---

## 📁 STRUKTUR PROJECT WAJIB

```
src/
└── main/
    ├── java/com/app/peminjaman/
    │   ├── PeminjamanApplication.java
    │   ├── config/
    │   │   ├── SecurityConfig.java
    │   │   └── JwtConfig.java
    │   ├── controller/
    │   │   ├── AuthController.java
    │   │   ├── UserController.java
    │   │   ├── KategoriController.java
    │   │   ├── BarangController.java
    │   │   ├── PeminjamanController.java
    │   │   └── DetailPeminjamanController.java
    │   ├── dto/
    │   │   ├── request/
    │   │   │   ├── LoginRequest.java
    │   │   │   ├── RegisterRequest.java
    │   │   │   ├── KategoriRequest.java
    │   │   │   ├── BarangRequest.java
    │   │   │   ├── PeminjamanRequest.java
    │   │   │   └── DetailPeminjamanRequest.java
    │   │   └── response/
    │   │       ├── ApiResponse.java        ← wrapper semua response
    │   │       ├── AuthResponse.java
    │   │       ├── UserResponse.java
    │   │       ├── KategoriResponse.java
    │   │       ├── BarangResponse.java
    │   │       ├── PeminjamanResponse.java
    │   │       └── DetailPeminjamanResponse.java
    │   ├── entity/
    │   │   ├── User.java
    │   │   ├── Kategori.java
    │   │   ├── Barang.java
    │   │   ├── Peminjaman.java
    │   │   └── DetailPeminjaman.java
    │   ├── enums/
    │   │   ├── RoleEnum.java
    │   │   ├── StatusPeminjamanEnum.java
    │   │   └── KondisiEnum.java
    │   ├── exception/
    │   │   ├── GlobalExceptionHandler.java
    │   │   ├── ResourceNotFoundException.java
    │   │   └── BadRequestException.java
    │   ├── repository/
    │   │   ├── UserRepository.java
    │   │   ├── KategoriRepository.java
    │   │   ├── BarangRepository.java
    │   │   ├── PeminjamanRepository.java
    │   │   └── DetailPeminjamanRepository.java
    │   ├── security/
    │   │   ├── JwtTokenProvider.java
    │   │   ├── JwtAuthenticationFilter.java
    │   │   └── UserDetailsServiceImpl.java
    │   └── service/
    │       ├── AuthService.java
    │       ├── UserService.java
    │       ├── KategoriService.java
    │       ├── BarangService.java
    │       ├── PeminjamanService.java
    │       └── DetailPeminjamanService.java
    └── resources/
        └── application.properties
pom.xml
```

---

## 🗄️ DATABASE SCHEMA (MySQL)

Generate file SQL migration atau pastikan entity JPA menghasilkan tabel berikut persis:

```sql
-- Tabel USER
CREATE TABLE user (
    id_user     INT AUTO_INCREMENT PRIMARY KEY,
    nama        VARCHAR(100) NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        ENUM('ADMIN', 'PETUGAS', 'PEMINJAM') NOT NULL DEFAULT 'PEMINJAM',
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabel KATEGORI
CREATE TABLE kategori (
    id_kategori    INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori  VARCHAR(100) NOT NULL,
    deskripsi      TEXT
);

-- Tabel BARANG
CREATE TABLE barang (
    id_barang       INT AUTO_INCREMENT PRIMARY KEY,
    id_kategori     INT NOT NULL,
    nama_barang     VARCHAR(150) NOT NULL,
    kode_barang     VARCHAR(50) NOT NULL UNIQUE,
    jumlah_total    INT NOT NULL DEFAULT 0,
    jumlah_tersedia INT NOT NULL DEFAULT 0,
    kondisi         ENUM('BAIK', 'RUSAK_RINGAN', 'RUSAK_BERAT') NOT NULL DEFAULT 'BAIK',
    lokasi          VARCHAR(100),
    CONSTRAINT fk_barang_kategori FOREIGN KEY (id_kategori) REFERENCES kategori(id_kategori)
);

-- Tabel PEMINJAMAN
CREATE TABLE peminjaman (
    id_peminjaman  INT AUTO_INCREMENT PRIMARY KEY,
    id_peminjam    INT NOT NULL,
    id_petugas     INT,
    tgl_pinjam     DATE NOT NULL,
    tgl_kembali    DATE NOT NULL,
    status         ENUM('MENUNGGU', 'DISETUJUI', 'DIPINJAM', 'DIKEMBALIKAN', 'DITOLAK') NOT NULL DEFAULT 'MENUNGGU',
    catatan        TEXT,
    CONSTRAINT fk_peminjaman_peminjam FOREIGN KEY (id_peminjam) REFERENCES user(id_user),
    CONSTRAINT fk_peminjaman_petugas  FOREIGN KEY (id_petugas)  REFERENCES user(id_user)
);

-- Tabel DETAIL_PEMINJAMAN
CREATE TABLE detail_peminjaman (
    id_detail       INT AUTO_INCREMENT PRIMARY KEY,
    id_peminjaman   INT NOT NULL,
    id_barang       INT NOT NULL,
    jumlah          INT NOT NULL DEFAULT 1,
    kondisi_kembali ENUM('BAIK', 'RUSAK_RINGAN', 'RUSAK_BERAT'),
    CONSTRAINT fk_detail_peminjaman FOREIGN KEY (id_peminjaman) REFERENCES peminjaman(id_peminjaman),
    CONSTRAINT fk_detail_barang     FOREIGN KEY (id_barang)     REFERENCES barang(id_barang)
);
```

---

## 🔧 KONFIGURASI `pom.xml`

Gunakan dependency berikut (lengkap dengan versi):

```xml
<dependencies>
  <!-- Spring Boot Starters -->
  <dependency>spring-boot-starter-web</dependency>
  <dependency>spring-boot-starter-data-jpa</dependency>
  <dependency>spring-boot-starter-security</dependency>
  <dependency>spring-boot-starter-validation</dependency>

  <!-- MySQL Driver -->
  <dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
  </dependency>

  <!-- JWT -->
  <dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.11.5</version>
  </dependency>
  <dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.11.5</version>
    <scope>runtime</scope>
  </dependency>
  <dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.11.5</version>
    <scope>runtime</scope>
  </dependency>

  <!-- Lombok -->
  <dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
  </dependency>

  <!-- Test -->
  <dependency>spring-boot-starter-test</dependency>
</dependencies>
```

---

## ⚙️ `application.properties`

```properties
spring.application.name=peminjaman-api

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/db_peminjaman?useSSL=false&serverTimezone=Asia/Jakarta
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

# JWT
app.jwt.secret=peminjaman_secret_key_yang_panjang_dan_aman_minimal_256bit
app.jwt.expiration=86400000

# Server
server.port=8080
server.servlet.context-path=/api
```

---

## 🏗️ ENTITY CLASSES (Detail Spesifikasi)

### `User.java`
- Annotasi: `@Entity`, `@Table(name = "user")`, `@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@Builder`
- Field `role` menggunakan `@Enumerated(EnumType.STRING)`
- Field `created_at` menggunakan `@CreationTimestamp`
- Implements `UserDetails` dari Spring Security
- Override method: `getAuthorities()`, `isAccountNonExpired()`, `isAccountNonLocked()`, `isCredentialsNonExpired()`, `isEnabled()`

### `Kategori.java`
- Annotasi: `@Entity`, `@Table(name = "kategori")`, `@Data`, `@Builder`
- Relasi: `@OneToMany(mappedBy = "kategori", cascade = CascadeType.ALL, fetch = FetchType.LAZY)` ke `List<Barang>`

### `Barang.java`
- Annotasi: `@Entity`, `@Table(name = "barang")`, `@Data`, `@Builder`
- Relasi: `@ManyToOne(fetch = FetchType.LAZY)` + `@JoinColumn(name = "id_kategori")` ke `Kategori`
- Field `kondisi` menggunakan `@Enumerated(EnumType.STRING)`

### `Peminjaman.java`
- Annotasi: `@Entity`, `@Table(name = "peminjaman")`, `@Data`, `@Builder`
- Dua relasi ke User:
  - `@ManyToOne @JoinColumn(name = "id_peminjam")` → `User peminjam`
  - `@ManyToOne @JoinColumn(name = "id_petugas")` → `User petugas`
- Field `status` menggunakan `@Enumerated(EnumType.STRING)`
- Relasi: `@OneToMany(mappedBy = "peminjaman", cascade = CascadeType.ALL)` ke `List<DetailPeminjaman>`

### `DetailPeminjaman.java`
- Annotasi: `@Entity`, `@Table(name = "detail_peminjaman")`, `@Data`, `@Builder`
- `@ManyToOne @JoinColumn(name = "id_peminjaman")` → `Peminjaman`
- `@ManyToOne @JoinColumn(name = "id_barang")` → `Barang`
- Field `kondisi_kembali` menggunakan `@Enumerated(EnumType.STRING)`, boleh null

---

## 🔒 SECURITY & JWT

### `JwtTokenProvider.java` — wajib mengandung method:
- `String generateToken(UserDetails userDetails)`
- `String getUsernameFromToken(String token)`
- `boolean validateToken(String token)`
- `Date getExpirationFromToken(String token)`

### `JwtAuthenticationFilter.java`
- Extends `OncePerRequestFilter`
- Extract Bearer token dari header `Authorization`
- Set `SecurityContextHolder` jika token valid

### `SecurityConfig.java`
- Gunakan `SecurityFilterChain` (bukan `WebSecurityConfigurerAdapter`)
- Whitelist endpoint publik: `POST /auth/login`, `POST /auth/register`
- Semua endpoint lain wajib authenticated
- Tambahkan `JwtAuthenticationFilter` sebelum `UsernamePasswordAuthenticationFilter`
- Disable CSRF, set session policy ke STATELESS
- Konfigurasi CORS untuk `*` (development)

---

## 📨 FORMAT RESPONSE STANDAR

**Semua endpoint** wajib mengembalikan wrapper `ApiResponse<T>`:

```java
// ApiResponse.java
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private LocalDateTime timestamp;

    public static <T> ApiResponse<T> ok(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .data(null)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
```

Contoh response sukses:
```json
{
  "success": true,
  "message": "Data berhasil diambil",
  "data": { ... },
  "timestamp": "2024-01-15T10:30:00"
}
```

---

## 🌐 REST API ENDPOINTS

### Auth (`/auth`)
| Method | Endpoint         | Body                          | Response         | Auth |
|--------|-----------------|-------------------------------|-----------------|------|
| POST   | `/auth/login`    | `{email, password}`           | `{token, user}` | ❌   |
| POST   | `/auth/register` | `{nama, email, password, role}` | `{user}`      | ❌   |

### User (`/users`) — akses: ADMIN
| Method | Endpoint       | Keterangan            |
|--------|---------------|-----------------------|
| GET    | `/users`       | List semua user       |
| GET    | `/users/{id}`  | Detail user by id     |
| PUT    | `/users/{id}`  | Update user           |
| DELETE | `/users/{id}`  | Hapus user            |

### Kategori (`/kategori`) — akses: ADMIN, PETUGAS
| Method | Endpoint            | Keterangan              |
|--------|--------------------|-----------------------|
| GET    | `/kategori`         | List semua kategori    |
| GET    | `/kategori/{id}`    | Detail kategori        |
| POST   | `/kategori`         | Tambah kategori        |
| PUT    | `/kategori/{id}`    | Update kategori        |
| DELETE | `/kategori/{id}`    | Hapus kategori         |

### Barang (`/barang`) — akses: ADMIN, PETUGAS (write); semua role (read)
| Method | Endpoint          | Keterangan                     |
|--------|------------------|-------------------------------|
| GET    | `/barang`         | List semua barang              |
| GET    | `/barang/{id}`    | Detail barang                  |
| GET    | `/barang/search?q=` | Cari barang by nama/kode    |
| POST   | `/barang`         | Tambah barang                  |
| PUT    | `/barang/{id}`    | Update barang                  |
| DELETE | `/barang/{id}`    | Hapus barang                   |

### Peminjaman (`/peminjaman`)
| Method | Endpoint                        | Keterangan                                   | Akses         |
|--------|---------------------------------|----------------------------------------------|---------------|
| GET    | `/peminjaman`                   | List semua peminjaman                        | ADMIN, PETUGAS |
| GET    | `/peminjaman/{id}`              | Detail peminjaman beserta detail_peminjaman  | Semua         |
| GET    | `/peminjaman/my`                | Peminjaman milik user login                  | PEMINJAM      |
| POST   | `/peminjaman`                   | Buat pengajuan peminjaman baru               | PEMINJAM      |
| PUT    | `/peminjaman/{id}/setujui`      | Setujui peminjaman (isi id_petugas)          | PETUGAS, ADMIN|
| PUT    | `/peminjaman/{id}/tolak`        | Tolak peminjaman                             | PETUGAS, ADMIN|
| PUT    | `/peminjaman/{id}/kembalikan`   | Proses pengembalian barang                   | PETUGAS, ADMIN|

### Detail Peminjaman (`/detail-peminjaman`)
| Method | Endpoint                     | Keterangan                     |
|--------|------------------------------|-------------------------------|
| GET    | `/detail-peminjaman/{id}`    | Detail by id                   |
| POST   | `/detail-peminjaman`         | Tambah detail ke peminjaman    |
| PUT    | `/detail-peminjaman/{id}`    | Update kondisi kembali barang  |
| DELETE | `/detail-peminjaman/{id}`    | Hapus detail                   |

---

## 🔄 BUSINESS LOGIC WAJIB DI SERVICE

### `PeminjamanService.java` — logic kritis:

1. **Saat buat peminjaman baru (`createPeminjaman`)**:
   - Set `status = MENUNGGU` otomatis
   - Validasi `tgl_kembali > tgl_pinjam`
   - Validasi setiap barang di detail: `jumlah_tersedia >= jumlah yang diminta`
   - **JANGAN** kurangi stok dulu, tunggu disetujui

2. **Saat setujui (`approvePeminjaman`)**:
   - Set `status = DISETUJUI`, isi `id_petugas` dari user login
   - Kurangi `jumlah_tersedia` di tabel `barang` untuk setiap item di detail
   - Validasi stok masih cukup sebelum approve

3. **Saat kembalikan (`returnPeminjaman`)**:
   - Set `status = DIKEMBALIKAN`
   - Tambah kembali `jumlah_tersedia` di tabel `barang`
   - Update `kondisi_kembali` di setiap `detail_peminjaman`
   - Jika `kondisi_kembali = RUSAK_BERAT`, update `kondisi` barang menjadi `RUSAK_BERAT`

4. **Saat tolak (`rejectPeminjaman`)**:
   - Set `status = DITOLAK`
   - Stok tidak berubah (karena belum dikurangi)

### `BarangService.java`:
- Saat hapus barang, cek apakah ada peminjaman aktif (status DISETUJUI/DIPINJAM), jika ada lempar `BadRequestException`

---

## ⚠️ EXCEPTION HANDLING

### `GlobalExceptionHandler.java` — tangani semua exception:

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse<?>> handleBadRequest(BadRequestException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<?>> handleValidation(MethodArgumentNotValidException ex) {
        String errorMessage = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(errorMessage));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<?>> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error("Akses ditolak: tidak punya izin"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleGeneral(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Terjadi kesalahan server: " + ex.getMessage()));
    }
}
```

---

## ✅ VALIDASI DTO (Gunakan Jakarta Bean Validation)

### `PeminjamanRequest.java`:
```java
@NotNull(message = "Tanggal pinjam wajib diisi")
private LocalDate tglPinjam;

@NotNull(message = "Tanggal kembali wajib diisi")
private LocalDate tglKembali;

@NotEmpty(message = "Detail peminjaman tidak boleh kosong")
private List<DetailPeminjamanRequest> details;
```

### `BarangRequest.java`:
```java
@NotBlank(message = "Nama barang wajib diisi")
private String namaBarang;

@NotBlank(message = "Kode barang wajib diisi")
private String kodeBarang;

@NotNull @Min(value = 0, message = "Jumlah tidak boleh negatif")
private Integer jumlahTotal;

@NotNull
private Integer idKategori;
```

---

## 📋 ENUM DEFINITIONS

```java
// RoleEnum.java
public enum RoleEnum { ADMIN, PETUGAS, PEMINJAM }

// StatusPeminjamanEnum.java
public enum StatusPeminjamanEnum { MENUNGGU, DISETUJUI, DIPINJAM, DIKEMBALIKAN, DITOLAK }

// KondisiEnum.java
public enum KondisiEnum { BAIK, RUSAK_RINGAN, RUSAK_BERAT }
```

---

## 📌 ATURAN CODING WAJIB DIIKUTI

1. **Gunakan Lombok** (`@Data`, `@Builder`, `@RequiredArgsConstructor`, dll) di semua class yang sesuai
2. **Gunakan `@RequiredArgsConstructor`** di Service dan Controller untuk injeksi dependency (bukan `@Autowired`)
3. **Jangan return Entity langsung** dari Controller, selalu gunakan DTO Response
4. **Setiap Service method** wajib lempar `ResourceNotFoundException` jika data tidak ditemukan
5. **Password harus di-encode** menggunakan `BCryptPasswordEncoder`
6. **Endpoint yang butuh auth** wajib extract user dari `SecurityContextHolder`
7. **Gunakan `@Transactional`** di method Service yang melakukan multiple write operations
8. **Format tanggal** konsisten: `yyyy-MM-dd` untuk request, ISO format untuk response
9. Tulis **komentar singkat** di atas setiap method service menjelaskan tujuannya

---

## 🧪 CONTOH OUTPUT YANG DIHARAPKAN

### GET `/peminjaman/{id}` Response:
```json
{
  "success": true,
  "message": "Data peminjaman ditemukan",
  "data": {
    "idPeminjaman": 1,
    "peminjam": {
      "idUser": 3,
      "nama": "Budi Santoso",
      "email": "budi@email.com"
    },
    "petugas": {
      "idUser": 2,
      "nama": "Andi Petugas"
    },
    "tglPinjam": "2024-01-15",
    "tglKembali": "2024-01-20",
    "status": "DISETUJUI",
    "catatan": "Untuk keperluan acara",
    "details": [
      {
        "idDetail": 1,
        "barang": {
          "idBarang": 5,
          "namaBarang": "Proyektor Epson",
          "kodeBarang": "PRY-001"
        },
        "jumlah": 1,
        "kondisiKembali": null
      }
    ]
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

---

> **CATATAN UNTUK MODEL**: Hasilkan **semua file satu per satu secara lengkap**. Mulai dari `pom.xml`, lalu `application.properties`, lalu Enum, Entity, Repository, Service, Controller secara berurutan. Jangan skip atau meringkas bagian manapun.
