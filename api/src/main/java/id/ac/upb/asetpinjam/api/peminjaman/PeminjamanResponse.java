package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.LocalDateTime;

/** Minggu 14: bentuk JSON respons peminjaman. */
public record PeminjamanResponse(
        String id,
        String peminjamId,
        String peminjamNama,
        String asetKode,
        String asetNama,
        LocalDateTime mulai,
        LocalDateTime selesai,
        StatusPeminjaman status) {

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
