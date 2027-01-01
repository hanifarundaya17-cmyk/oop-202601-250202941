package id.ac.upb.asetpinjam.api.peminjaman;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/** Minggu 14: permintaan pengajuan peminjaman baru (FR-2). */
public record AjukanPeminjamanRequest(
        String id,
        @NotBlank(message = "ID peminjam wajib diisi") String peminjamId,
        @NotBlank(message = "Nama peminjam wajib diisi") String peminjamNama,
        @NotBlank(message = "Kode aset wajib diisi") String asetKode,
        @NotNull(message = "Waktu mulai wajib diisi") LocalDateTime mulai,
        @NotNull(message = "Waktu selesai wajib diisi") LocalDateTime selesai) {
}
