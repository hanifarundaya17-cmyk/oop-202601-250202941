# Catatan Minggu 06: UML dan SOLID

## Yang saya kerjakan
Minggu ini saya membuat Class Diagram (`docs/uml/class-diagram.puml`) yang memodelkan struktur kelas, atribut, method, tipe, visibility, relasi, multiplicity, dan paket di modul `core`, serta Sequence Diagram (`docs/uml/sequence-pengajuan-peminjaman.puml`) untuk alur pengajuan peminjaman pada skenario sukses dan skenario bentrok menggunakan fragmen `alt`. Saya juga menulis analisis prinsip SOLID di `docs/uml/solid.md` dan melakukan refactor kecil pada `Aset.getJenis()` agar menjadi method `abstract`.

## Keputusan desain
- **Format diagram PlantUML (`.puml`)**: dipilih karena mendukung notasi UML lengkap (nama paket Java, visibility `+`/`-`/`#`, stereotip `<<record>>`/`<<final>>`, `{abstract}`, `{readOnly}`, multiplicity, pembedaan aggregation `o--`, association `-->`, dependency `..>`, serta fragmen `alt`/`opt`/`loop` pada sequence diagram).
- **Refactor kecil `Aset.getJenis()`**: sebelumnya method ini masih konkret dan melempar `UnsupportedOperationException("TODO minggu 3")`. Diubah menjadi `public abstract JenisAset getJenis();` agar kontrak `Aset` dipaksa pada waktu kompilasi (memperkuat LSP dan OCP).
- **Konsistensi dengan kode aktual**: bagian yang masih kerangka minggu berikutnya (`JadwalPeminjaman.bentrok`/`ajukan`, `LayananDenda` yang belum menyimpan field `AturanDenda`, dan `dao/*`) diberi catatan eksplisit di diagram sehingga diagram tidak menampilkan field atau implementasi yang belum ada di kode.
- **Prinsip SOLID yang disorot**: OCP (`AturanDenda`, `DendaFlat`, `DendaProgresif`, serta hierarki `Aset` + `KatalogAset`), LSP (substitusi subclass `Aset` + refactor `getJenis()`), SRP (pemisahan tanggung jawab model/katalog/denda/jadwal), ISP (`DapatDipinjam` & `AturanDenda`), dan DIP (kontrak konstruktor pada `LayananDenda` dan `JdbcPeminjamanDAO`).

## Kendala
Menjaga diagram tetap konsisten dengan kode yang sebagian masih berupa kerangka minggu 7–11. Hal ini diatasi dengan memeriksa langsung tiap berkas `.java` di `core/src/main/java` dan menandai metode atau kelas yang masih `TODO` pada catatan di diagram serta di `solid.md`.

## Penggunaan AI
- Alat yang dipakai: Antigravity (Gemini)
- Bagian yang dibantu AI: penyusunan `docs/uml/class-diagram.puml`, `docs/uml/sequence-pengajuan-peminjaman.puml`, `docs/uml/solid.md`, refactor kecil `Aset.getJenis()`, dan draf `catatan/minggu-06.md`.
- Prompt utama: `kerjakan @[oop-202601-250202941/docs/minggu-06.md]`
- Yang saya ubah atau tolak dari saran AI, dan alasannya: (isi bila Anda mengubah bagian tertentu setelah meninjau)
- Satu hal yang saya pahami lebih baik sekarang: perbedaan *aggregation* (`o--`, siklus hidup objek tidak dimiliki penuh oleh wadah seperti `KatalogAset`–`Aset` dan `JadwalPeminjaman`–`Peminjaman`) dengan *composition* (`*--`), serta bagaimana ketergantungan pada abstraksi (`AturanDenda`, `AsetDAO`) mendukung OCP dan testability (DIP).
