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
- Keputusan: (isi)
- Alasan: (isi)
- Dampak ke kode: (isi)
- Tes yang membuktikan: (isi)

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.

## A-02: normalisasi kode dan nama aset
- Pertanyaan: Apakah `kode` dan `nama` aset dinormalisasi (di-`trim` / diubah ke huruf besar)?
- Keputusan: Tidak dinormalisasi; `kode` dan `nama` disimpan apa adanya. Validasi hanya memeriksa bahwa nilainya tidak `null` atau kosong/spasi saja (`isBlank()`).
- Alasan: Aturan pasti minggu 2 hanya mensyaratkan kode dan nama tidak boleh `null` atau kosong, tanpa mewajibkan perubahan format.
- Dampak ke kode: `Aset(String kode, String nama)` dan `Aset.setNama(String nama)`.
- Tes yang membuktikan: `Minggu02AsetTest` (`kodeKosongDitolak`, `namaKosongDitolak`, `setNamaMemvalidasi`).
