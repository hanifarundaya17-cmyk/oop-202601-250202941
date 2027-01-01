# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan
Minggu ini saya mengimplementasikan lapisan layanan dan endpoint REST dasar untuk pengelolaan aset pada `AsetService` (`buat`, `cari`, `semua`, `hapus`) dan `AsetController` (`POST /api/aset`, `GET /api/aset`, `GET /api/aset/{kode}`, `DELETE /api/aset/{kode}`), serta menambahkan pemetaan `AsetTidakDitemukanException` ke HTTP `404` pada `GlobalExceptionHandler` dengan format `KesalahanApi`.

## Keputusan desain
- **Pemisahan tanggung jawab**: `AsetController` hanya menangani routing HTTP, parameter, dan kode status respons (`201 Created`, `200 OK`, `204 No Content`), tanpa logika bisnis. Seluruh proses aplikasi dipusatkan di `AsetService`, dan penyimpanan memakai `InMemoryAsetRepository` yang sudah disediakan.
- **Pemetaan `AsetRequest` ke `AsetFactory` dan penanganan `null`**:
  - Di `AsetService.petakanAtribut(AsetRequest)`, `permintaan` dan `permintaan.jenis()` diperiksa terlebih dahulu agar tidak memicu `NullPointerException`.
  - `switch` pada `JenisAset` menyusun array atribut sesuai urutan `AsetFactory.buat`:
    - `RUANG`: `[kapasitas]` — jika `kapasitas` bernilai `null`, diteruskan sebagai `null` (bukan `String.valueOf(null)` yang menghasilkan `"null"`), sehingga `AsetFactory` melempar `IllegalArgumentException` yang jelas.
    - `LAPTOP`: `[spesifikasi, nomorInventaris]` — diteruskan apa adanya; validasi `null`/kosong ditangani konstruktor `Laptop`.
    - `ALAT_LAB`: `[laboratorium, tingkatRisiko]` — diteruskan apa adanya; validasi `null`/enum tidak valid ditangani `AsetFactory` dan konstruktor `AlatLab`.
- **Konversi respons**: seluruh output ke controller dikonversi lewat `AsetResponse.dari(aset)` sehingga JSON selalu memuat `kode`, `nama`, `jenis`, `status`, dan `kondisi`.
- **Pemetaan 404 pada `GlobalExceptionHandler`**: `AsetTidakDitemukanException` dipetakan ke HTTP `404` berbentuk `KesalahanApi` sesuai kontrak minggu 12–13, sementara handler minggu 13 lainnya (`AsetSudahAdaException`, `MethodArgumentNotValidException`, `IllegalArgumentException`) dibiarkan untuk dikerjakan pada minggu 13.

## Kendala
Saat membaca `AsetTidakDitemukanException`, ternyata kelas tersebut tidak memakai anotasi `@ResponseStatus(HttpStatus.NOT_FOUND)` karena memang dirancang untuk dipetakan oleh `GlobalExceptionHandler`. Menambahkan handler `AsetTidakDitemukanException` di `GlobalExceptionHandler` memastikan endpoint `GET /api/aset/{kode}` dan `DELETE /api/aset/{kode}` mengembalikan status `404` dengan format kesalahan yang konsisten.

## Penggunaan AI
- Alat yang dipakai: Antigravity (Gemini)
- Bagian yang dibantu AI: implementasi `AsetController.java`, `AsetService.java`, pemetaan `404` di `GlobalExceptionHandler.java`, dan draf `catatan/minggu-12.md`.
- Prompt utama: `kerjakan @[oop-202601-250202941/docs/minggu-12.md]`
- Yang saya ubah atau tolak dari saran AI, dan alasannya: (isi bila Anda mengubah bagian tertentu setelah meninjau)
- Satu hal yang saya pahami lebih baik sekarang: pemisahan alur `Controller -> Service -> Repository`, pembuatan objek domain melalui `AsetFactory` di service agar tidak terjadi duplikasi logika per jenis aset, serta penggunaan `@RestControllerAdvice` untuk memetakan exception domain ke status HTTP secara terpusat.
