# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
Minggu ini saya mengimplementasikan pola Factory di `AsetFactory.buat`, pola Strategy di `LayananDenda`, menambahkan 8 unit test buatan sendiri di `mahasiswa/PolaDanAsumsiTest.java` (total 11 tes di folder `mahasiswa/`), serta menyusun laporan singkat di `docs/laporan-minggu-10.md`.

## Keputusan desain
- **Pola Factory (`AsetFactory`)**: memisahkan pembuatan tiap jenis aset ke helper privat (`buatRuang`, `buatLaptop`, `buatAlatLab`) dengan validasi ketat terhadap `jenis == null`, `atribut == null`, elemen `null`, jumlah atribut yang salah, format angka kapasitas, dan nilai enum `TingkatRisiko` — semuanya melempar `IllegalArgumentException`.
- **Pola Strategy (`LayananDenda`)**: menyimpan `AturanDenda` dalam field `private final` yang disuntikkan melalui konstruktor (menolak `null`), sehingga mudah diuji dengan implementasi tiruan/lambda tanpa mengubah kelas `LayananDenda`.
- **Cakupan tes buatan sendiri**: selain batas bentrok (`A-01`) dan status jadwal (`A-04`), saya memprioritaskan tes untuk rumus bertingkat `DendaProgresif` (`A-03`), penyimpanan `kode`/`nama` tanpa normalisasi (`A-02`), validasi negatif `AsetFactory`, penggantian strategi `LayananDenda`, stabilitas `semuaUrutMulai`, dan atomisitas `ajukan` saat `KuotaHabisException` dilempar.

## Kendala
Perlu memastikan `AsetFactory.buat` menangani semua kasus `null` dan input tidak valid pada parameter varargs `String... atribut` dengan `IllegalArgumentException` (bukan `NullPointerException`). Diatasi dengan pengecekan eksplisit pada array maupun elemen yang akan di-parse.

## Penggunaan AI
- Alat yang dipakai: Antigravity (Gemini)
- Bagian yang dibantu AI: implementasi `AsetFactory.java` dan `LayananDenda.java`, pembuatan `PolaDanAsumsiTest.java`, draf `docs/laporan-minggu-10.md`, dan draf `catatan/minggu-10.md`.
- Prompt utama: `kerjakan @[oop-202601-250202941/docs/minggu-10.md]`
- Yang saya ubah atau tolak dari saran AI, dan alasannya: (isi bila Anda mengubah bagian tertentu setelah meninjau)
- Satu hal yang saya pahami lebih baik sekarang: manfaat langsung unit test buatan sendiri untuk menjaga asumsi bisnis (`docs/asumsi.md`) dan kasus tepi tetap terpenuhi, serta bagaimana injeksi `AturanDenda` (Strategy) membuat kode jauh lebih mudah diuji.
