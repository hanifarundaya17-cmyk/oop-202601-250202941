package id.ac.upb.asetpinjam.api.peminjaman;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * Badan permintaan pengajuan peminjaman aset baru ({@code POST /api/peminjaman}, FR-2).
 *
 * @param id pengenal unik peminjaman; bila kosong akan dibuat otomatis berformat {@code PJ-XXXXXXXX}
 * @param peminjamId pengenal peminjam (NIM atau NIP)
 * @param peminjamNama nama lengkap peminjam
 * @param asetKode kode aset yang akan dipinjam
 * @param mulai waktu mulai peminjaman
 * @param selesai waktu selesai peminjaman (harus setelah {@code mulai})
 */
@Schema(description = "Permintaan pengajuan peminjaman aset baru")
public record AjukanPeminjamanRequest(
        @Schema(description = "ID peminjaman opsional; otomatis dibuat jika kosong", example = "PJ-1001")
                String id,
        @Schema(description = "ID peminjam (NIM/NIP)", example = "250202941")
                @NotBlank(message = "ID peminjam wajib diisi")
                String peminjamId,
        @Schema(description = "Nama lengkap peminjam", example = "Budi Santoso")
                @NotBlank(message = "Nama peminjam wajib diisi")
                String peminjamNama,
        @Schema(description = "Kode aset yang dipinjam", example = "R-101")
                @NotBlank(message = "Kode aset wajib diisi")
                String asetKode,
        @Schema(description = "Waktu mulai peminjaman (ISO-8601)", example = "2026-11-10T08:00:00")
                @NotNull(message = "Waktu mulai wajib diisi")
                LocalDateTime mulai,
        @Schema(description = "Waktu selesai peminjaman (ISO-8601)", example = "2026-11-10T10:00:00")
                @NotNull(message = "Waktu selesai wajib diisi")
                LocalDateTime selesai) {
}
