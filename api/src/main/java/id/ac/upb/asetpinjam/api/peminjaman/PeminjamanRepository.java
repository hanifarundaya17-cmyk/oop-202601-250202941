package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.List;
import java.util.Optional;

/**
 * Kontrak penyimpanan data peminjaman pada lapisan API (diimplementasikan secara
 * in-memory untuk pengujian tanpa database dan JDBC untuk PostgreSQL).
 */
public interface PeminjamanRepository {

    /**
     * Menyimpan entitas peminjaman baru.
     *
     * @param peminjaman entitas peminjaman yang akan disimpan
     */
    void simpan(Peminjaman peminjaman);

    /**
     * Mencari peminjaman berdasarkan id.
     *
     * @param id pengenal unik peminjaman
     * @return {@link Optional} berisi peminjaman jika ditemukan, atau kosong jika tidak ada
     */
    Optional<Peminjaman> cariById(String id);

    /**
     * Mengembalikan seluruh data peminjaman terurut menurut waktu mulai dan id.
     *
     * @return daftar peminjaman
     */
    List<Peminjaman> semua();

    /**
     * Memperbarui status peminjaman yang sudah tersimpan.
     *
     * @param id pengenal unik peminjaman
     * @param status status baru peminjaman
     * @return {@code true} jika baris data ditemukan dan diperbarui
     */
    boolean perbaruiStatus(String id, StatusPeminjaman status);
}
