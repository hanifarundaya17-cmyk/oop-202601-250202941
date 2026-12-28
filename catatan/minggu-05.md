# Catatan Minggu 05: Abstraction

## Yang saya kerjakan
Minggu ini saya mengubah class `Aset` menjadi `abstract` dengan method `hitungDenda(int)` abstrak, mengisi implementasi `bisaDipinjam()` dari interface `DapatDipinjam`, menyesuaikan ketiga subclass (`Ruang`, `Laptop`, `AlatLab`) agar memanggil helper `protected dendaDasar(int)`, serta mengimplementasikan interface `AturanDenda` pada `DendaFlat` dan `DendaProgresif`.

## Keputusan desain
- **Helper `dendaDasar(int)`**: karena `hitungDenda(int)` dijadikan `abstract` di `Aset`, subclass tidak lagi bisa memanggil `super.hitungDenda(hariTerlambat)`. Logika validasi hari negatif dan perkalian dengan `Varian.aktif().dendaPerHari` dipindahkan ke method `protected dendaDasar(int)` di `Aset` agar tidak terduplikasi di tiga subclass.
- **Rumus `DendaProgresif` (`A-03` di `docs/asumsi.md`)**: bertingkat bulat dari `aset.hitungDenda(1)` — hari 1–3 dikenai 1× per hari, hari 4–7 dikenai 2× per hari, dan hari ke-8 ke atas dikenai 3× per hari. Rumus ini menghindari pembulatan pecahan, selalu `>= DendaFlat`, monoton tidak turun, dan pada hari ke-30 menghasilkan `80×` tarif harian (lebih besar dari flat `30×`).
- **Validasi null**: `DendaFlat.hitung` dan `DendaProgresif.hitung` menolak `aset == null` dengan `IllegalArgumentException`.

## Kendala
Saat `Aset.hitungDenda(int)` diubah menjadi `abstract`, pemanggilan `super.hitungDenda(...)` di subclass tidak lagi valid secara kompilasi. Masalah ini diselesaikan dengan memindahkan perhitungan dasar ke method `protected dendaDasar(int)`.

## Penggunaan AI
- Alat yang dipakai: Antigravity (Gemini)
- Bagian yang dibantu AI: refactoring `Aset.java` menjadi abstract class, penyesuaian `Ruang`, `Laptop`, `AlatLab`, implementasi `DendaFlat.java` dan `DendaProgresif.java`, pembaruan `docs/asumsi.md` (`A-03`), dan draf `catatan/minggu-05.md`.
- Prompt utama: `kerjakan @[oop-202601-250202941/docs/minggu-05.md]`
- Yang saya ubah atau tolak dari saran AI, dan alasannya: (isi bila Anda mengubah bagian tertentu setelah meninjau)
- Satu hal yang saya pahami lebih baik sekarang: `abstract class` cocok untuk induk yang menyimpan state bersama (`kode`, `nama`, `status`, `kondisi`) dan memaksa subclass mengisi kontrak tertentu (`hitungDenda`), sedangkan `interface` cocok untuk kontrak perilaku lintas hierarki yang implementasinya dapat diganti-ganti (`AturanDenda`, `DapatDipinjam`).
