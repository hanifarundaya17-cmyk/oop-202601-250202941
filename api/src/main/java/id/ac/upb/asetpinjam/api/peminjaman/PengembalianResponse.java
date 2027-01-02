package id.ac.upb.asetpinjam.api.peminjaman;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Representasi JSON respons untuk proses pengembalian aset beserta rincian denda (FR-5 &amp; FR-6).
 *
 * @param peminjaman data peminjaman setelah berstatus {@code DIKEMBALIKAN}
 * @param hariTerlambat jumlah hari keterlambatan hasil pembulatan ke atas per 24 jam (A-06)
 * @param aturanDenda nama strategi denda yang dipakai ({@code FLAT} atau {@code PROGRESIF})
 * @param denda total denda keterlambatan dalam rupiah
 */
@Schema(description = "Ringkasan pengembalian aset dan perhitungan denda")
public record PengembalianResponse(
        @Schema(description = "Data peminjaman terbaru") PeminjamanResponse peminjaman,
        @Schema(description = "Jumlah hari terlambat (pembulatan ke atas per 24 jam)", example = "2")
                int hariTerlambat,
        @Schema(description = "Aturan denda yang diterapkan", example = "PROGRESIF") String aturanDenda,
        @Schema(description = "Total denda dalam rupiah", example = "30000") long denda) {
}
