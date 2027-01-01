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
 * Minggu 14: merakit bean DAO JDBC dari modul core saat asetpinjam.storage=jdbc.
 */
@Configuration
@ConditionalOnProperty(name = "asetpinjam.storage", havingValue = "jdbc")
public class DaoConfig {

    @Bean
    public AsetDAO asetDAO() {
        return new JdbcAsetDAO(Koneksi::baru);
    }

    @Bean
    public PeminjamanDAO peminjamanDAO(AsetDAO asetDAO) {
        return new JdbcPeminjamanDAO(Koneksi::baru, asetDAO);
    }
}
