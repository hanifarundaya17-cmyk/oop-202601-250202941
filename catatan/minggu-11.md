# Catatan Minggu 11: Persistensi Data: DAO dan JDBC

## Yang saya kerjakan
Minggu ini saya mengimplementasikan akses data PostgreSQL menggunakan JDBC pada `JdbcAsetDAO` (`simpan`, `cariByKode`, `semua`, `perbarui`, `hapus`) dan `JdbcPeminjamanDAO` (`simpan`, `cariById`, `perbaruiStatus`), mendokumentasikan keputusan pemetaan tabel tunggal (`A-05`) di `docs/asumsi.md`, serta memverifikasi kompilasi dan tes minggu 1–11.

## Keputusan desain
- **Pemetaan *Single Table Inheritance* (`A-05` di `docs/asumsi.md`)**: tetap menggunakan skema bawaan satu tabel `aset` dengan kolom `jenis` sebagai diskriminator dan `NULL` pada kolom atribut khusus yang tidak dipakai (`Types.INTEGER` / `Types.VARCHAR`).
- **Rekonstruksi objek via `AsetFactory`**: `JdbcAsetDAO.petakan(ResultSet)` membangun objek `Ruang`, `Laptop`, atau `AlatLab` melalui `AsetFactory.buat(...)` lalu memulihkan `status` dan `kondisi` dari database.
- **Keamanan & manajemen resource**: seluruh SQL didefinisikan sebagai konstanta dengan placeholder `?` pada `PreparedStatement` (tidak ada penggabungan string input), seluruh `Connection`/`PreparedStatement`/`ResultSet` ditutup memakai *try-with-resources*, dan semua `SQLException` dibungkus menjadi `DataAksesException`.
- **`JOIN` peminjam dan pemakaian `AsetDAO`**: `JdbcPeminjamanDAO.cariById` mengambil nama peminjam lewat `JOIN peminjam`, menutup koneksi pertama terlebih dahulu setelah membaca baris `ResultSet`, lalu memuat objek `Aset` lewat `asetDao.cariByKode(asetKode)` dan memulihkan status dengan `setStatusDariPenyimpanan`.

## Kendala
Saat pengerjaan ini, daemon Docker Desktop di lingkungan lokal belum berjalan (`dockerDesktopLinuxEngine` tidak ditemukan) dan variabel lingkungan `DB_URL` belum diatur, sehingga `Minggu11DaoTest` dilewati (*skipped*) oleh anotasi `@EnabledIfEnvironmentVariable`. Setelah Docker Desktop dijalankan, buat file `.env` dari `.env.example`, jalankan `docker compose up -d`, atur `DB_URL`, `DB_USER`, dan `DB_PASSWORD`, lalu jalankan kembali `.\scripts\uji.ps1 -Minggu 11`.

## Penggunaan AI
- Alat yang dipakai: Antigravity (Gemini)
- Bagian yang dibantu AI: implementasi `JdbcAsetDAO.java` dan `JdbcPeminjamanDAO.java`, entri `A-05` di `docs/asumsi.md`, dan draf `catatan/minggu-11.md`.
- Prompt utama: `kerjakan @[oop-202601-250202941/docs/minggu-11.md]`
- Yang saya ubah atau tolak dari saran AI, dan alasannya: (isi bila Anda mengubah bagian tertentu setelah meninjau)
- Satu hal yang saya pahami lebih baik sekarang: penggunaan `PreparedStatement` untuk mencegah SQL injection (termasuk input berbahaya seperti `X'; DROP TABLE aset;--`), *try-with-resources* untuk mencegah kebocoran koneksi, serta pemisahan koneksi saat memanggil `AsetDAO` dari dalam `JdbcPeminjamanDAO`.
