package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Kondisi;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/**
 * Badan permintaan pengembalian aset ({@code POST /api/peminjaman/{id}/kembalikan}, FR-5 &amp; FR-6).
 *
 * <p>Seluruh field bersifat opsional; bila tidak dikirim, sistem memakai waktu saat ini,
 * mempertahankan kondisi aset terakhir, dan menggunakan aturan denda {@code FLAT}.
 *
 * @param waktuKembali waktu aktual pengembalian aset
 * @param kondisiKembali kondisi fisik aset saat diterima kembali
 * @param aturanDenda strategi perhitungan denda: {@code FLAT} (default) atau {@code PROGRESIF}
 */
@Schema(description = "Detail pengembalian aset dan pilihan strategi perhitungan denda")
public record KembalikanPeminjamanRequest(
        @Schema(description = "Waktu pengembalian aktual (default: waktu server saat ini)", example = "2026-11-10T10:00:00")
                LocalDateTime waktuKembali,
        @Schema(description = "Kondisi fisik aset saat dikembalikan", example = "BAIK")
                Kondisi kondisiKembali,
        @Schema(description = "Strategi denda: FLAT atau PROGRESIF (default: FLAT)", example = "PROGRESIF")
                String aturanDenda) {
}
