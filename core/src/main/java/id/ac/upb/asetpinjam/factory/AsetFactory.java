package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

/**
 * Factory terpusat (pola Factory) untuk membuat instance turunan {@link Aset}
 * berdasarkan {@link JenisAset} beserta validasi urutan atribut khususnya.
 */
public final class AsetFactory {

    private AsetFactory() {
    }

    /**
     * Membuat objek {@link Aset} sesuai jenis yang diberikan.
     *
     * <p>Urutan {@code atribut} yang diharapkan:
     * <ul>
     *   <li>{@code RUANG}: {@code [kapasitas]}</li>
     *   <li>{@code LAPTOP}: {@code [spesifikasi, nomorInventaris]}</li>
     *   <li>{@code ALAT_LAB}: {@code [laboratorium, tingkatRisiko]} (nama enum {@link TingkatRisiko})</li>
     * </ul>
     *
     * @param jenis jenis aset yang akan dibuat
     * @param kode kode unik aset
     * @param nama nama deskriptif aset
     * @param atribut atribut khusus sesuai jenis aset
     * @return instance {@link Ruang}, {@link Laptop}, atau {@link AlatLab}
     * @throws IllegalArgumentException jika jenis/atribut null, jumlah atribut salah, atau format nilai tidak valid
     */
    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis aset tidak boleh null");
        }
        if (atribut == null) {
            throw new IllegalArgumentException("Atribut aset tidak boleh null");
        }
        return switch (jenis) {
            case RUANG -> buatRuang(kode, nama, atribut);
            case LAPTOP -> buatLaptop(kode, nama, atribut);
            case ALAT_LAB -> buatAlatLab(kode, nama, atribut);
        };
    }

    private static Ruang buatRuang(String kode, String nama, String[] atribut) {
        if (atribut.length != 1) {
            throw new IllegalArgumentException("RUANG membutuhkan tepat 1 atribut: [kapasitas]");
        }
        if (atribut[0] == null) {
            throw new IllegalArgumentException("Kapasitas ruang tidak boleh null");
        }
        int kapasitas;
        try {
            kapasitas = Integer.parseInt(atribut[0].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Kapasitas ruang tidak valid: " + atribut[0], e);
        }
        return new Ruang(kode, nama, kapasitas);
    }

    private static Laptop buatLaptop(String kode, String nama, String[] atribut) {
        if (atribut.length != 2) {
            throw new IllegalArgumentException(
                    "LAPTOP membutuhkan tepat 2 atribut: [spesifikasi, nomorInventaris]");
        }
        return new Laptop(kode, nama, atribut[0], atribut[1]);
    }

    private static AlatLab buatAlatLab(String kode, String nama, String[] atribut) {
        if (atribut.length != 2) {
            throw new IllegalArgumentException(
                    "ALAT_LAB membutuhkan tepat 2 atribut: [laboratorium, tingkatRisiko]");
        }
        if (atribut[1] == null) {
            throw new IllegalArgumentException("Tingkat risiko tidak boleh null");
        }
        TingkatRisiko risiko;
        try {
            risiko = TingkatRisiko.valueOf(atribut[1].trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Tingkat risiko tidak valid: " + atribut[1], e);
        }
        return new AlatLab(kode, nama, atribut[0], risiko);
    }
}
