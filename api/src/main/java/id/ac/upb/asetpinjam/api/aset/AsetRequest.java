package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.JenisAset;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Badan permintaan untuk membuat aset baru ({@code POST /api/aset}).
 *
 * <p>Atribut umum ({@code jenis}, {@code kode}, {@code nama}) divalidasi dengan anotasi Jakarta
 * Validation, sedangkan atribut khusus per jenis ({@code kapasitas} untuk {@code RUANG};
 * {@code spesifikasi} dan {@code nomorInventaris} untuk {@code LAPTOP};
 * {@code laboratorium} dan {@code tingkatRisiko} untuk {@code ALAT_LAB}) dibiarkan opsional
 * di level DTO dan divalidasi oleh {@code AsetFactory} serta konstruktor domain.
 *
 * @param jenis jenis aset yang akan dibuat
 * @param kode kode unik aset (tidak boleh kosong)
 * @param nama nama deskriptif aset (tidak boleh kosong)
 * @param kapasitas kapasitas ruangan (khusus {@code RUANG}, harus &gt; 0)
 * @param spesifikasi spesifikasi perangkat (khusus {@code LAPTOP})
 * @param nomorInventaris nomor inventaris perangkat (khusus {@code LAPTOP})
 * @param laboratorium nama laboratorium tempat alat berada (khusus {@code ALAT_LAB})
 * @param tingkatRisiko nama enum {@code TingkatRisiko}: {@code RENDAH}, {@code SEDANG}, atau {@code TINGGI} (khusus {@code ALAT_LAB})
 */
@Schema(description = "Permintaan pembuatan aset baru (RUANG, LAPTOP, atau ALAT_LAB)")
public record AsetRequest(
        @Schema(description = "Jenis aset", example = "RUANG")
                @NotNull(message = "Jenis aset wajib diisi")
                JenisAset jenis,
        @Schema(description = "Kode unik aset", example = "R-101")
                @NotBlank(message = "Kode aset wajib diisi")
                String kode,
        @Schema(description = "Nama aset", example = "Ruang Seminar A")
                @NotBlank(message = "Nama aset wajib diisi")
                String nama,
        @Schema(description = "Kapasitas ruang (khusus RUANG, > 0)", example = "40") Integer kapasitas,
        @Schema(description = "Spesifikasi laptop (khusus LAPTOP)", example = "Intel i7, 16GB RAM")
                String spesifikasi,
        @Schema(description = "Nomor inventaris laptop (khusus LAPTOP)", example = "INV-L-001")
                String nomorInventaris,
        @Schema(description = "Nama laboratorium (khusus ALAT_LAB)", example = "Lab Jaringan")
                String laboratorium,
        @Schema(description = "Tingkat risiko alat lab: RENDAH, SEDANG, atau TINGGI", example = "SEDANG")
                String tingkatRisiko) {
}
