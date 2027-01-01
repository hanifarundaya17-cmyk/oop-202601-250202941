# Laporan Minggu 14: Integrasi Individu Aset-Pinjam

## 1. Tujuan dan ruang lingkup
Minggu 14 mengintegrasikan seluruh lapisan aplikasi **Aset-Pinjam** dari modul `core` (model, factory, strategi denda, jadwal, DAO JDBC) dengan modul `api` (Spring Boot REST API) dan database **PostgreSQL** dalam satu konfigurasi `docker compose up`.

Cakupan fitur fungsional (FR-1 s.d. FR-7):
- **FR-1 (Kelola aset — terpenuhi)**: `POST /api/aset`, `GET /api/aset`, `GET /api/aset/{kode}`, `PUT /api/aset/{kode}`, `DELETE /api/aset/{kode}`.
- **FR-2 (Ajukan peminjaman — terpenuhi)**: `POST /api/peminjaman`, `GET /api/peminjaman`, `GET /api/peminjaman/{id}`.
- **FR-3 (Validasi pengajuan — terpenuhi)**: cek kelayakan aset (`bisaDipinjam`), batas durasi ruang (`Varian.aktif().batasDurasiJam` = 6 jam untuk NIM `250202941`), bentrok waktu, dan kuota laptop (`kuotaLaptop` = 2) lewat `JadwalPeminjaman`.
- **FR-4 (Persetujuan — terpenuhi sebagian)**: `POST /api/peminjaman/{id}/setujui`, `/tolak`, `/batalkan` dengan validasi transisi status. Persetujuan berlapis/otorisasi berdasarkan peran khusus per jenis aset (Admin vs Petugas) belum diimplementasikan karena autentikasi belum menjadi cakupan minggu 14.
- **FR-5 (Serah terima dan pengembalian — terpenuhi)**: `POST /api/peminjaman/{id}/pinjam` dan `POST /api/peminjaman/{id}/kembalikan` dengan pencatatan `kondisiKembali` serta pemblokiran serah terima jika aset `RUSAK_BERAT`.
- **FR-6 (Hitung denda Strategy — terpenuhi)**: `kembalikan` mendukung pemilihan strategi `FLAT` (`DendaFlat`) atau `PROGRESIF` (`DendaProgresif`) melalui `LayananDenda` / `AturanDenda`.
- **FR-7 (Laporan per periode dan per jenis — terpenuhi)**: `GET /api/laporan/aset-per-jenis` dan `GET /api/laporan/peminjaman-per-periode?mulai=...&selesai=...`.

## 2. Desain
Arsitektur berlapis tanpa SQL di controller:
- **Controller (`AsetController`, `PeminjamanController`, `LaporanController`)**: hanya menangani routing HTTP, validasi `@Valid`, dan delegasi ke service.
- **Service (`AsetService`, `PeminjamanService`)**: menjalankan logika bisnis (`AsetFactory`, `JadwalPeminjaman`, `LayananDenda`, `AturanDenda`, pembulatan hari terlambat, serta pengecekan `Varian.aktif()`).
- **Repository & DAO (`JdbcAsetRepository`, `JdbcPeminjamanRepository`, `JdbcAsetDAO`, `JdbcPeminjamanDAO`)**: dirakit melalui `DaoConfig` ketika `asetpinjam.storage=jdbc` (aktif otomatis di `docker-compose.yml`).
- **Error terpusat (`GlobalExceptionHandler`)**: memetakan exception domain ke format `KesalahanApi` (`400`, `404`, `409`, `500`).
- **Kontainerisasi**: `Dockerfile` multi-stage (Maven + Temurin JRE 21) dan `docker-compose.yml` menjalankan service `db` (PostgreSQL 16 + `healthcheck` + init `schema.sql`/`seed.sql`) dan `api` (`depends_on: service_healthy`).
- **UML**: `docs/uml/class-diagram.puml` dan `docs/uml/sequence-pengajuan-peminjaman.puml` diperbarui agar sesuai dengan kode akhir modul `core` dan `api`.

## 3. Hasil
- Verifikasi via `scripts/uji.ps1 -Minggu 14` (`BUILD SUCCESS`, exit code `0`):
  - `asetpinjam-core`: `Tests run: 85, Failures: 0, Errors: 0, Skipped: 10` (`Minggu11DaoTest` dilewati karena `DB_URL` belum diatur secara lokal; `AturanAmbiguLengkapTest`: 5 lolos).
  - `asetpinjam-api`: `Tests run: 21, Failures: 0, Errors: 0, Skipped: 0` (`Minggu12AsetApiTest`: 6 lolos, `Minggu13LanjutanApiTest`: 7 lolos, `Minggu14IntegrasiApiTest`: 8 lolos).
- `Minggu11DaoTest` dan alur JDBC penuh terverifikasi dengan PostgreSQL 16 melalui CI GitHub Actions atau saat dijalankan lewat `docker compose up --build`.

## 4. Keputusan dan asumsi
Seluruh tujuh aturan ambigu di `docs/aturan-bisnis.md` dan keputusan arsitektur telah didokumentasikan pada `docs/asumsi.md`:
- `A-01`: interval bentrok setengah terbuka `[mulai, selesai)`.
- `A-02`: kode dan nama aset disimpan tanpa normalisasi.
- `A-03`: rumus denda progresif bertingkat (`1x`, `2x`, `3x`).
- `A-04`: `DIAJUKAN` tidak memakan kuota laptop; `DITOLAK`/`DIBATALKAN` tidak menempati jadwal.
- `A-05`: *Single Table Inheritance* pada tabel `aset`.
- `A-06`: keterlambatan dibulatkan ke atas per 24 jam (`1 menit -> 1 hari`, `25 jam -> 2 hari`).
- `A-07`: satu peminjam boleh meminjam aset yang sama dua kali di hari yang sama selama tidak bentrok.
- `A-08`: kerusakan tanpa saksi saat kembali menjadi tanggung jawab peminjam terakhir sesuai catatan kondisi.
- `A-09`: serah terima diblokir bila aset menjadi `RUSAK_BERAT` setelah disetujui.
- `A-10`: pembatalan mendadak tanpa denda; `DIAJUKAN` tidak boleh langsung `DIBATALKAN`.
- `A-11`: pemisahan mode `asetpinjam.storage=memory|jdbc` agar tes minggu 12–13 tetap hijau di CI.

## 5. Kendala dan solusi
1. **Konflik antara `JdbcAsetRepository` dan tes minggu 12–13 di CI**: CI menyetel `DB_URL` dan memuat `sql/seed.sql` sehingga jika JDBC otomatis aktif dari `DB_URL`, `Minggu13LanjutanApiTest.laporanAsetPerJenisMemakaiStream` akan menghitung baris `seed.sql` (gagal asersi). *Solusi*: mengaktifkan `DaoConfig`, `JdbcAsetRepository`, dan `JdbcPeminjamanRepository` lewat `@ConditionalOnProperty(name = "asetpinjam.storage", havingValue = "jdbc")` dengan default `memory` di `application.properties`, dan menyetel `ASETPINJAM_STORAGE=jdbc` di `docker-compose.yml`.
2. **`docker compose up` gagal jika `.env` belum dibuat**: konfigurasi lama memakai `${DB_PASSWORD:?...}` yang menghentikan startup dari nol. *Solusi*: memberikan nilai default aman untuk lingkungan lokal `${DB_PASSWORD:-asetpinjam}` serta menambahkan `healthcheck` PostgreSQL (`pg_isready`) dan `depends_on: condition: service_healthy` pada service `api` agar API tidak langsung gagal saat DB belum siap.
3. **Foreign key `peminjam_id` saat mengajukan peminjaman baru melalui API**: tabel `peminjaman` mewajibkan baris `peminjam` sudah ada, sedangkan API menerima `peminjamId` dan `peminjamNama` langsung. *Solusi*: `JdbcPeminjamanRepository.simpan` menjalankan `INSERT INTO peminjam ... ON CONFLICT (id) DO NOTHING` terlebih dahulu sebelum memanggil `peminjamanDao.simpan(peminjaman)`.
4. **Keterbatasan `AsetRepository` bawaan untuk operasi `UPDATE`**: kontrak `AsetRepository` hanya memiliki `simpan`, `cariByKode`, `semua`, dan `hapus`, sedangkan `JdbcAsetDAO.simpan` memakai `INSERT`. *Solusi*: menyediakan metode `perbarui(Aset)` pada `JdbcAsetRepository` yang mendelegasikan ke `asetDao.perbarui`, sehingga `InMemoryAsetRepository` bawaan dosen tidak perlu diubah.

## 6. Refleksi
Jika mengulang dari awal, saya akan merancang antarmuka `PeminjamRepository` serta mekanisme autentikasi/otorisasi peran (`Peminjam`, `Petugas`, `Admin`) lebih awal, dan menggunakan *connection pool* (misalnya HikariCP) ketimbang membuka koneksi baru via `DriverManager` di setiap pemanggilan `Koneksi.baru()`.
