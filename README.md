# Aset-Pinjam — Praktikum OOP 202601

Proyek individu mata kuliah Object Oriented Programming, Universitas Putra Bangsa, semester 202601.
Studi kasus: **Aset-Pinjam**, sistem peminjaman ruang, laptop, dan alat laboratorium kampus.

- **Mahasiswa**: Hanif Arundaya Usman (`250202941`)
- **Parameter varian aktif** (diturunkan otomatis dari digit terakhir NIM pada `core/src/main/resources/mahasiswa.properties`, lihat [docs/varian.md](docs/varian.md)):
  - Tarif denda dasar: **Rp7.500 / hari** (Ruang `1x`, Laptop `2x`, Alat Lab `4x`)
  - Batas durasi peminjaman ruang: **6 jam**
  - Kuota laptop aktif per peminjam: **2 laptop**

## Prasyarat

- **JDK 21** (`java -version`)
- **Maven 3.9+** (`mvn -v`)
- **Docker & Docker Compose** (opsional, untuk menjalankan API bersama PostgreSQL 16 dari nol)

## Cara Menjalankan

### 1. Menjalankan Pengujian Otomatis

```bash
# Linux/macOS/Git Bash — menjalankan tes minggu 1 sampai minggu-aktif.txt
bash scripts/uji.sh

# Windows PowerShell — menjalankan tes minggu 1 sampai minggu-aktif.txt
.\scripts\uji.ps1

# Menjalankan tes hingga minggu tertentu (contoh: minggu 15)
.\scripts\uji.ps1 -Minggu 15

# Menjalankan seluruh tes unit & integrasi (butuh DB_URL/DB_USER/DB_PASSWORD untuk tes JDBC)
mvn -B -ntp test
```

> **Catatan**: Berkas `minggu-aktif.txt` diatur dosen. Jika menjalankan `Minggu11DaoTest` secara lokal, pastikan PostgreSQL aktif dengan skema `sql/schema.sql` dan `sql/seed.sql` serta variabel lingkungan `DB_URL`, `DB_USER`, dan `DB_PASSWORD` sudah disetel.

### 2. Menjalankan REST API secara Lokal (Mode `memory`, tanpa Database)

Mode default `asetpinjam.storage=memory` menyimpan data di memori sehingga API dapat langsung dicoba tanpa PostgreSQL:

```bash
mvn -pl api -am spring-boot:run
```

### 3. Menjalankan Lengkap dengan PostgreSQL (Docker Compose)

1. Salin berkas contoh environment menjadi `.env` (berkas `.env` tidak di-commit):

   ```bash
   cp .env.example .env
   ```

   Ubah `DB_PASSWORD` bila diperlukan di lingkungan lokal. Jangan pernah memasukkan kredensial asli ke repositori.

2. Bangun dan jalankan database PostgreSQL beserta REST API:

   ```bash
   docker compose up --build
   ```

   Saat container dijalankan lewat `docker-compose.yml`, skema (`sql/schema.sql`) dan data awal (`sql/seed.sql`) dimuat otomatis, serta API berjalan dengan `ASETPINJAM_STORAGE=jdbc`.

3. Hentikan layanan:

   ```bash
   docker compose down
   ```

### 4. Konfigurasi Variabel Lingkungan

| Variabel | Default | Keterangan |
|---|---|---|
| `ASETPINJAM_STORAGE` | `memory` | Mode penyimpanan API: `memory` (in-memory) atau `jdbc` (PostgreSQL via DAO modul `core`) |
| `DB_URL` | — | URL JDBC PostgreSQL, contoh: `jdbc:postgresql://localhost:5432/asetpinjam` |
| `DB_USER` | `asetpinjam` | Nama pengguna basis data PostgreSQL |
| `DB_PASSWORD` | — | Kata sandi basis data PostgreSQL (wajib diatur lewat `.env` atau environment) |

## Dokumentasi API (OpenAPI / Swagger UI)

Saat server API berjalan di `http://localhost:8080`:

- **Swagger UI (interaktif)**: `http://localhost:8080/swagger-ui.html`
- **Spesifikasi OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

### Ringkasan Endpoint

| Method | Path | Deskripsi |
|---|---|---|
| `POST` | `/api/aset` | Buat aset baru (`RUANG`, `LAPTOP`, `ALAT_LAB`) |
| `GET` | `/api/aset` | Daftar semua aset terurut berdasarkan kode |
| `GET` | `/api/aset/{kode}` | Cari aset berdasarkan kode |
| `PUT` | `/api/aset/{kode}` | Perbarui atribut dasar aset (`nama`, `status`, `kondisi`) |
| `DELETE` | `/api/aset/{kode}` | Hapus aset berdasarkan kode |
| `POST` | `/api/peminjaman` | Ajukan peminjaman baru (validasi kelayakan, durasi, bentrok, kuota) |
| `GET` | `/api/peminjaman` | Daftar semua peminjaman |
| `GET` | `/api/peminjaman/{id}` | Cari peminjaman berdasarkan id |
| `POST` | `/api/peminjaman/{id}/setujui` | Transisi `DIAJUKAN -> DISETUJUI` |
| `POST` | `/api/peminjaman/{id}/tolak` | Transisi `DIAJUKAN -> DITOLAK` |
| `POST` | `/api/peminjaman/{id}/batalkan` | Transisi `DISETUJUI -> DIBATALKAN` (A-10) |
| `POST` | `/api/peminjaman/{id}/pinjam` | Serah terima `DISETUJUI -> DIPINJAM` (diblokir bila rusak, A-09) |
| `POST` | `/api/peminjaman/{id}/kembalikan` | Pengembalian aset dan hitung denda (`FLAT` / `PROGRESIF`) |
| `GET` | `/api/laporan/aset-per-jenis` | Agregasi jumlah aset per jenis (Stream API) |
| `GET` | `/api/laporan/peminjaman-per-periode` | Daftar peminjaman beririsan dengan rentang `mulai`–`selesai` |

## Membuat Dokumentasi JavaDoc

```bash
mvn -B -ntp javadoc:javadoc
```

Hasil HTML akan tersedia di:
- `core/target/reports/apidocs/index.html` (atau `core/target/site/apidocs/index.html`)
- `api/target/reports/apidocs/index.html` (atau `api/target/site/apidocs/index.html`)

## Struktur Proyek

```text
core/                   modul Java biasa: model, jadwal, denda, factory, DAO JDBC
api/                    modul Spring Boot: REST controller, service, repository, OpenAPI
sql/                    skema (schema.sql) dan data awal (seed.sql) PostgreSQL
docs/                   panduan mingguan, aturan bisnis, asumsi, UML, laporan, template
catatan/                catatan refleksi dan penggunaan AI per minggu
scripts/                skrip pembantu menjalankan tes (uji.sh / uji.ps1)
Dockerfile              multi-stage build untuk layanan REST API
docker-compose.yml      orkestrasi PostgreSQL 16 + REST API
minggu-aktif.txt        minggu yang sedang berlaku (diatur dosen)
```

Folder `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/` berisi tes buatan sendiri untuk aturan ambigu dan pola desain.

## Dokumen Penting

- [docs/aturan-bisnis.md](docs/aturan-bisnis.md) — Aturan pasti, aturan ambigu, dan kebutuhan fungsional (FR-1 s.d. FR-7)
- [docs/asumsi.md](docs/asumsi.md) — Keputusan desain (`A-01` s.d. `A-11`) beserta rujukan kode dan tes
- [docs/varian.md](docs/varian.md) — Tabel parameter varian berdasarkan NIM
- [docs/uml/](docs/uml/) — Diagram kelas, sequence diagram, dan penjelasan prinsip SOLID
- [docs/kebijakan-ai.md](docs/kebijakan-ai.md) — Kebijakan penggunaan AI mata kuliah
- [docs/templates/rubrik-ulasan.md](docs/templates/rubrik-ulasan.md) — Rubrik ulasan kode sejawat (minggu 15)

## Alur Kerja & Aturan Penting

1. Baca panduan minggu aktif di `docs/minggu-NN.md`.
2. Kerjakan bagian yang diminta; **jangan mengubah** kelas bertanda `DISEDIAKAN dosen`.
3. Jalankan tes dan pastikan semua tes relevan hijau.
4. Isi `catatan/minggu-NN.md` (salin dari `catatan/_template.md`), termasuk bagian **Penggunaan AI**.
5. Commit dengan format `minggu-NN: ringkasan singkat` dan pastikan CI hijau.
6. Kerja individu; kata sandi dan kredensial tidak boleh masuk ke repositori.

## Penilaian

| Komponen | Bobot |
|---|---|
| Praktikum (dinilai otomatis oleh CI) | 34% |
| Tugas (kuis tanpa AI, laporan) | 27% |
| Partisipatif | 5% |
| UTS (tertulis 7% + coding di lab 7%) | 14% |
| UAS (demo 10% + change request di lab 10%) | 20% |

## Referensi

Liang, *Introduction to Java Programming and Data Structures*; Horstmann, *Core Java Vol. I*; Schildt, *Java: The Complete Reference*;
Spring Boot Reference Documentation; springdoc-openapi Documentation; JUnit 5 User Guide; PostgreSQL Documentation.
