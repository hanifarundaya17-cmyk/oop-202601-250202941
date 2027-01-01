# Catatan Minggu 14: Integrasi Individu

## Yang saya kerjakan
Minggu ini saya mengintegrasikan seluruh lapisan Aset-Pinjam: menulis implementasi JDBC `JdbcAsetRepository` dan `JdbcPeminjamanRepository` yang memakai `JdbcAsetDAO`/`JdbcPeminjamanDAO` dari modul `core`, menambahkan endpoint `PUT /api/aset/{kode}` (FR-1), seluruh siklus hidup peminjaman di `PeminjamanController` dan `PeminjamanService` (FR-2 s.d. FR-6), laporan periode di `LaporanController` (FR-7), melengkapi `Dockerfile` dan `docker-compose.yml`, memperbarui UML, menjawab seluruh aturan ambigu (`A-06` s.d. `A-10` dan `A-11`) di `docs/asumsi.md`, menambahkan tes `AturanAmbiguLengkapTest` dan `Minggu14IntegrasiApiTest`, serta menulis `docs/laporan-minggu-14.md`.

## Keputusan desain
- **Mode penyimpanan `asetpinjam.storage` (`A-11`)**: `memory` menjadi default di `application.properties` agar tes minggu 12–13 tetap terisolasi dan hijau baik lokal maupun di CI, sedangkan `docker-compose.yml` menyetel `ASETPINJAM_STORAGE=jdbc` untuk memakai PostgreSQL lewat `DaoConfig`.
- **Pembulatan hari terlambat (`A-06`)**: `PeminjamanService.hitungHariTerlambat` memakai `Math.ceilDiv` pada detik keterlambatan sehingga bebas galat *floating-point* (`1 menit -> 1 hari`, `25 jam -> 2 hari`).
- **Tanpa SQL di controller**: seluruh SQL berada di DAO modul `core` dan `JdbcPeminjamanRepository`, sedangkan controller hanya memanggil service.
- **Pemenuhan aturan bisnis varian**: `PeminjamanService.ajukan` memeriksa `Varian.aktif().batasDurasiJam` (6 jam untuk NIM `250202941`) dan `JadwalPeminjaman` memakai `Varian.aktif().kuotaLaptop` (2).

## Kendala
Tercatat lengkap empat kendala dan solusinya di `docs/laporan-minggu-14.md` bagian 5 (konflik JDBC dengan tes CI minggu 12–13, `docker compose up` tanpa `.env` dan kesiapan DB, foreign key `peminjam_id`, serta kebutuhan `UPDATE` tanpa mengubah kontrak `AsetRepository` bawaan). Selain itu, Docker Desktop di lingkungan lokal tidak aktif selama pengerjaan sehingga build/menjalankan container `docker compose up --build` dan `Minggu11DaoTest` perlu diverifikasi saat Docker aktif atau lewat CI GitHub Actions.

## Penggunaan AI
- Alat yang dipakai: Gemini
- Bagian yang dibantu AI: `JdbcAsetRepository.java`, `DaoConfig.java`, `AsetUbahRequest.java`, paket `api/peminjaman/`, pembaruan `AsetService.java`, `AsetController.java`, `LaporanController.java`, `GlobalExceptionHandler.java`, `application.properties`, `Dockerfile`, `docker-compose.yml`, `docs/asumsi.md`, `AturanAmbiguLengkapTest.java`, `Minggu14IntegrasiApiTest.java`, diagram UML (`docs/uml/*.puml`), `docs/laporan-minggu-14.md`, dan draf `catatan/minggu-14.md`.
- Prompt utama: `kerjakan @[oop-202601-250202941/docs/minggu-14.md]`
- Yang saya ubah atau tolak dari saran AI, dan alasannya: (isi bila Anda mengubah bagian tertentu setelah meninjau)
- Satu hal yang saya pahami lebih baik sekarang: cara menyambungkan lapisan Controller → Service → Repository → DAO JDBC → PostgreSQL tanpa mencampur SQL ke controller, menjaga kompatibilitas tes lama di CI dengan `@ConditionalOnProperty`, dan orkestrasi layanan dengan `healthcheck` pada Docker Compose.
