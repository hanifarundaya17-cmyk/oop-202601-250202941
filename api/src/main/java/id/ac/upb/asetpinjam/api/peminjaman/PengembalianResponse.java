package id.ac.upb.asetpinjam.api.peminjaman;

/** Minggu 14: respons pengembalian aset beserta rincian denda (FR-5, FR-6). */
public record PengembalianResponse(
        PeminjamanResponse peminjaman,
        int hariTerlambat,
        String aturanDenda,
        long denda) {
}
