# Catatan Minggu 13: REST API Lanjutan dan Modern OOP

## Yang saya kerjakan
Minggu ini saya menambahkan validasi input Jakarta pada `AsetRequest` (dan mengaktifkannya dengan `@Valid` di `AsetController.buat`), menambahkan pengecekan duplikat kode aset pada `AsetService.buat` agar melempar `AsetSudahAdaException`, melengkapi `GlobalExceptionHandler` untuk memetakan semua exception ke format `KesalahanApi`, mengimplementasikan endpoint `GET /api/laporan/aset-per-jenis` di `LaporanController` menggunakan Stream API, serta menambahkan kelas generik `HasilHalaman<T>`.

## Keputusan desain
- **Validasi atribut umum vs atribut khusus per jenis (`AsetRequest`)**:
  - Atribut umum yang wajib di semua jenis diberi anotasi Jakarta: `@NotNull` pada `jenis`, `@NotBlank` pada `kode` dan `nama`.
  - Atribut khusus subtype (`kapasitas`, `spesifikasi`, `nomorInventaris`, `laboratorium`, `tingkatRisiko`) dibiarkan tanpa `@NotNull`/`@NotBlank` karena hanya sebagian field yang dipakai tiap jenis. Jika diberi `@NotNull`, payload `RUANG` akan gagal karena field milik `LAPTOP`/`ALAT_LAB` bernilai `null`.
  - Aturan domain khusus (seperti `kapasitas <= 0`, `spesifikasi` kosong, atau `tingkatRisiko` tidak valid) tetap divalidasi oleh `AsetFactory` dan konstruktor kelas domain yang melempar `IllegalArgumentException`, lalu dipetakan menjadi HTTP `400` dengan pesan domain di `KesalahanApi.pesan`.
- **Pengecekan kode ganda di `AsetService.buat`**: sebelum menyimpan ke repository, service memeriksa `repository.cariByKode(aset.getKode()).isPresent()` dan melempar `AsetSudahAdaException` (dipetakan ke HTTP `409 Conflict`).
- **Penanganan error terpusat (`GlobalExceptionHandler`)**:
  - `AsetTidakDitemukanException` → `404` dengan `KesalahanApi`
  - `AsetSudahAdaException` → `409` dengan `KesalahanApi`
  - `MethodArgumentNotValidException` → `400` dengan `pesan: "Validasi permintaan gagal"` dan `kesalahan` berisi peta `namaField -> pesan` (menggunakan `LinkedHashMap` dan `merge` agar aman bila satu field punya lebih dari satu pelanggaran)
  - `IllegalArgumentException` → `400` dengan `pesan` dari exception dan `kesalahan` kosong
- **Laporan berbasis Stream (`LaporanController.asetPerJenis`)**: menggunakan `repository.semua().stream().collect(Collectors.groupingBy(aset -> aset.getJenis().name(), Collectors.counting()))` sehingga pengelompokan dan penghitungan deklaratif dan ringkas.
- **Generics (`HasilHalaman<T>`)**: dibuat di `api/src/main/java/id/ac/upb/asetpinjam/api/common/HasilHalaman.java` sebagai pembungkus hasil data berhalaman (`isi`, `halaman`, `ukuran`, `total`) dengan factory generik `dari(List<T>, int, int)` dan salinan defensif `List.copyOf(isi)`. Alasannya agar struktur metadata paginasi aman secara tipe (*type-safe*) dan dapat dipakai ulang untuk berbagai DTO respons di endpoint berikutnya tanpa menduplikasi kelas per entitas.

## Kendala
Saat menambahkan `@NotNull`/`@NotBlank` pada `AsetRequest`, perlu diperhatikan bahwa atribut yang bergantung pada jenis tidak bisa diwajibkan secara global dengan anotasi field biasa. Selain itu, anotasi pada record `AsetRequest` hanya dijalankan Spring apabila parameter di `AsetController.buat` diberi `@Valid`, sehingga `@Valid` juga perlu ditambahkan di controller.

## Penggunaan AI
- Alat yang dipakai:Gemini
- Bagian yang dibantu AI: pembaruan `AsetRequest.java`, `AsetController.java` (`@Valid`), `AsetService.java` (cek kode ganda), `GlobalExceptionHandler.java`, `LaporanController.java`, pembuatan `HasilHalaman.java`, dan draf `catatan/minggu-13.md`.
- Prompt utama: `kerjakan @[oop-202601-250202941/docs/minggu-13.md]`
- Yang saya ubah atau tolak dari saran AI, dan alasannya: (isi bila Anda mengubah bagian tertentu setelah meninjau)
- Satu hal yang saya pahami lebih baik sekarang: cara kerja validasi Bean Validation (`@Valid` + `@RestControllerAdvice` untuk `MethodArgumentNotValidException`), pemisahan validasi bentuk input dan aturan domain, agregasi data memakai `Collectors.groupingBy` + `counting()`, serta manfaat generics pada record pembungkus `HasilHalaman<T>`.
