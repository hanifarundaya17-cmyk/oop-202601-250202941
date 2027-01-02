package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.exception.AsetPinjamException;

/**
 * Pengecualian yang dilempar saat data peminjaman dengan id tertentu tidak ditemukan.
 * Dipetakan ke respons HTTP {@code 404 Not Found} oleh
 * {@link id.ac.upb.asetpinjam.api.error.GlobalExceptionHandler}.
 */
public class PeminjamanTidakDitemukanException extends AsetPinjamException {

    /**
     * Membuat pengecualian dengan pesan yang menyertakan id peminjaman yang dicari.
     *
     * @param id pengenal peminjaman yang tidak ditemukan
     */
    public PeminjamanTidakDitemukanException(String id) {
        super("Peminjaman dengan id " + id + " tidak ditemukan");
    }
}
