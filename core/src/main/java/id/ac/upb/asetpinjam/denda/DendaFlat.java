package id.ac.upb.asetpinjam.denda;

import id.ac.upb.asetpinjam.kontrak.AturanDenda;
import id.ac.upb.asetpinjam.model.Aset;

/**
 * Strategi perhitungan denda tetap per hari sesuai {@link Aset#hitungDenda(int)}.
 */
public class DendaFlat implements AturanDenda {

    @Override
    public long hitung(Aset aset, int hariTerlambat) {
        if (aset == null) {
            throw new IllegalArgumentException("Aset tidak boleh null");
        }
        return aset.hitungDenda(hariTerlambat);
    }
}
