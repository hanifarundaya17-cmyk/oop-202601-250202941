# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Contoh:

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: Tidak bentrok. Rentang waktu peminjaman diperlakukan sebagai interval setengah terbuka `[mulai, selesai)`. Dua peminjaman pada aset yang sama hanya bentrok jika `baru.mulai < ada.selesai` dan `ada.mulai < baru.selesai`.
- Alasan: Memungkinkan peminjaman berurutan tanpa jeda kosong yang tidak perlu pada jadwal (misalnya pergantian kelas atau sesi rapat tepat di jam 11:00), serta konsisten dengan definisi irisan interval standar `[mulai, selesai)`.
- Dampak ke kode: `JadwalPeminjaman.bentrok(Peminjaman)`.
- Tes yang membuktikan: `BatasBentrokTest.selesaiSamaDenganMulaiTidakBentrok` di folder `mahasiswa/`.

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.

## A-02: normalisasi kode dan nama aset
- Pertanyaan: Apakah `kode` dan `nama` aset dinormalisasi (di-`trim` / diubah ke huruf besar)?
- Keputusan: Tidak dinormalisasi; `kode` dan `nama` disimpan apa adanya. Validasi hanya memeriksa bahwa nilainya tidak `null` atau kosong/spasi saja (`isBlank()`).
- Alasan: Aturan pasti minggu 2 hanya mensyaratkan kode dan nama tidak boleh `null` atau kosong, tanpa mewajibkan perubahan format.
- Dampak ke kode: `Aset(String kode, String nama)` dan `Aset.setNama(String nama)`.
- Tes yang membuktikan: `Minggu02AsetTest` (`kodeKosongDitolak`, `namaKosongDitolak`, `setNamaMemvalidasi`).

## A-03: rumus denda progresif
- Pertanyaan: Bagaimana rumus `DendaProgresif` menghitung denda keterlambatan?
- Keputusan: Bertingkat berdasarkan kelipatan bulat dari tarif harian aset (`aset.hitungDenda(1)`):
  - Hari ke-1 s.d. ke-3: 1× tarif harian per hari.
  - Hari ke-4 s.d. ke-7: 2× tarif harian per hari.
  - Hari ke-8 dan seterusnya: 3× tarif harian per hari.
  - 0 hari = 0; hari negatif dan aset `null` ditolak (`IllegalArgumentException`).
- Alasan: Menggunakan bilangan bulat penuh sehingga tidak ada masalah pembulatan `long`, selalu ≥ `DendaFlat`, tidak pernah turun saat hari bertambah, memberi efek jera bertahap untuk keterlambatan panjang, dan pada hari ke-30 bernilai `80 × tarifHarian` (jauh lebih besar dari flat `30 × tarifHarian`).
- Dampak ke kode: `DendaProgresif.hitung(Aset, int)`.
- Tes yang membuktikan: `Minggu05AbstraksiTest` (`dendaProgresifMemenuhiSyaratMinimal`).

## A-04: status DIAJUKAN dalam kuota dan DITOLAK/DIBATALKAN dalam jadwal
- Pertanyaan: Apakah peminjaman berstatus `DIAJUKAN` dihitung dalam kuota laptop, dan apakah `DITOLAK` atau `DIBATALKAN` masih menempati jadwal?
- Keputusan:
  - `DIAJUKAN` **tidak** dihitung dalam kuota laptop; hanya status `DISETUJUI` dan `DIPINJAM` yang dihitung.
  - `DITOLAK` dan `DIBATALKAN` **tidak** lagi menempati jadwal sehingga slot waktunya dapat dipakai pengajuan baru.
- Alasan: Pengajuan yang belum disetujui belum tentu menjadi peminjaman aktif sehingga tidak boleh menghalangi kuota peminjam. Peminjaman yang sudah ditolak atau dibatalkan sudah berakhir dan asetnya bebas dipinjam di rentang waktu tersebut.
- Dampak ke kode: `JadwalPeminjaman.bentrok(Peminjaman)` dan `JadwalPeminjaman.ajukan(Peminjaman)`.
- Tes yang membuktikan: `AturanStatusJadwalTest` di folder `mahasiswa/`.

## A-05: pemetaan hierarki aset ke satu tabel
- Pertanyaan: Bagaimana hierarki `Aset` (`Ruang`, `Laptop`, `AlatLab`) dipetakan ke database PostgreSQL?
- Keputusan: Memakai pola *Single Table Inheritance* pada satu tabel `aset` sesuai skema bawaan `sql/schema.sql`, dengan kolom diskriminator `jenis` (`RUANG`, `LAPTOP`, `ALAT_LAB`) dan kolom khusus subtype yang bernilai `NULL` untuk jenis lain.
- Alasan: Jumlah subtype sedikit (3 jenis) dan atribut khususnya ringkas, sehingga query `cariByKode` maupun `semua` tidak membutuhkan `JOIN` multi-tabel. Konsekuensinya adalah kolom atribut khusus boleh `NULL`, dan validasi kelengkapannya dijaga oleh konstruktor/factory (`AsetFactory`).
- Dampak ke kode: `JdbcAsetDAO` (`simpan`, `isiAtributKhusus`, `petakan`).
- Tes yang membuktikan: `Minggu11DaoTest` (`simpanLaluCariRuang`, `simpanLaluCariLaptop`, `semuaMengembalikanSemuaAset`).
