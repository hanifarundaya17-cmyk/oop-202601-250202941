package id.ac.upb.asetpinjam.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Konfigurasi dokumentasi OpenAPI / Swagger UI untuk REST API Aset-Pinjam.
 *
 * <p>Spesifikasi JSON tersedia di {@code /v3/api-docs} dan antarmuka interaktif
 * tersedia di {@code /swagger-ui.html}.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Membangun metadata OpenAPI utama termasuk informasi versi, kontak pengelola,
     * server lokal, dan pengelompokan tag endpoint.
     *
     * @return objek {@link OpenAPI} untuk springdoc
     */
    @Bean
    public OpenAPI asetPinjamOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Aset-Pinjam REST API")
                        .version("0.1.0")
                        .description(
                                "API sistem peminjaman ruang, laptop, dan alat laboratorium kampus "
                                        + "(Praktikum OOP 202601, Universitas Putra Bangsa). "
                                        + "Mendukung pengelolaan aset (FR-1), siklus hidup peminjaman "
                                        + "beserta validasi bentrok/kuota/batas durasi (FR-2 s.d. FR-5), "
                                        + "perhitungan denda dengan pola Strategy FLAT/PROGRESIF (FR-6), "
                                        + "dan laporan (FR-7).")
                        .contact(new Contact()
                                .name("Hanif Arundaya Usman (250202941)")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Server lokal / Docker Compose")))
                .tags(List.of(
                        new Tag()
                                .name("Aset")
                                .description("Operasi CRUD pengelolaan aset (RUANG, LAPTOP, ALAT_LAB)"),
                        new Tag()
                                .name("Peminjaman")
                                .description("Siklus hidup pengajuan, persetujuan, serah terima, dan pengembalian"),
                        new Tag()
                                .name("Laporan")
                                .description("Laporan agregasi aset per jenis dan daftar peminjaman per periode")));
    }
}
