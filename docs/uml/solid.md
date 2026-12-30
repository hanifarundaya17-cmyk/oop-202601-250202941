# Penerapan Prinsip SOLID di Proyek Aset-Pinjam

Dokumen ini menjelaskan prinsip SOLID yang terlihat langsung pada kode modul `core` saat ini, lengkap dengan nama kelas, alasan desain, dan catatan jujur mengenai bagian yang masih berupa kerangka minggu berikutnya.

## 1. Open/Closed Principle (OCP)

**Definisi singkat:** modul harus terbuka untuk perluasan (*extension*), tetapi tertutup untuk modifikasi (*modification*).

### Contoh A: Strategi perhitungan denda (`AturanDenda`, `DendaFlat`, `DendaProgresif`)
- **Lokasi kode:**
  - `id.ac.upb.asetpinjam.kontrak.AturanDenda`
  - `id.ac.upb.asetpinjam.denda.DendaFlat`
  - `id.ac.upb.asetpinjam.denda.DendaProgresif`
  - `id.ac.upb.asetpinjam.denda.LayananDenda` *(kerangka minggu 10)*
- **Alasan:** aturan perhitungan denda diabstraksikan melalui interface `AturanDenda` dengan satu metode `long hitung(Aset aset, int hariTerlambat)`. Saat ini sudah tersedia dua implementasi konkret (`DendaFlat` dan `DendaProgresif`). Bila di masa depan diperlukan skema baru (misalnya `DendaAkhirPekan` atau `DendaMaksimal`), cukup menambahkan class baru yang mengimplementasikan `AturanDenda` tanpa mengubah `DendaFlat`, `DendaProgresif`, ataupun kontrak pemanggil di `LayananDenda`.

### Contoh B: Hierarki aset dan katalog (`Aset`, `Ruang`, `Laptop`, `AlatLab`, `KatalogAset`)
- **Lokasi kode:**
  - `id.ac.upb.asetpinjam.model.Aset` (`abstract`)
  - `id.ac.upb.asetpinjam.model.Ruang`, `Laptop`, `AlatLab`
  - `id.ac.upb.asetpinjam.katalog.KatalogAset`
- **Alasan:** `KatalogAset` menyimpan `List<Aset>` dan memanggil `a.getNama()` serta `a.getJenis()`, bukan memeriksa `instanceof` untuk tiap subclass. Penambahan jenis aset baru cukup dengan membuat subclass baru dari `Aset` yang mengimplementasikan `getJenis()` dan `hitungDenda(int)`, tanpa mengubah logika pencarian di `KatalogAset`.

## 2. Liskov Substitution Principle (LSP)

**Definisi singkat:** objek dari subclass harus dapat menggantikan objek dari superclass tanpa merusak perilaku yang diharapkan program.

- **Lokasi kode:**
  - `id.ac.upb.asetpinjam.model.Aset`
  - `id.ac.upb.asetpinjam.model.Ruang`, `Laptop`, `AlatLab`
  - Dipakai oleh `KatalogAset`, `Peminjaman`, `DendaFlat`, `DendaProgresif`
- **Alasan:** setiap subclass `Aset` memenuhi seluruh kontrak induknya:
  - `bisaDipinjam()` bernilai `true` hanya saat status `TERSEDIA` dan kondisi bukan `RUSAK_BERAT`.
  - `hitungDenda(int)` memakai helper `protected dendaDasar(int)` sehingga validasi hari negatif konsisten dan selalu mengembalikan kelipatan tarif dasar (`1×` untuk `Ruang`, `2×` untuk `Laptop`, `4×` untuk `AlatLab`).
  - `getJenis()` mengembalikan nilai enum `JenisAset` yang sesuai.
- **Refactor kecil minggu 6:** `Aset.getJenis()` sebelumnya masih berupa method konkret peninggalan minggu 3 yang melempar `UnsupportedOperationException("TODO minggu 3")`. Method tersebut diubah menjadi `public abstract JenisAset getJenis();` agar kompilator memaksa setiap subclass baru mengimplementasikan kontrak `getJenis()` dan menghilangkan risiko pelanggaran LSP saat runtime.

## 3. Single Responsibility Principle (SRP)

**Definisi singkat:** satu kelas sebaiknya hanya memiliki satu alasan untuk berubah.

- **Lokasi kode:**
  - `Aset` beserta subclass (`Ruang`, `Laptop`, `AlatLab`): menyimpan atribut/validasi aset, kelayakan pinjam, dan tarif/multiplier denda aset itu sendiri.
  - `KatalogAset`: mengelola penyimpanan in-memory dan pencarian aset (`cari(String)` dan `cari(String, JenisAset)`).
  - `DendaFlat` dan `DendaProgresif`: masing-masing hanya mengenkapsulasi satu rumus perhitungan denda.
  - `Peminjaman`: merepresentasikan satu transaksi pengajuan peminjaman beserta validasi datanya (dan nanti transisi status pada minggu 9).
  - `JadwalPeminjaman`: dipisahkan untuk mengelola koleksi jadwal, pengecekan bentrok, serta kuota laptop (kerangka minggu 7 & 9).
- **Alasan:** perubahan pada rumus denda tidak memaksa perubahan di `Aset` atau `KatalogAset`, dan perubahan cara penyimpanan/pencarian katalog tidak mengganggu entitas domain `Aset`.

## 4. Interface Segregation Principle (ISP)

**Definisi singkat:** klien tidak boleh dipaksa bergantung pada method di interface yang tidak dibutuhkannya.

- **Lokasi kode:**
  - `id.ac.upb.asetpinjam.kontrak.DapatDipinjam` — hanya berisi `bisaDipinjam()`.
  - `id.ac.upb.asetpinjam.kontrak.AturanDenda` — hanya berisi `hitung(Aset, int)`.
- **Alasan:** kedua interface dipisah dan berukuran sangat kecil. `Aset` cukup mengimplementasikan `DapatDipinjam` tanpa harus mengimplementasikan logika strategi denda eksternal, sedangkan `DendaFlat` dan `DendaProgresif` cukup mengimplementasikan `AturanDenda` tanpa dipaksa menyediakan `bisaDipinjam()`.

## 5. Dependency Inversion Principle (DIP)

**Definisi singkat:** modul tingkat tinggi tidak boleh bergantung langsung pada implementasi konkret, melainkan pada abstraksi.

- **Lokasi kode (sudah terlihat pada desain kontrak / kerangka):**
  - `id.ac.upb.asetpinjam.denda.LayananDenda` *(kerangka minggu 10)* menerima `AturanDenda` lewat konstruktor `LayananDenda(AturanDenda aturan)` alih-alih membuat `new DendaFlat()` di dalam kelas.
  - `id.ac.upb.asetpinjam.dao.JdbcPeminjamanDAO` *(kerangka minggu 11)* menerima abstraksi `AsetDAO` dan `Supplier<Connection>` lewat konstruktor.
  - `DendaFlat`, `DendaProgresif`, `KatalogAset`, dan `Peminjaman` bergantung pada abstraksi `Aset`, bukan pada subclass konkret `Ruang`/`Laptop`/`AlatLab`.
- **Alasan:** ketergantungan pada abstraksi memudahkan pengujian unit (*testability*) karena implementasi tiruan (*fake/stub/mock*) dapat disuntikkan lewat konstruktor tanpa menyentuh database nyata atau terikat pada satu rumus denda tertentu.
