package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.StatusAset;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Badan permintaan untuk memperbarui atribut dasar aset ({@code PUT /api/aset/{kode}}, FR-1).
 *
 * <p>Semua field bersifat opsional; field yang bernilai {@code null} tidak mengubah nilai sebelumnya.
 *
 * @param nama nama baru aset (bila diisi tidak boleh kosong)
 * @param status status ketersediaan baru aset
 * @param kondisi kondisi fisik baru aset
 */
@Schema(description = "Permintaan pembaruan sebagian atribut dasar aset; field null tidak diubah")
public record AsetUbahRequest(
        @Schema(description = "Nama baru aset", example = "Aula Utama") String nama,
        @Schema(description = "Status ketersediaan aset", example = "TERSEDIA") StatusAset status,
        @Schema(description = "Kondisi fisik aset", example = "RUSAK_RINGAN") Kondisi kondisi) {
}
