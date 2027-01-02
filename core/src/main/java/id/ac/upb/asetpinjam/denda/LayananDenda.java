package id.ac.upb.asetpinjam.denda;

import id.ac.upb.asetpinjam.kontrak.AturanDenda;
import id.ac.upb.asetpinjam.model.Aset;

/**
 * Konteks pola Strategy untuk perhitungan denda keterlambatan.
 *
 * <p>Strategi {@link AturanDenda} disuntikkan melalui konstruktor sehingga rumus denda
 * (mis. {@link DendaFlat} atau {@link DendaProgresif}) dapat diganti tanpa mengubah kelas ini.
 */
public class LayananDenda {

    private final AturanDenda aturan;

    /**
     * Membuat layanan denda dengan strategi perhitungan tertentu.
     *
     * @param aturan strategi denda (tidak boleh {@code null})
     * @throws IllegalArgumentException jika {@code aturan} bernilai {@code null}
     */
    public LayananDenda(AturanDenda aturan) {
        if (aturan == null) {
            throw new IllegalArgumentException("Aturan denda tidak boleh null");
        }
        this.aturan = aturan;
    }

    /**
     * Menghitung nominal denda menggunakan strategi yang disuntikkan.
     *
     * @param aset aset yang terlambat dikembalikan
     * @param hariTerlambat jumlah hari keterlambatan (&ge; 0)
     * @return total denda dalam rupiah
     */
    public long hitung(Aset aset, int hariTerlambat) {
        return aturan.hitung(aset, hariTerlambat);
    }
}
