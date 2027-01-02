package id.ac.upb.asetpinjam.api.config;

import id.ac.upb.asetpinjam.dao.AsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcPeminjamanDAO;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.dao.PeminjamanDAO;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Konfigurasi Spring untuk merakit bean DAO JDBC dari modul {@code core} ketika
 * properti {@code asetpinjam.storage=jdbc} diaktifkan (mis. pada {@code docker compose up}).
 */
@Configuration
@ConditionalOnProperty(name = "asetpinjam.storage", havingValue = "jdbc")
public class DaoConfig {

    /**
     * Menyediakan bean {@link AsetDAO} berbasis JDBC menggunakan {@link Koneksi#baru()}.
     *
     * @return implementasi {@link JdbcAsetDAO}
     */
    @Bean
    public AsetDAO asetDAO() {
        return new JdbcAsetDAO(Koneksi::baru);
    }

    /**
     * Menyediakan bean {@link PeminjamanDAO} berbasis JDBC menggunakan {@link Koneksi#baru()}.
     *
     * @param asetDAO bean DAO aset untuk memuat relasi aset pada peminjaman
     * @return implementasi {@link JdbcPeminjamanDAO}
     */
    @Bean
    public PeminjamanDAO peminjamanDAO(AsetDAO asetDAO) {
        return new JdbcPeminjamanDAO(Koneksi::baru, asetDAO);
    }
}
