# Catatan Minggu 02: Class, Object, Encapsulation

## Yang saya kerjakan
Minggu ini saya membuat class `Aset`, yaitu representasi barang yang bisa dipinjam. Isinya kode, nama, status, dan kondisi, semuanya saya buat private supaya tidak bisa diubah sembarangan dari luar. Waktu objek baru dibuat, statusnya otomatis tersedia dan kondisinya baik. Saya juga menambahkan pengecekan, jadi kalau kode atau nama dikosongkan, program langsung menolaknya. Kode barang tidak saya beri setter karena setelah dibuat seharusnya tidak berubah lagi.

## Keputusan desain
Kode dan nama saya simpan apa adanya, tanpa dipotong spasinya dan tanpa diubah ke huruf besar. Alasannya sederhana: aturan tugas cuma minta keduanya tidak boleh null atau kosong, jadi saya tidak mau menambah aturan sendiri yang tidak diminta. Penjelasan lengkapnya ada di docs/asumsi.md (A-02). Untuk field kode, saya buat final supaya setelah objek jadi, kodenya tidak bisa diganti lagi.

## Kendala
Yang paling bikin bingung di awal itu waktu mau menjalankan tes. Saya ketik `bash scripts/uji.sh` di PowerShell, tapi malah muncul error WSL. Ternyata laptop saya belum punya Linux yang terpasang di WSL. Akhirnya saya pakai `.\scripts\uji.ps1` saja, dan itu jalan.
Lalu saya sempat salah nama enum. Saya kira namanya `KondisiAset`, padahal di file tes namanya `Kondisi`. Baru ketahuan setelah saya baca isi tesnya, jadi langsung saya betulkan.
Satu lagi soal kode barang. Awalnya kodenya saya rapikan dengan trim dan dijadikan huruf besar, tapi di catatan keputusan saya tulis kode disimpan apa adanya. Itu tidak nyambung, jadi kodenya saya ubah. Sekarang `isBlank()` dipakai untuk mengecek apakah isinya kosong/spasi saja, bukan untuk mengubah isi yang disimpan.
Sebelumnya implementasi `Aset` juga sempat tersimpan di folder test (menimpa `Minggu02AsetTest.java` dan diubah namanya menjadi `test/.../Aset.java`) serta ada file `IllegalArgumentException.java` nyasar di folder test. Setelah dicek, implementasi dipindahkan ke `core/src/main/java/id/ac/upb/asetpinjam/model/Aset.java`, `Minggu02AsetTest.java` dipulihkan dari template awal, dan file nyasar dihapus.

## Penggunaan AI
- Alat yang dipakai: claude.ai, Antigravity (Gemini)
- Bagian yang dibantu AI: pemahaman sintaks Java (`claude.ai`), serta perbaikan penempatan file `model/Aset.java`, pemulihan `Minggu02AsetTest.java`, penghapusan file duplikat di folder test, dan penyelarasan `docs/asumsi.md` (Antigravity)
- Prompt utama:
  - "ini apa maksud dari bahasa pemrogramanya dan bantu saya betulkan"
  - "kerjakan @[oop-202601-250202941/docs/minggu-02.md]"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: tidak ada perubahan lain di luar penyesuaian keputusan desain A-02 agar kode dan catatan konsisten.
- Satu hal yang saya pahami lebih baik sekarang: enkapsulasi bukan cuma field private dan getter setter, tapi class harus menjaga datanya sendiri supaya tidak pernah berisi nilai yang salah. Makanya pengecekan saya taruh di konstruktor dan setter.
