package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Implementasi JDBC untuk {@link PeminjamanDAO}.
 *
 * <p>Seluruh query memakai {@link PreparedStatement} dan {@code try-with-resources},
 * membungkus {@link SQLException} ke {@link DataAksesException}, memuat data peminjam
 * dengan {@code JOIN}, serta menutup koneksi pertama sebelum memuat relasi aset melalui
 * {@link AsetDAO}.
 */
public class JdbcPeminjamanDAO implements PeminjamanDAO {

    private static final String SQL_SIMPAN =
            "INSERT INTO peminjaman (id, peminjam_id, aset_kode, mulai, selesai, status) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_CARI_BY_ID =
            "SELECT pj.id, pj.peminjam_id, pm.nama AS peminjam_nama, "
                    + "pj.aset_kode, pj.mulai, pj.selesai, pj.status "
                    + "FROM peminjaman pj "
                    + "JOIN peminjam pm ON pm.id = pj.peminjam_id "
                    + "WHERE pj.id = ?";

    private static final String SQL_PERBARUI_STATUS =
            "UPDATE peminjaman SET status = ? WHERE id = ?";

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanDAO(Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {
        if (sumberKoneksi == null || asetDao == null) {
            throw new IllegalArgumentException("sumberKoneksi dan asetDao tidak boleh null");
        }
        this.sumberKoneksi = sumberKoneksi;
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        if (peminjaman == null) {
            throw new IllegalArgumentException("Peminjaman tidak boleh null");
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_SIMPAN)) {
            ps.setString(1, peminjaman.getId());
            ps.setString(2, peminjaman.getPeminjam().id());
            ps.setString(3, peminjaman.getAset().getKode());
            ps.setTimestamp(4, Timestamp.valueOf(peminjaman.getMulai()));
            ps.setTimestamp(5, Timestamp.valueOf(peminjaman.getSelesai()));
            ps.setString(6, peminjaman.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan peminjaman " + peminjaman.getId(), e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        if (id == null) {
            throw new IllegalArgumentException("ID peminjaman tidak boleh null");
        }
        String peminjamId;
        String peminjamNama;
        String asetKode;
        LocalDateTime mulai;
        LocalDateTime selesai;
        StatusPeminjaman status;

        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_CARI_BY_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                peminjamId = rs.getString("peminjam_id");
                peminjamNama = rs.getString("peminjam_nama");
                asetKode = rs.getString("aset_kode");
                mulai = rs.getTimestamp("mulai").toLocalDateTime();
                selesai = rs.getTimestamp("selesai").toLocalDateTime();
                status = StatusPeminjaman.valueOf(rs.getString("status"));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjaman " + id, e);
        }

        // Koneksi pertama sudah ditutup sebelum memanggil asetDao agar tidak menahan dua koneksi sekaligus.
        Aset aset = asetDao.cariByKode(asetKode)
                .orElseThrow(() -> new DataAksesException(
                        "Aset dengan kode " + asetKode + " tidak ditemukan untuk peminjaman " + id, null));
        Peminjaman peminjaman = new Peminjaman(id, new Peminjam(peminjamId, peminjamNama), aset, mulai, selesai);
        peminjaman.setStatusDariPenyimpanan(status);
        return Optional.of(peminjaman);
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        if (id == null || status == null) {
            throw new IllegalArgumentException("ID dan status tidak boleh null");
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_PERBARUI_STATUS)) {
            ps.setString(1, status.name());
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui status peminjaman " + id, e);
        }
    }
}
