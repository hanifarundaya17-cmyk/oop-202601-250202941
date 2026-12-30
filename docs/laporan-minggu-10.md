# Laporan Singkat Minggu 10: Design Pattern dan Testing

1. **Tujuan dan ruang lingkup**: menerapkan pola **Factory** pada `AsetFactory.buat(...)` dan pola **Strategy** pada `LayananDenda`, serta menulis minimal 8 unit test buatan sendiri di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/` yang mencakup keputusan desain di `docs/asumsi.md`.
2. **Desain**:
   - `AsetFactory` (`factory`) menjadi satu pintu pembuatan subclass `Aset` (`Ruang`, `Laptop`, `AlatLab`) dari `JenisAset` dan array `String... atribut`, lengkap dengan validasi jumlah atribut, nilai `null`, format angka kapasitas, dan nama enum `TingkatRisiko`.
   - `LayananDenda` (`denda`) menerima `AturanDenda` lewat konstruktor (*dependency injection*) dan menolak nilai `null`, sehingga strategi denda (`DendaFlat`, `DendaProgresif`, atau strategi custom/lambda saat pengujian) dapat diganti tanpa mengubah `LayananDenda`.
   - Tes yang diprioritaskan adalah perilaku batas dan kontrak bisnis: batas waktu bentrok (`A-01`), tidak adanya normalisasi kode/nama (`A-02`), rumus bertingkat `DendaProgresif` (`A-03`), status `DIAJUKAN`/`DITOLAK`/`DIBATALKAN` (`A-04`), penggantian strategi `LayananDenda`, validasi `AsetFactory`, stabilitas `semuaUrutMulai`, dan atomisitas `ajukan` saat kuota habis.
3. **Hasil**: seluruh tes minggu 1–10 dijalankan lewat `.\scripts\uji.ps1 -Minggu 10` dan lulus (`BUILD SUCCESS`), termasuk 11 tes di folder `mahasiswa/` (`BatasBentrokTest`, `AturanStatusJadwalTest`, dan `PolaDanAsumsiTest`). Commit: (isi tautan commit setelah push dengan format `minggu-10: ...`).
4. **Keputusan dan asumsi**:
   - `A-01`: interval waktu setengah terbuka `[mulai, selesai)` → diuji di `BatasBentrokTest`.
   - `A-02`: `kode` dan `nama` tidak dinormalisasi → diuji di `PolaDanAsumsiTest.factoryMenyimpanKodeDanNamaApaAdanyaSesuaiA02`.
   - `A-03`: rumus bertingkat `DendaProgresif` (1× hari 1–3, 2× hari 4–7, 3× hari 8+) → diuji di `PolaDanAsumsiTest.dendaProgresifSesuaiRumusBertingkatA03`.
   - `A-04`: `DIAJUKAN` tidak dihitung dalam kuota; `DITOLAK`/`DIBATALKAN` tidak menempati jadwal → diuji di `AturanStatusJadwalTest`.
5. **Kendala dan solusi**: menangani berbagai bentuk input tidak valid pada `AsetFactory.buat` (seperti array `atribut` bernilai `null`, elemen `null` di dalamnya, spasi di angka kapasitas/enum, dan jumlah argumen berlebih). Diatasi dengan memisahkan helper per jenis aset (`buatRuang`, `buatLaptop`, `buatAlatLab`) dan mengubah semua kegagalan parsing menjadi `IllegalArgumentException`.
6. **Refleksi**: menulis unit test sendiri memberi rasa aman saat melakukan perubahan dan memaksa kita memikirkan kasus tepi (*edge case*) sejak awal — misalnya `null` di dalam varargs, stabilitas sorting, dan memastikan jadwal tidak berubah saat exception dilempar. Bila mengulang dari awal, saya akan menulis tes untuk setiap asumsi `A-NN` tepat saat keputusan dibuat.
