package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * Layanan aplikasi untuk pengelolaan data aset di antara lapisan controller dan repository.
 *
 * <p>Pembuatan instance aset baru selalu melalui {@link AsetFactory} pada modul {@code core}
 * agar aturan konstruksi dan validasi per jenis aset tetap terpusat.
 */
@Service
public class AsetService {

    private final AsetRepository repository;

    /**
     * Membuat {@code AsetService} dengan repository aset yang disuntikkan.
     *
     * @param repository kontrak penyimpanan aset (in-memory atau JDBC)
     */
    public AsetService(AsetRepository repository) {
        this.repository = repository;
    }

    /**
     * Membuat aset baru berdasarkan permintaan dan menyimpannya ke repository.
     *
     * @param permintaan data aset yang akan dibuat
     * @return representasi respons aset yang berhasil disimpan
     * @throws IllegalArgumentException jika permintaan null, jenis null, atau atribut domain tidak valid
     * @throws AsetSudahAdaException jika kode aset sudah terdaftar
     */
    public AsetResponse buat(AsetRequest permintaan) {
        if (permintaan == null) {
            throw new IllegalArgumentException("Permintaan aset tidak boleh null");
        }
        String[] atribut = petakanAtribut(permintaan);
        Aset aset = AsetFactory.buat(permintaan.jenis(), permintaan.kode(), permintaan.nama(), atribut);
        if (repository.cariByKode(aset.getKode()).isPresent()) {
            throw new AsetSudahAdaException(aset.getKode());
        }
        repository.simpan(aset);
        return AsetResponse.dari(aset);
    }

    /**
     * Mencari satu aset berdasarkan kode uniknya.
     *
     * @param kode kode aset yang dicari
     * @return representasi respons aset yang ditemukan
     * @throws AsetTidakDitemukanException jika aset dengan kode tersebut tidak ada
     */
    public AsetResponse cari(String kode) {
        Aset aset = repository.cariByKode(kode)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
        return AsetResponse.dari(aset);
    }

    /**
     * Mengambil seluruh daftar aset yang tersimpan.
     *
     * @return daftar representasi respons aset
     */
    public List<AsetResponse> semua() {
        return repository.semua().stream()
                .map(AsetResponse::dari)
                .toList();
    }

    /**
     * Menghitung jumlah aset yang dikelompokkan berdasarkan nama jenis aset.
     *
     * @return peta dari nama jenis aset (mis. {@code RUANG}, {@code LAPTOP}) ke jumlah aset
     */
    public Map<String, Long> jumlahPerJenis() {
        return repository.semua().stream()
                .collect(Collectors.groupingBy(aset -> aset.getJenis().name(), Collectors.counting()));
    }

    /**
     * Menghapus aset berdasarkan kode uniknya.
     *
     * @param kode kode aset yang akan dihapus
     * @throws AsetTidakDitemukanException jika aset dengan kode tersebut tidak ditemukan
     */
    public void hapus(String kode) {
        if (!repository.hapus(kode)) {
            throw new AsetTidakDitemukanException(kode);
        }
    }

    /**
     * Memperbarui atribut dasar aset yang bersifat opsional (nama, status, kondisi) sesuai FR-1.
     *
     * @param kode kode aset yang akan diperbarui
     * @param permintaan nilai atribut baru; field bernilai {@code null} tidak diubah
     * @return representasi respons aset setelah diperbarui
     * @throws IllegalArgumentException jika permintaan bernilai {@code null} atau nilai baru melanggar validasi domain
     * @throws AsetTidakDitemukanException jika aset dengan kode tersebut tidak ditemukan
     */
    public AsetResponse ubah(String kode, AsetUbahRequest permintaan) {
        if (permintaan == null) {
            throw new IllegalArgumentException("Permintaan perubahan aset tidak boleh null");
        }
        Aset aset = repository.cariByKode(kode)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
        if (permintaan.nama() != null) {
            aset.setNama(permintaan.nama());
        }
        if (permintaan.status() != null) {
            aset.setStatus(permintaan.status());
        }
        if (permintaan.kondisi() != null) {
            aset.setKondisi(permintaan.kondisi());
        }
        if (repository instanceof JdbcAsetRepository jdbc) {
            jdbc.perbarui(aset);
        } else {
            repository.simpan(aset);
        }
        return AsetResponse.dari(aset);
    }

    private String[] petakanAtribut(AsetRequest permintaan) {
        if (permintaan.jenis() == null) {
            throw new IllegalArgumentException("Jenis aset tidak boleh null");
        }
        return switch (permintaan.jenis()) {
            case RUANG -> new String[] {
                permintaan.kapasitas() == null ? null : String.valueOf(permintaan.kapasitas())
            };
            case LAPTOP -> new String[] {
                permintaan.spesifikasi(),
                permintaan.nomorInventaris()
            };
            case ALAT_LAB -> new String[] {
                permintaan.laboratorium(),
                permintaan.tingkatRisiko()
            };
        };
    }
}
