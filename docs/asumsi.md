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

## A-06: pembulatan keterlambatan (1 menit atau 25 jam)
- Pertanyaan: Bagaimana denda dihitung bila terlambat 1 menit atau 25 jam? (Aturan ambigu #2.)
- Keputusan: Setiap keterlambatan melewati waktu `selesai` dibulatkan ke atas per 24 jam penuh (`Math.ceilDiv(detikTerlambat, 86_400)`). Tepat waktu atau lebih awal = `0` hari; terlambat 1 menit = `1` hari; tepat 24 jam = `1` hari; 25 jam = `2` hari.
- Alasan: Sederhana, tegas, tanpa angka pecahan rupiah, serta konsisten dengan antarmuka `hitungDenda(int hariTerlambat)` dan `AturanDenda.hitung(Aset, int)` yang menerima hari bulat.
- Dampak ke kode: `PeminjamanService.hitungHariTerlambat(LocalDateTime, LocalDateTime)` dan `PeminjamanService.kembalikan(...)`.
- Tes yang membuktikan: `Minggu14IntegrasiApiTest.terlambatSatuMenitDan25JamDibulatkanKeAtas` dan `AturanAmbiguLengkapTest.dendaHariBulatSetelahPembulatanA06`.

## A-07: meminjam aset yang sama dua kali di hari yang sama
- Pertanyaan: Bolehkah satu peminjam meminjam aset yang sama dua kali pada hari yang sama? (Aturan ambigu #3.)
- Keputusan: Boleh, selama kedua rentang waktu `[mulai, selesai)` tidak bentrok (dan tetap mematuhi batas durasi ruang serta kuota laptop).
- Alasan: Satu pengguna sangat wajar memakai ruang/aset yang sama pada sesi pagi dan sesi sore yang terpisah tanpa menghalangi peminjam lain di jam di antaranya.
- Dampak ke kode: `JadwalPeminjaman.bentrok(Peminjaman)` dan `JadwalPeminjaman.ajukan(Peminjaman)`.
- Tes yang membuktikan: `AturanAmbiguLengkapTest.satuPeminjamBolehPinjamAsetSamaDuaKaliAsalTidakBentrok` dan `Minggu14IntegrasiApiTest.satuPeminjamBolehPinjamAsetSamaDuaKaliDiHariSama`.

## A-08: tanggung jawab kerusakan tanpa saksi saat pengembalian
- Pertanyaan: Siapa menanggung biaya bila kondisi aset saat kembali lebih buruk dan tidak ada saksi? (Aturan ambigu #4.)
- Keputusan: Ditanggung oleh peminjam terakhir yang tercatat memegang aset tersebut, berdasarkan perbandingan kondisi saat serah terima dan `kondisiKembali` saat pengembalian dicatat petugas. Apabila `kondisiKembali` menjadi `RUSAK_BERAT`, status aset otomatis diubah menjadi `RUSAK`.
- Alasan: Dalam sistem peminjaman tanpa saksi, rantai serah terima tercatat adalah satu-satunya bukti objektif untuk akuntabilitas aset.
- Dampak ke kode: `PeminjamanService.kembalikan(...)` dan `Aset.setKondisi(Kondisi)` / `Aset.setStatus(StatusAset)`.
- Tes yang membuktikan: `AturanAmbiguLengkapTest.asetRusakBeratSetelahPengembalianTidakBisaDipinjamA08` dan `Minggu14IntegrasiApiTest.kembalikanRusakBeratMengubahStatusAsetMenjadiRusak`.

## A-09: pengajuan disetujui tetapi aset rusak sebelum serah terima
- Pertanyaan: Apa yang terjadi pada pengajuan yang sudah `DISETUJUI` bila aset dinyatakan rusak sebelum serah terima? (Aturan ambigu #5.)
- Keputusan: Serah terima (`pinjam`) diblokir karena `aset.bisaDipinjam()` bernilai `false` (status bukan `TERSEDIA` atau kondisi `RUSAK_BERAT`). Pengajuan tetap berstatus `DISETUJUI` sampai dibatalkan (`DIBATALKAN`) oleh petugas/admin.
- Alasan: Mencegah peminjaman aset yang tidak layak pakai atau membahayakan peminjam, sekaligus menjaga riwayat status agar perubahan eksplisit melalui endpoint `batalkan`.
- Dampak ke kode: `PeminjamanService.pinjam(String)` dan `Aset.bisaDipinjam()`.
- Tes yang membuktikan: `AturanAmbiguLengkapTest.asetRusakBeratDiblokirSaatSerahTerimaA09` dan `Minggu14IntegrasiApiTest.serahTerimaDiblokirJikaAsetRusakBerat`.

## A-10: pembatalan mendadak dan transisi DIAJUKAN ke DIBATALKAN
- Pertanyaan: Apakah pembatalan mendadak (kurang dari 1 jam sebelum mulai) dikenai sanksi? Bolehkah `DIAJUKAN` langsung `DIBATALKAN`? (Aturan ambigu #6.)
- Keputusan: Pembatalan mendadak **tidak** dikenai sanksi finansial karena keterlambatan pengembalian dan pembatalan adalah dua hal berbeda. Status `DIAJUKAN` **tidak** boleh langsung pindah ke `DIBATALKAN`; sesuai aturan pasti transisi status, `DIAJUKAN` hanya dapat berpindah ke `DISETUJUI` atau `DITOLAK`, sedangkan pembatalan hanya dari `DISETUJUI -> DIBATALKAN`.
- Alasan: Konsisten dengan tabel transisi status pasti di `docs/aturan-bisnis.md` dan `Peminjaman.TRANSISI_SAH`.
- Dampak ke kode: `Peminjaman.ubahStatus(StatusPeminjaman)`.
- Tes yang membuktikan: `AturanAmbiguLengkapTest.diajukanTidakBolehLangsungDibatalkanA10` dan `Minggu14IntegrasiApiTest.diajukanTidakBolehLangsungDibatalkan`.

## A-11: pemilihan mode penyimpanan API (`memory` vs `jdbc`)
- Pertanyaan: Bagaimana `JdbcAsetRepository` dan `JdbcPeminjamanRepository` dipakai saat `docker compose up` tanpa merusak tes terbuka minggu 12–13 yang dijalankan di CI?
- Keputusan: Menambahkan properti `asetpinjam.storage` (env `ASETPINJAM_STORAGE`). Nilai default di `application.properties` adalah `memory` agar `Minggu12AsetApiTest` dan `Minggu13LanjutanApiTest` tetap hijau dan terisolasi dari data `sql/seed.sql` di CI, sedangkan `docker-compose.yml` menyetel `ASETPINJAM_STORAGE=jdbc` sehingga container API selalu terhubung ke PostgreSQL via `JdbcAsetDAO` dan `JdbcPeminjamanDAO`.
- Alasan: CI menyetel `DB_URL` sekaligus mengisi `seed.sql` (yang berisi beberapa baris `RUANG`/`LAPTOP`), sehingga mengaktifkan JDBC otomatis dari `DB_URL` akan membuat asersi `Minggu13LanjutanApiTest.laporanAsetPerJenisMemakaiStream` gagal (`RUANG=5`, bukan `2`).
- Dampak ke kode: `DaoConfig`, `JdbcAsetRepository`, `JdbcPeminjamanRepository`, `application.properties`, `docker-compose.yml`.
- Tes yang membuktikan: `Minggu12AsetApiTest`, `Minggu13LanjutanApiTest`, `Minggu14IntegrasiApiTest`.
