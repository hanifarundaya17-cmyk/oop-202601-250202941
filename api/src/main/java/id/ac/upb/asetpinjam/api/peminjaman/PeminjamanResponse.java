package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/**
 * Representasi JSON respons untuk satu data peminjaman aset.
 *
 * @param id pengenal unik peminjaman
 * @param peminjamId pengenal peminjam
 * @param peminjamNama nama peminjam
 * @param asetKode kode aset yang dipinjam
 * @param asetNama nama aset yang dipinjam
 * @param mulai waktu mulai peminjaman
 * @param selesai waktu selesai peminjaman
 * @param status status terkini peminjaman
 */
@Schema(description = "Data peminjaman aset")
public record PeminjamanResponse(
        @Schema(description = "ID peminjaman", example = "PJ-1001") String id,
        @Schema(description = "ID peminjam", example = "250202941") String peminjamId,
        @Schema(description = "Nama peminjam", example = "Budi Santoso") String peminjamNama,
        @Schema(description = "Kode aset", example = "R-101") String asetKode,
        @Schema(description = "Nama aset", example = "Ruang Seminar A") String asetNama,
        @Schema(description = "Waktu mulai", example = "2026-11-10T08:00:00") LocalDateTime mulai,
        @Schema(description = "Waktu selesai", example = "2026-11-10T10:00:00") LocalDateTime selesai,
        @Schema(description = "Status peminjaman", example = "DIAJUKAN") StatusPeminjaman status) {

    /**
     * Mengonversi entitas domain {@link Peminjaman} menjadi DTO respons {@link PeminjamanResponse}.
     *
     * @param p entitas peminjaman
     * @return objek {@code PeminjamanResponse}
     */
    public static PeminjamanResponse dari(Peminjaman p) {
        return new PeminjamanResponse(
                p.getId(),
                p.getPeminjam().id(),
                p.getPeminjam().nama(),
                p.getAset().getKode(),
                p.getAset().getNama(),
                p.getMulai(),
                p.getSelesai(),
                p.getStatus());
    }
}
