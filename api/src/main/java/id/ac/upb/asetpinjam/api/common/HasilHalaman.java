package id.ac.upb.asetpinjam.api.common;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * Pembungkus generik untuk hasil data berhalaman sehingga metadata paginasi
 * dapat dipakai ulang untuk berbagai tipe DTO respons tanpa duplikasi kelas.
 *
 * @param <T> tipe elemen data pada halaman
 * @param isi salinan tak berubah daftar elemen pada halaman ini
 * @param halaman nomor halaman berbasis nol (&ge; 0)
 * @param ukuran jumlah maksimum elemen per halaman (&gt; 0)
 * @param total total seluruh elemen sebelum dipotong per halaman (&ge; 0)
 */
@Schema(description = "Pembungkus generik respons data berhalaman")
public record HasilHalaman<T>(
        @Schema(description = "Daftar elemen pada halaman saat ini") List<T> isi,
        @Schema(description = "Nomor halaman (mulai dari 0)", example = "0") int halaman,
        @Schema(description = "Jumlah maksimum elemen per halaman", example = "10") int ukuran,
        @Schema(description = "Total keseluruhan elemen", example = "25") long total) {

    /**
     * Memvalidasi parameter paginasi dan membuat salinan tak berubah dari {@code isi}.
     *
     * @throws IllegalArgumentException jika {@code isi} null atau parameter numerik tidak valid
     */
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

    /**
     * Memotong daftar lengkap menjadi satu halaman {@link HasilHalaman}.
     *
     * @param <T> tipe elemen daftar
     * @param semua daftar sumber lengkap (tidak boleh {@code null})
     * @param halaman nomor halaman berbasis nol (&ge; 0)
     * @param ukuran jumlah maksimum elemen per halaman (&gt; 0)
     * @return objek {@code HasilHalaman} berisi irisan data yang sesuai
     * @throws IllegalArgumentException jika argumen tidak valid
     */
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
