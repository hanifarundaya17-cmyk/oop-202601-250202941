# Catatan Minggu 07: Koleksi

## Yang saya kerjakan
Minggu ini saya mengimplementasikan method koleksi pada `JadwalPeminjaman`: `bentrok(Peminjaman)`, `semuaUrutMulai()`, `perAset()`, dan `hapus(String)`. Saya juga menuliskan keputusan batas waktu bentrok (`A-01`) di `docs/asumsi.md` dan mengaktifkan serta mengisi tes `BatasBentrokTest` di folder `mahasiswa/`.

## Keputusan desain
- **Batas waktu bentrok (`A-01` di `docs/asumsi.md`)**: menggunakan interval setengah terbuka `[mulai, selesai)` sehingga peminjaman `09:00-11:00` dan `11:00-13:00` pada aset yang sama **tidak bentrok**. Kondisi bentrok diperiksa dengan `baru.getMulai().isBefore(ada.getSelesai()) && ada.getMulai().isBefore(baru.getSelesai())`.
- **Struktur data internal**: tetap menggunakan satu `List<Peminjaman> daftar` bawaan kelas tanpa menambah `Map`/`Set` internal. Alasannya, `tambah(Peminjaman)` dan `daftarMutable()` sudah disediakan di kelas berbasis `List`, sehingga menambah indeks `Map` terpisah berisiko menyebabkan ketidaksinkronan data jika subclass atau kode lain memodifikasi `daftarMutable()`. Untuk pengelompokan, `Map<String, List<Peminjaman>>` (`LinkedHashMap`) dibentuk saat `perAset()` dipanggil.
- **Pengurutan deterministik**: `semuaUrutMulai()` menyalin `daftar` ke `ArrayList` baru lalu mengurutkannya dengan `Comparator.comparing(Peminjaman::getMulai).thenComparing(Peminjaman::getId)` agar urutan asli `daftar` tidak berubah dan hasil stabil bila ada dua peminjaman mulai di waktu yang sama.
- **Penghapusan aman**: `hapus(String id)` memakai `daftar.removeIf(...)` sehingga tidak terkena `ConcurrentModificationException` saat menghapus elemen dari koleksi dan mengembalikan `false` jika `id` bernilai `null` atau tidak ditemukan.

## Kendala
Menjaga konsistensi saat menambahkan fitur pengelompokan (`perAset`) dan pengecekan bentrok tanpa membuat duplikasi state yang berpotensi tidak sinkron dengan `daftarMutable()`. Diatasi dengan mempertahankan `List` sebagai sumber kebenaran tunggal dan membentuk salinan/peta secara dinamis saat diminta.

## Penggunaan AI
- Alat yang dipakai: Antigravity (Gemini)
- Bagian yang dibantu AI: implementasi `bentrok`, `semuaUrutMulai`, `perAset`, `hapus` di `JadwalPeminjaman.java`, pengisian `BatasBentrokTest.java`, pembaruan `A-01` di `docs/asumsi.md`, dan draf `catatan/minggu-07.md`.
- Prompt utama: `kerjakan @[oop-202601-250202941/docs/minggu-07.md]`
- Yang saya ubah atau tolak dari saran AI, dan alasannya: (isi bila Anda mengubah bagian tertentu setelah meninjau)
- Satu hal yang saya pahami lebih baik sekarang: penggunaan `removeIf` untuk penghapusan aman dari `List`, `computeIfAbsent` untuk membangun `Map<String, List<...>>`, serta bagaimana memilih `List` sebagai sumber data tunggal dibandingkan menduplikasi state ke beberapa struktur data.
