package id.ac.upb.asetpinjam.model;

/**
 * Representasi aset berupa laptop kampus dengan pengali denda keterlambatan {@code 2x}.
 */
public class Laptop extends Aset {

    private final String spesifikasi;
    private final String nomorInventaris;

    /**
     * Membuat instance {@code Laptop}.
     *
     * @param kode kode unik laptop (tidak boleh kosong)
     * @param nama nama/label laptop (tidak boleh kosong)
     * @param spesifikasi spesifikasi perangkat keras (tidak boleh kosong)
     * @param nomorInventaris nomor inventaris kampus (tidak boleh kosong)
     * @throws IllegalArgumentException jika salah satu parameter bernilai null atau kosong
     */
    public Laptop(String kode, String nama, String spesifikasi, String nomorInventaris) {
        super(kode, nama);
        if (spesifikasi == null || spesifikasi.isBlank()) {
            throw new IllegalArgumentException("Spesifikasi tidak boleh kosong");
        }
        if (nomorInventaris == null || nomorInventaris.isBlank()) {
            throw new IllegalArgumentException("Nomor inventaris tidak boleh kosong");
        }
        this.spesifikasi = spesifikasi;
        this.nomorInventaris = nomorInventaris;
    }

    public String getSpesifikasi() {
        return spesifikasi;
    }

    public String getNomorInventaris() {
        return nomorInventaris;
    }

    @Override
    public JenisAset getJenis() {
        return JenisAset.LAPTOP;
    }

    @Override
    public long hitungDenda(int hariTerlambat) {
        return dendaDasar(hariTerlambat) * 2L;
    }
}
