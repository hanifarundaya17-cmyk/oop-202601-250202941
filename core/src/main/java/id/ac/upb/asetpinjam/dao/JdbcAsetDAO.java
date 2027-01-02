package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Implementasi JDBC untuk {@link AsetDAO} menggunakan pola <i>Single Table Inheritance</i>
 * pada tabel {@code aset} (asumsi {@code A-05}).
 *
 * <p>Seluruh query memakai {@link PreparedStatement} dan {@code try-with-resources},
 * membungkus {@link SQLException} ke {@link DataAksesException}, dan merekonstruksi
 * objek aset melalui {@link AsetFactory}.
 */
public class JdbcAsetDAO implements AsetDAO {

    private static final String SQL_SIMPAN =
            "INSERT INTO aset "
                    + "(kode, nama, jenis, status, kondisi, kapasitas, spesifikasi, "
                    + "nomor_inventaris, laboratorium, tingkat_risiko) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_CARI_BY_KODE =
            "SELECT kode, nama, jenis, status, kondisi, kapasitas, spesifikasi, "
                    + "nomor_inventaris, laboratorium, tingkat_risiko "
                    + "FROM aset WHERE kode = ?";

    private static final String SQL_SEMUA =
            "SELECT kode, nama, jenis, status, kondisi, kapasitas, spesifikasi, "
                    + "nomor_inventaris, laboratorium, tingkat_risiko "
                    + "FROM aset ORDER BY kode";

    private static final String SQL_PERBARUI =
            "UPDATE aset SET nama = ?, status = ?, kondisi = ? WHERE kode = ?";

    private static final String SQL_HAPUS = "DELETE FROM aset WHERE kode = ?";

    private final Supplier<Connection> sumberKoneksi;

    public JdbcAsetDAO(Supplier<Connection> sumberKoneksi) {
        if (sumberKoneksi == null) {
            throw new IllegalArgumentException("sumberKoneksi tidak boleh null");
        }
        this.sumberKoneksi = sumberKoneksi;
    }

    @Override
    public void simpan(Aset aset) {
        if (aset == null) {
            throw new IllegalArgumentException("Aset tidak boleh null");
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_SIMPAN)) {
            ps.setString(1, aset.getKode());
            ps.setString(2, aset.getNama());
            ps.setString(3, aset.getJenis().name());
            ps.setString(4, aset.getStatus().name());
            ps.setString(5, aset.getKondisi().name());
            isiAtributKhusus(ps, aset);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan aset " + aset.getKode(), e);
        }
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        if (kode == null) {
            throw new IllegalArgumentException("Kode aset tidak boleh null");
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_CARI_BY_KODE)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(petakan(rs));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari aset " + kode, e);
        }
    }

    @Override
    public List<Aset> semua() {
        List<Aset> hasil = new ArrayList<>();
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_SEMUA);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(petakan(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memuat daftar aset", e);
        }
    }

    @Override
    public void perbarui(Aset aset) {
        if (aset == null) {
            throw new IllegalArgumentException("Aset tidak boleh null");
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_PERBARUI)) {
            ps.setString(1, aset.getNama());
            ps.setString(2, aset.getStatus().name());
            ps.setString(3, aset.getKondisi().name());
            ps.setString(4, aset.getKode());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui aset " + aset.getKode(), e);
        }
    }

    @Override
    public boolean hapus(String kode) {
        if (kode == null) {
            throw new IllegalArgumentException("Kode aset tidak boleh null");
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_HAPUS)) {
            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus aset " + kode, e);
        }
    }

    private void isiAtributKhusus(PreparedStatement ps, Aset aset) throws SQLException {
        ps.setNull(6, Types.INTEGER);
        ps.setNull(7, Types.VARCHAR);
        ps.setNull(8, Types.VARCHAR);
        ps.setNull(9, Types.VARCHAR);
        ps.setNull(10, Types.VARCHAR);

        if (aset instanceof Ruang r) {
            ps.setInt(6, r.getKapasitas());
        } else if (aset instanceof Laptop l) {
            ps.setString(7, l.getSpesifikasi());
            ps.setString(8, l.getNomorInventaris());
        } else if (aset instanceof AlatLab t) {
            ps.setString(9, t.getLaboratorium());
            ps.setString(10, t.getTingkatRisiko().name());
        } else {
            throw new IllegalArgumentException("Jenis aset tidak dikenali: " + aset.getClass().getName());
        }
    }

    private Aset petakan(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        JenisAset jenis = JenisAset.valueOf(rs.getString("jenis"));
        StatusAset status = StatusAset.valueOf(rs.getString("status"));
        Kondisi kondisi = Kondisi.valueOf(rs.getString("kondisi"));

        Aset aset = switch (jenis) {
            case RUANG -> AsetFactory.buat(jenis, kode, nama, String.valueOf(rs.getInt("kapasitas")));
            case LAPTOP -> AsetFactory.buat(
                    jenis, kode, nama, rs.getString("spesifikasi"), rs.getString("nomor_inventaris"));
            case ALAT_LAB -> AsetFactory.buat(
                    jenis, kode, nama, rs.getString("laboratorium"), rs.getString("tingkat_risiko"));
        };
        aset.setStatus(status);
        aset.setKondisi(kondisi);
        return aset;
    }
}
