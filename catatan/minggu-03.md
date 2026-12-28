# Catatan Minggu 03: Inheritance

## Yang saya kerjakan
Minggu ini saya mengimplementasikan tiga subclass dari `Aset`, yaitu `Ruang`, `Laptop`, dan `AlatLab`. Setiap subclass memanggil `super(kode, nama)` agar validasi dasar dari `Aset` tetap berlaku, menambahkan field `private final` khusus beserta validasi dan getter-nya, serta meng-override `getJenis()` untuk mengembalikan `JenisAset.RUANG`, `JenisAset.LAPTOP`, dan `JenisAset.ALAT_LAB`.

## Keputusan desain
- **Pemisahan field induk vs subclass**: atribut yang dimiliki semua aset (`kode`, `nama`, `status`, `kondisi`) tetap di `Aset`, sedangkan atribut khas diletakkan di subclass masing-masing (`kapasitas` di `Ruang`; `spesifikasi` dan `nomorInventaris` di `Laptop`; `laboratorium` dan `tingkatRisiko` di `AlatLab`).
- **Immutability dan validasi string**: field khas pada subclass dibuat `private final` tanpa setter sesuai kebutuhan tes saat ini. String disimpan apa adanya dan divalidasi dengan `null` / `isBlank()` agar konsisten dengan keputusan `A-02` di `docs/asumsi.md`.
- **Contoh keterbatasan inheritance dibanding komposisi**: pada perhitungan denda keterlambatan (atau aturan peminjaman yang bisa berubah-ubah), inheritance kurang tepat karena jika setiap kombinasi jenis aset dan skema denda (flat vs progresif) dibuat menjadi subclass baru (misalnya `LaptopDendaFlat`, `LaptopDendaProgresif`, `AlatLabDendaFlat`, dst.), jumlah class akan meledak dan kaku saat aturan berubah. Komposisi (menyimpan objek `AturanDenda` di dalam layanan/objek yang membutuhkannya) jauh lebih fleksibel karena aturan bisa diganti tanpa mengubah hierarki class `Aset`.

## Kendala
Tidak ada kendala besar pada implementasi karena struktur kelas dan validasinya sudah jelas di `Minggu03HierarkiTest.java`.

## Penggunaan AI
- Alat yang dipakai: Antigravity (Gemini)
- Bagian yang dibantu AI: implementasi `Ruang.java`, `Laptop.java`, `AlatLab.java`, dan penyusunan draf `catatan/minggu-03.md`.
- Prompt utama: `kerjakan @[oop-202601-250202941/docs/minggu-03.md]`
- Yang saya ubah atau tolak dari saran AI, dan alasannya: (isi bila Anda mengubah bagian tertentu setelah meninjau)
- Satu hal yang saya pahami lebih baik sekarang: dengan `extends` dan `super(kode, nama)`, validasi milik superclass langsung dipakai ulang oleh semua subclass, tetapi perilaku yang dapat berganti-ganti seperti strategi denda lebih cocok memakai komposisi daripada memperbanyak subclass.
