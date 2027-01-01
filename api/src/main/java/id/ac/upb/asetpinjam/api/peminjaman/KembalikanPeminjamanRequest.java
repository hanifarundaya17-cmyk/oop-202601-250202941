package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Kondisi;
import java.time.LocalDateTime;

/**
 * Minggu 14: permintaan pengembalian aset (FR-5, FR-6).
 * aturanDenda: "FLAT" (default) atau "PROGRESIF".
 */
public record KembalikanPeminjamanRequest(
        LocalDateTime waktuKembali,
        Kondisi kondisiKembali,
        String aturanDenda) {
}
