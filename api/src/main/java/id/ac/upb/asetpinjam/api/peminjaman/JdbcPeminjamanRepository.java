package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.dao.AsetDAO;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.dao.PeminjamanDAO;
import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

/**
 * Implementasi JDBC dari {@link PeminjamanRepository} yang menggunakan {@link PeminjamanDAO}
 * dan {@link AsetDAO} dari modul {@code core}. Aktif ketika {@code asetpinjam.storage=jdbc}.
 *
 * <p>Sebelum menyimpan peminjaman baru, kelas ini memastikan baris peminjam tersedia di tabel
 * {@code peminjam} ({@code ON CONFLICT DO NOTHING}) agar kendala foreign key tetap terpenuhi.
 */
@Repository
@Primary
@ConditionalOnProperty(name = "asetpinjam.storage", havingValue = "jdbc")
public class JdbcPeminjamanRepository implements PeminjamanRepository {

    private static final String SQL_PASTIKAN_PEMINJAM =
            "INSERT INTO peminjam (id, nama) VALUES (?, ?) ON CONFLICT (id) DO NOTHING";

    private static final String SQL_SEMUA =
            "SELECT pj.id, pj.peminjam_id, pm.nama AS peminjam_nama, "
                    + "pj.aset_kode, pj.mulai, pj.selesai, pj.status "
                    + "FROM peminjaman pj "
                    + "JOIN peminjam pm ON pm.id = pj.peminjam_id "
                    + "ORDER BY pj.mulai, pj.id";

    private final PeminjamanDAO peminjamanDao;
    private final AsetDAO asetDao;

    /**
     * Membuat {@code JdbcPeminjamanRepository} dengan DAO peminjaman dan DAO aset.
     *
     * @param peminjamanDao implementasi DAO peminjaman berbasis JDBC
     * @param asetDao implementasi DAO aset berbasis JDBC
     */
    public JdbcPeminjamanRepository(PeminjamanDAO peminjamanDao, AsetDAO asetDao) {
        this.peminjamanDao = peminjamanDao;
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        pastikanPeminjamAda(peminjaman.getPeminjam());
        peminjamanDao.simpan(peminjaman);
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        return peminjamanDao.cariById(id);
    }

    @Override
    public List<Peminjaman> semua() {
        record Baris(
                String id,
                String peminjamId,
                String peminjamNama,
                String asetKode,
                LocalDateTime mulai,
                LocalDateTime selesai,
                StatusPeminjaman status) {
        }

        List<Baris> barisList = new ArrayList<>();
        try (Connection c = Koneksi.baru();
                PreparedStatement ps = c.prepareStatement(SQL_SEMUA);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                barisList.add(new Baris(
                        rs.getString("id"),
                        rs.getString("peminjam_id"),
                        rs.getString("peminjam_nama"),
                        rs.getString("aset_kode"),
                        rs.getTimestamp("mulai").toLocalDateTime(),
                        rs.getTimestamp("selesai").toLocalDateTime(),
                        StatusPeminjaman.valueOf(rs.getString("status"))));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memuat daftar peminjaman", e);
        }

        List<Peminjaman> hasil = new ArrayList<>();
        for (Baris b : barisList) {
            Aset aset = asetDao.cariByKode(b.asetKode())
                    .orElseThrow(() -> new DataAksesException(
                            "Aset dengan kode " + b.asetKode() + " tidak ditemukan untuk peminjaman " + b.id(),
                            null));
            Peminjaman p = new Peminjaman(
                    b.id(), new Peminjam(b.peminjamId(), b.peminjamNama()), aset, b.mulai(), b.selesai());
            p.setStatusDariPenyimpanan(b.status());
            hasil.add(p);
        }
        return hasil;
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        return peminjamanDao.perbaruiStatus(id, status);
    }

    private void pastikanPeminjamAda(Peminjam peminjam) {
        try (Connection c = Koneksi.baru();
                PreparedStatement ps = c.prepareStatement(SQL_PASTIKAN_PEMINJAM)) {
            ps.setString(1, peminjam.id());
            ps.setString(2, peminjam.nama());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan data peminjam " + peminjam.id(), e);
        }
    }
}
