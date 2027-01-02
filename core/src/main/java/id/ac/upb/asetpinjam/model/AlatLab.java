package id.ac.upb.asetpinjam.model;

/**
 * Representasi aset berupa alat laboratorium dengan pengali denda keterlambatan {@code 4x}.
 */
public class AlatLab extends Aset {

    private final String laboratorium;
    private final TingkatRisiko tingkatRisiko;

    /**
     * Membuat instance {@code AlatLab}.
     *
     * @param kode kode unik alat laboratorium (tidak boleh kosong)
     * @param nama nama alat laboratorium (tidak boleh kosong)
     * @param laboratorium nama laboratorium pemilik alat (tidak boleh kosong)
     * @param tingkatRisiko tingkat risiko penggunaan alat (tidak boleh {@code null})
     * @throws IllegalArgumentException jika parameter teks kosong atau {@code tingkatRisiko} null
     */
    public AlatLab(String kode, String nama, String laboratorium, TingkatRisiko tingkatRisiko) {
        super(kode, nama);
        if (laboratorium == null || laboratorium.isBlank()) {
            throw new IllegalArgumentException("Laboratorium tidak boleh kosong");
        }
        if (tingkatRisiko == null) {
            throw new IllegalArgumentException("Tingkat risiko tidak boleh null");
        }
        this.laboratorium = laboratorium;
        this.tingkatRisiko = tingkatRisiko;
    }

    public String getLaboratorium() {
        return laboratorium;
    }

    public TingkatRisiko getTingkatRisiko() {
        return tingkatRisiko;
    }

    @Override
    public JenisAset getJenis() {
        return JenisAset.ALAT_LAB;
    }

    @Override
    public long hitungDenda(int hariTerlambat) {
        return dendaDasar(hariTerlambat) * 4L;
    }
}
