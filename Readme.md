# Weekly 9 - KodaDesk – Helpdesk Management System

## 1. Application Overview

KodaDesk merupakan aplikasi backend yang dirancang untuk membantu pengelolaan laporan permasalahan pengguna.

Melalui aplikasi ini, pengguna dapat membuat dan mengelola Ticket, mengelompokkan laporan berdasarkan Category, serta mengunggah dan mengunduh dokumen pendukung.

Setiap Ticket memiliki informasi sebagai berikut:

- Report Number
- Title
- Description
- Reporter
- Category
- Priority
- Status
- Created At

Aplikasi menggunakan pendekatan layered architecture untuk memisahkan tanggung jawab antara Controller, Service, Repository, Model, dan DTO.

Tujuan utama project ini adalah membangun aplikasi Spring Boot yang mudah dikembangkan, dipelihara, dan diuji dengan menerapkan konsep fundamental pengembangan backend.

### Teknologi yang Digunakan

| Teknologi | Kegunaan |
|---|---|
| Java 25 | Bahasa pemrograman |
| Spring Boot | Framework aplikasi |
| Maven | Build dan dependency management |
| Spring Web MVC | Pengembangan REST API |
| Jakarta Bean Validation | Validasi request |
| JUnit 5 | Automated testing |
| Mockito | Mocking dependency |
| MockMvc | Pengujian Controller |
| Spring AOP | Monitoring waktu eksekusi Service |
| SLF4J & Logback | Application logging |
| Spring Boot Actuator | Health check dan application metrics |
| OpenAPI | Dokumentasi REST API |
| In-Memory Repository | Penyimpanan data sementara |

---

## 2. Features

### 2.1 Ticket Management

Menyediakan operasi CRUD untuk mengelola laporan permasalahan pengguna.

Fitur yang tersedia:

- Membuat Ticket baru.
- Menampilkan seluruh Ticket.
- Menampilkan Ticket berdasarkan ID.
- Memperbarui Ticket.
- Menghapus Ticket.
- Mengatur status awal Ticket menjadi OPEN.
- Memvalidasi keunikan Report Number.
- Memvalidasi field wajib dan batas maksimal karakter.

**Priority Ticket:**

- LOW
- MEDIUM
- HIGH
- CRITICAL

**Status Ticket:**

Ticket yang berhasil dibuat akan memiliki status awal OPEN.

### 2.2 Category Management

Menyediakan operasi CRUD untuk mengelola kategori laporan.

Fitur yang tersedia:

- Membuat Category baru.
- Menampilkan seluruh Category.
- Menampilkan Category berdasarkan ID.
- Memperbarui Category.
- Menghapus Category.
- Mencegah duplikasi nama Category.

### 2.3 Secure File Upload and Download

Menyediakan pengelolaan dokumen pendukung pada Ticket.

Fitur yang tersedia:

- Mengunggah attachment menggunakan Multipart Request.
- Mengunduh attachment berdasarkan identifier.
- Menyimpan metadata file menggunakan In-Memory Repository.
- Menggunakan identifier yang dikelola aplikasi.
- Melakukan validasi terhadap file yang diunggah.


### 2.4 Data Processing and Pagination

Menyediakan mekanisme pengambilan dan pemrosesan data Ticket.

Fitur yang tersedia:

- Mengambil data Ticket menggunakan cursor-based pagination.
- Menggunakan Java Stream API untuk pemrosesan koleksi.
- Menggunakan parameter afterId dan size untuk pagination.

Contoh request:

```http
GET /api/v1/ticket/pagination?afterId=0&size=10
```

Response pagination berisi daftar Ticket dan nextCursor yang digunakan untuk mengambil halaman berikutnya.

**Pengembangan lanjutan sesuai requirement Weekly 9:**


- Export Ticket Report dalam format CSV.
- Pencegahan CSV Formula Injection.


### 2.5 Middleware and API Security

Aplikasi memanfaatkan komponen Spring MVC untuk memproses HTTP Request.

Fitur yang diterapkan atau menjadi bagian dari pengembangan:

- Servlet Filter untuk pemrosesan request.
- HandlerInterceptor untuk logging dan request handling.
- Spring AOP untuk monitoring waktu eksekusi Service Layer.
- Global CORS Configuration.
- HTTP Security Headers.
- Konfigurasi berdasarkan Spring Profile.

### 2.6 Observability and Application Configuration

Menyediakan mekanisme monitoring dan logging aplikasi.

**Correlation ID**

- Membuat Correlation ID
- Menyimpan Correlation ID menggunakan MDC.
- Menampilkan Correlation ID pada application log.
- Mengembalikan X-Correlation-ID melalui HTTP response header.

**Application Logging**

- Menggunakan SLF4J dan Logback.
- Menggunakan log level sesuai kondisi aplikasi.
- Menghindari pencatatan informasi sensitif pada application log.

**Spring Boot Actuator**

Menyediakan endpoint untuk memeriksa kondisi aplikasi dan melihat application metrics.

endpoint:

```http
### Health
GET {{baseUrl}}/actuator/health

### Health storage
GET {{baseUrl}}/actuator/health/fileStorage

### Metrics
GET {{baseUrl}}/actuator/metrics/http.server.requests?status=404

### list semua uri
GET {{baseUrl}}/actuator/metrics/http.server.requests

### metric Melihat request Ticket
GET {{baseUrl}}/actuator/metrics/http.server.requests?tag=uri:/api/v1/ticket

### metric Melihat request Ticket dengan status 404
GET {{baseUrl}}/actuator/metrics/http.server.requests?tag=uri:/api/v1/ticket&tag=status:404

### metric melihat request category
GET {{baseUrl}}/actuator/metrics/http.server.requests?tag=uri:/api/v1/category

### metric melihat request category dengan response 200
GET {{baseUrl}}/actuator/metrics/http.server.requests?tag=uri:/api/v1/category&tag=status:200


### Logger
GET {{baseUrl}}/actuator/loggers

```

### 2.7 API Documentation

Menggunakan Swagger-ui.html untuk mendokumentasikan REST API.

---

## 3. Project Structure

Project menggunakan struktur package berdasarkan tanggung jawab masing-masing komponen.

```text
FrontEnd/
│
├── kodaweekly9frontend
│
kodaweekly9/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── koda/
│   │   │           └── kodaweekly9/
│   │   │               ├── attachment/
│   │   │               ├── common/
│   │   │               ├── config/
│   │   │               ├── controllers/
│   │   │               ├── dto/
│   │   │               ├── exception/
│   │   │               ├── models/
│   │   │               ├── report/
│   │   │               ├── repositories/
│   │   │               ├── services/
│   │   │               ├── storage/
│   │   │               └── KodaWeekly9Application.java
│   │   │
│   │   └── resources/
│   │       ├── http/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       ├── application-test.yml
│   │       └── application-prod.yml
│   │
│   └── test/
│       └── java/
│           └── com/
│               └── koda/
│                   └── kodaweekly9/
│                       ├── category/
│                       ├── storage/
│                       └── ticket/
├── pom.xml
└── README.md
```

## 4. Configuration

Konfigurasi aplikasi dikelola menggunakan Spring Boot Externalized Configuration dan Spring Profiles.

### 4.1 Application Configuration

File konfigurasi utama:

```text
src/main/resources/application.yml
```

konfigurasi:

```yaml
spring:
  application:
    name: kodaweekly9

  servlet:
    multipart:
      enabled: true
      max-file-size: "${kodaweekly9.storage.max-file-size-bytes}B"
      max-request-size: "${STORAGE_MAX_REQUEST_SIZE:6MB}"
      file-size-threshold: 0B

  mvc:
    problemdetails:
      enabled: true

  web:
    error:
      include-stacktrace: never
      include-message: never
    
  lifecycle:
    timeout-per-shutdown-phase: 30s

  jackson:
    deserialization:
      fail-on-unknown-properties: true
  
server:
  port: 2026
  shutdown: graceful

management:
  endpoints:
    web:
      exposure:
        include: health

  endpoint:
    health:
      show-details: always
      show-components: always
      probes:
        enabled: true
  
  metrics:
    enable:
      all: true

logging:
  level:
    root: INFO
    '[com.koda.kodaweekly9]': INFO
  
  pattern:
    level: "%5p [CorrelationId=%X{CorrelationId:-none}]"


kodaweekly9:
  ticket:
    max-page-size: 100
  
  structured:
    format:
      console: logstash
  
  export:
    enabled: false
  
  cors:
    allowed-origins: []
  
  storage:
    root-directory: ${STORAGE_ROOT:./storage/ticket}
    max-file-size-bytes: ${STORAGE_MAX_FILE_SIZE_BYTES:5242880}

springdoc:
  api-docs:
    enabled: false
  
  swagger-ui:
    csrf:
      enabled: false

```


### 4.2 Spring Profiles

Aplikasi mendukung pemisahan konfigurasi berdasarkan environment menggunakan Spring Profiles.

file konfigurasi:

```text
application.yml
application-dev.yml
application-prod.yml
application-test.yml
```

Menjalankan aplikasi menggunakan profile dev/prod/test:

```bash
$env:SPRING_PROFILES_ACTIVE="dev"
$env:SPRING_PROFILES_ACTIVE="prod"
$env:SPRING_PROFILES_ACTIVE="test"
```

### 4.3 In-Memory Repository

Aplikasi menggunakan In-Memory Repository sebagai mekanisme penyimpanan data.

Artinya:

- Tidak membutuhkan database relasional.
- Data dikelola di dalam memori aplikasi.
- Data dapat hilang ketika aplikasi dihentikan atau dijalankan ulang.
- Repository bertanggung jawab terhadap operasi penyimpanan dan pengambilan data.

### 4.4 CORS Configuration

CORS digunakan untuk mengatur komunikasi antara frontend dan backend yang memiliki origin berbeda.

Konfigurasi CORS mengatur:

- Allowed Origins.
- Allowed HTTP Methods.
- Allowed Request Headers.
- Exposed Response Headers.

Salah satu response header yang diekspos adalah:

```http
X-Correlation-ID
```

### 4.5 Logging Configuration

Aplikasi menggunakan SLF4J dan Logback untuk mencatat aktivitas aplikasi.

format log:

```text
%5p [CorrelationId=%X{CorrelationId:-none}]
```

Format tersebut membantu menghubungkan log yang berasal dari request yang sama.

---

## 5. How to Run

### 5.1 Prerequisites

Pastikan perangkat sudah memiliki:

- Java 25.
- Apache Maven.
- Git.

Aplikasi menggunakan In-Memory Repository sehingga tidak memerlukan instalasi atau konfigurasi database relasional.

### 5.2 Clone Repository

```bash
git clone <repository-url>
```

### 5.3 Masuk ke Project Directory

```bash
cd kodaweekly9
```

### 5.4 Build Application

Jalankan perintah berikut untuk melakukan build aplikasi:

```bash
mvn clean install
```

### 5.5 Run Application

Jalankan aplikasi menggunakan perintah:

```bash
mvn spring-boot:run
```

Untuk menjalankan aplikasi dengan profile `dev`:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### 5.6 Access Application

Base URL:

```text
http://localhost:2026
```

Base API URL:

```text
http://localhost:2026/api/v1
```

---

## 6. API Endpoints

### 6.1 Ticket Endpoints

| Method | Endpoint | Deskripsi |
|---|---|---|
| GET | `/api/v1/ticket` | Menampilkan seluruh Ticket |
| GET | `/api/v1/ticket/{id}` | Menampilkan Ticket berdasarkan ID |
| GET | `/api/v1/ticket/pagination` | Mengambil Ticket menggunakan pagination |
| POST | `/api/v1/ticket` | Membuat Ticket baru |
| PUT | `/api/v1/ticket/{id}` | Memperbarui Ticket |
| DELETE | `/api/v1/ticket/{id}` | Menghapus Ticket |

### 6.2 Category Endpoints

| Method | Endpoint | Deskripsi |
|---|---|---|
| GET | `/api/v1/category` | Menampilkan seluruh Category |
| GET | `/api/v1/category/{id}` | Menampilkan Category berdasarkan ID |
| POST | `/api/v1/category` | Membuat Category baru |
| PUT | `/api/v1/category/{id}` | Memperbarui Category |
| DELETE | `/api/v1/category/{id}` | Menghapus Category |

### 6.3 Attachment Endpoints

Endpoint berikut tersedia menggunakan profile `dev`.

| Method | Endpoint | Deskripsi |
|---|---|---|
| POST | `/api/v1/ticket/{ticketId}/attachments` | Mengunggah attachment |
| GET | `/api/v1/ticket/{ticketId}/attachments/{fileId}/download` | Mengunduh attachment |

---

## 7. Pengujian fitur dan Automated testing
