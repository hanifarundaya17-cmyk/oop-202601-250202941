# Catatan Minggu 04: Polymorphism

## Yang saya kerjakan
Minggu ini saya mengimplementasikan *method overriding* untuk `hitungDenda(int hariTerlambat)` pada `Aset`, `Ruang`, `Laptop`, dan `AlatLab`, serta *method overloading* untuk `cari(String kata)` dan `cari(String kata, JenisAset jenis)` pada `KatalogAset`.

## Keputusan desain
- **Perhitungan denda (overriding)**: validasi hari negatif (`hariTerlambat < 0` melempar `IllegalArgumentException`) dan pembacaan tarif dasar dari `Varian.aktif().dendaPerHari` diletakkan di `Aset.hitungDenda(int)` agar tidak berulang di tiap subclass. Subclass memanggil `super.hitungDenda(hariTerlambat)` lalu mengalikannya dengan pengali jenisnya (`Ruang` 1x, `Laptop` 2x, `AlatLab` 4x). Nilai dasar di-cast ke `long` sebelum perkalian untuk mencegah overflow `int`. Untuk NIM `250202941` (digit terakhir `1`), tarif dasarnya adalah Rp7.500/hari.
- **Pencarian katalog (overloading)**: `cari(String kata)` membandingkan nama aset secara *case-insensitive* menggunakan `toLowerCase(Locale.ROOT)`. Overload `cari(String kata, JenisAset jenis)` memanggil ulang `cari(kata)` lalu menyaring berdasarkan `a.getJenis() == jenis`, dan mengembalikan daftar kosong bila tidak ada yang cocok. Input `kata == null` atau `jenis == null` ditolak dengan `IllegalArgumentException`.

## Kendala
Tidak ada kendala berarti karena aturan perhitungan denda dan pencarian katalog sudah jelas pada `docs/minggu-04.md` dan `Minggu04PolimorfismeTest.java`.

## Penggunaan AI
- Alat yang dipakai: Antigravity (Gemini)
- Bagian yang dibantu AI: implementasi `hitungDenda(int)` di `Aset`, `Ruang`, `Laptop`, `AlatLab`, implementasi `cari(...)` di `KatalogAset`, dan penyusunan draf `catatan/minggu-04.md`.
- Prompt utama: memilih opsi "Lanjut ke minggu 4 (`docs/minggu-04.md`)".
- Yang saya ubah atau tolak dari saran AI, dan alasannya: (isi bila Anda mengubah bagian tertentu setelah meninjau)
- Satu hal yang saya pahami lebih baik sekarang: perbedaan *overriding* (mengubah perilaku method warisan dengan signature yang sama, dipilih saat runtime lewat *dynamic binding* seperti `hitungDenda`) dan *overloading* (beberapa method bernama sama dengan daftar parameter berbeda dalam satu class, dipilih saat compile time seperti `cari(kata)` dan `cari(kata, jenis)`).
