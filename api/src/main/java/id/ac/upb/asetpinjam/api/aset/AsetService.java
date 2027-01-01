package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Minggu 12: logika aplikasi di antara controller dan repository.
 * Gunakan AsetFactory dari modul core untuk membuat objek aset (jangan membuat sendiri per jenis di sini).
 */
@Service
public class AsetService {

    private final AsetRepository repository;

    public AsetService(AsetRepository repository) {
        this.repository = repository;
    }

    /**
     * Minggu 12: buat aset dari permintaan lalu simpan.
     * Minggu 13: kode yang sudah ada melempar AsetSudahAdaException.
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

    /** Minggu 12: tidak ketemu melempar AsetTidakDitemukanException. */
    public AsetResponse cari(String kode) {
        Aset aset = repository.cariByKode(kode)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
        return AsetResponse.dari(aset);
    }

    /** Minggu 12. */
    public List<AsetResponse> semua() {
        return repository.semua().stream()
                .map(AsetResponse::dari)
                .toList();
    }

    /** Minggu 12: tidak ketemu melempar AsetTidakDitemukanException. */
    public void hapus(String kode) {
        if (!repository.hapus(kode)) {
            throw new AsetTidakDitemukanException(kode);
        }
    }

    /** Minggu 14 (FR-1): perbarui atribut dasar aset (nama, status, kondisi). */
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
