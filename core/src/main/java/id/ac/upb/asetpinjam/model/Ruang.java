package id.ac.upb.asetpinjam.model;

/**
 * Representasi aset berupa ruangan kampus dengan pengali denda keterlambatan {@code 1x}.
 */
public class Ruang extends Aset {

    private final int kapasitas;

    /**
     * Membuat instance {@code Ruang}.
     *
     * @param kode kode unik ruang (tidak boleh kosong)
     * @param nama nama ruang (tidak boleh kosong)
     * @param kapasitas kapasitas orang pada ruang (harus &gt; 0)
     * @throws IllegalArgumentException jika kode/nama kosong atau kapasitas &le; 0
     */
    public Ruang(String kode, String nama, int kapasitas) {
        super(kode, nama);
        if (kapasitas <= 0) {
            throw new IllegalArgumentException("Kapasitas harus lebih dari 0");
        }
        this.kapasitas = kapasitas;
    }

    public int getKapasitas() {
        return kapasitas;
    }

    @Override
    public JenisAset getJenis() {
        return JenisAset.RUANG;
    }

    @Override
    public long hitungDenda(int hariTerlambat) {
        return dendaDasar(hariTerlambat);
    }
}
