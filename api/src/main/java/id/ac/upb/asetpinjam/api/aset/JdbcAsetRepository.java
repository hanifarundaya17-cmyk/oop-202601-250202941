package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.dao.AsetDAO;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import java.util.Optional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

/**
 * Implementasi JDBC dari {@link AsetRepository} yang mendelegasikan operasi ke {@link AsetDAO}
 * pada modul {@code core}. Aktif ketika properti {@code asetpinjam.storage=jdbc}.
 */
@Repository
@Primary
@ConditionalOnProperty(name = "asetpinjam.storage", havingValue = "jdbc")
public class JdbcAsetRepository implements AsetRepository {

    private final AsetDAO asetDao;

    /**
     * Membuat {@code JdbcAsetRepository} dengan DAO aset.
     *
     * @param asetDao implementasi DAO aset berbasis JDBC
     */
    public JdbcAsetRepository(AsetDAO asetDao) {
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Aset aset) {
        asetDao.simpan(aset);
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        return asetDao.cariByKode(kode);
    }

    @Override
    public List<Aset> semua() {
        return asetDao.semua();
    }

    @Override
    public boolean hapus(String kode) {
        return asetDao.hapus(kode);
    }

    /**
     * Memperbarui atribut dasar aset (nama, status, kondisi) pada basis data.
     *
     * @param aset objek aset dengan nilai terbaru
     */
    public void perbarui(Aset aset) {
        asetDao.perbarui(aset);
    }
}
