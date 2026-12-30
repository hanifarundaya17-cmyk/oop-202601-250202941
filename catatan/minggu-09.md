# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan
Minggu ini saya memperbarui konstruktor dan pesan exception domain (`PeminjamanBentrokException`, `KuotaHabisException`, `StatusTidakSahException`), mengimplementasikan validasi transisi status di `Peminjaman.ubahStatus`, mengimplementasikan `JadwalPeminjaman.ajukan` beserta pengecekan bentrok dan kuota laptop, serta menambahkan tes `AturanStatusJadwalTest` dan entri `A-04` di `docs/asumsi.md`.

## Keputusan desain
- **Pesan exception kontekstual**:
  - `PeminjamanBentrokException(String kodeAset)` menyebut kode aset yang bentrok.
  - `KuotaHabisException(String idPeminjam, int kuota)` menyebut ID peminjam dan batas kuota laptop.
  - `StatusTidakSahException(StatusPeminjaman asal, StatusPeminjaman tujuan)` menyebut status asal dan status tujuan.
- **Peta transisi status (`TRANSISI_SAH`)**: `Peminjaman` menyimpan aturan perpindahan yang sah dalam `Map<StatusPeminjaman, Set<StatusPeminjaman>>` sesuai `docs/aturan-bisnis.md`. Jika tidak sah, exception dilempar sebelum `this.status` diubah sehingga state objek tetap konsisten.
- **Status `DIAJUKAN`, `DITOLAK`, `DIBATALKAN` (`A-04` di `docs/asumsi.md`)**: `DIAJUKAN` tidak dihitung dalam kuota laptop (hanya `DISETUJUI` dan `DIPINJAM`), sedangkan `DITOLAK` dan `DIBATALKAN` diabaikan saat pengecekan `bentrok()` sehingga slot waktu dapat diajukan kembali.
- **Atomisitas `ajukan()`**: seluruh validasi (`null`, bentrok, kuota laptop) dilakukan sebelum `daftar.add(baru)`. Bila ada kegagalan, isi jadwal tidak berubah sama sekali.

## Kendala
Tidak ada kendala besar. Hal yang perlu diperhatikan adalah urutan pemeriksaan dan konsistensi antara `bentrok()` dengan `ajukan()` agar pengajuan yang ditolak atau dibatalkan sebelumnya tidak menghalangi peminjaman baru.

## Penggunaan AI
- Alat yang dipakai: Antigravity (Gemini)
- Bagian yang dibantu AI: pembaruan tiga class exception domain, implementasi `Peminjaman.ubahStatus`, implementasi `JadwalPeminjaman.ajukan` dan penyesuaian filter status di `bentrok()`, penambahan `AturanStatusJadwalTest.java`, entri `A-04` di `docs/asumsi.md`, dan draf `catatan/minggu-09.md`.
- Prompt utama: `kerjakan @[oop-202601-250202941/docs/minggu-09.md]`
- Yang saya ubah atau tolak dari saran AI, dan alasannya: (isi bila Anda mengubah bagian tertentu setelah meninjau)
- Satu hal yang saya pahami lebih baik sekarang: validasi sebelum mutasi (*fail-fast* / menjaga konsistensi state saat exception dilempar) serta pentingnya pesan exception domain yang menyertakan konteks masalah (kode aset, ID peminjam, kuota, status asal dan tujuan).
