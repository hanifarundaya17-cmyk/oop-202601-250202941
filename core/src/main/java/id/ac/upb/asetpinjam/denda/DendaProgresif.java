package id.ac.upb.asetpinjam.denda;

import id.ac.upb.asetpinjam.kontrak.AturanDenda;
import id.ac.upb.asetpinjam.model.Aset;

/**
 * Strategi perhitungan denda progresif yang meningkat bertahap sesuai lama keterlambatan
 * (asumsi {@code A-03}):
 * <ul>
 *   <li>Hari ke-1 s.d. ke-3: {@code 1x} tarif harian aset</li>
 *   <li>Hari ke-4 s.d. ke-7: {@code 2x} tarif harian aset</li>
 *   <li>Hari ke-8 dan seterusnya: {@code 3x} tarif harian aset</li>
 * </ul>
 */
public class DendaProgresif implements AturanDenda {

    @Override
    public long hitung(Aset aset, int hariTerlambat) {
        if (aset == null) {
            throw new IllegalArgumentException("Aset tidak boleh null");
        }
        if (hariTerlambat < 0) {
            throw new IllegalArgumentException("Hari terlambat tidak boleh negatif");
        }
        if (hariTerlambat == 0) {
            return 0;
        }
        long tarifHarian = aset.hitungDenda(1);
        int tahap1 = Math.min(hariTerlambat, 3);
        int tahap2 = Math.min(Math.max(hariTerlambat - 3, 0), 4);
        int tahap3 = Math.max(hariTerlambat - 7, 0);
        return tarifHarian * (tahap1 + 2L * tahap2 + 3L * tahap3);
    }
}
