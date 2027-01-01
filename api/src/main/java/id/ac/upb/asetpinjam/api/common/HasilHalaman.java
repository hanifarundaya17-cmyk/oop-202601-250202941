package id.ac.upb.asetpinjam.api.common;

import java.util.List;

/**
 * Pembungkus generik untuk hasil data berhalaman sehingga metadata paginasi
 * dapat dipakai ulang untuk berbagai tipe DTO respons (mis. AsetResponse) tanpa duplikasi kelas.
 */
public record HasilHalaman<T>(List<T> isi, int halaman, int ukuran, long total) {

    public HasilHalaman {
        if (isi == null) {
            throw new IllegalArgumentException("Isi halaman tidak boleh null");
        }
        if (halaman < 0) {
            throw new IllegalArgumentException("Nomor halaman tidak boleh negatif");
        }
        if (ukuran <= 0) {
            throw new IllegalArgumentException("Ukuran halaman harus lebih dari 0");
        }
        if (total < 0) {
            throw new IllegalArgumentException("Total data tidak boleh negatif");
        }
        isi = List.copyOf(isi);
    }

    public static <T> HasilHalaman<T> dari(List<T> semua, int halaman, int ukuran) {
        if (semua == null) {
            throw new IllegalArgumentException("Daftar sumber tidak boleh null");
        }
        if (halaman < 0) {
            throw new IllegalArgumentException("Nomor halaman tidak boleh negatif");
        }
        if (ukuran <= 0) {
            throw new IllegalArgumentException("Ukuran halaman harus lebih dari 0");
        }
        int awal = halaman * ukuran;
        if (awal >= semua.size()) {
            return new HasilHalaman<>(List.of(), halaman, ukuran, semua.size());
        }
        int akhir = Math.min(awal + ukuran, semua.size());
        return new HasilHalaman<>(semua.subList(awal, akhir), halaman, ukuran, semua.size());
    }
}
