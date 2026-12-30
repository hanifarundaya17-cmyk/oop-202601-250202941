package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Keputusan A-01 (docs/asumsi.md): interval waktu peminjaman bersifat setengah terbuka [mulai, selesai),
 * sehingga peminjaman 09:00-11:00 dan 11:00-13:00 pada aset yang sama TIDAK bentrok.
 */
@Tag("week7")
class BatasBentrokTest {

    @Test
    void selesaiSamaDenganMulaiTidakBentrok() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        jadwal.tambah(pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11));

        Peminjaman sesudahnya = pinjam("2", TestSupport.peminjam("P2"), TestSupport.ruang("R-1"), 11, 13);
        Peminjaman sebelumnya = pinjam("3", TestSupport.peminjam("P2"), TestSupport.ruang("R-1"), 7, 9);

        assertThat(jadwal.bentrok(sesudahnya)).isFalse();
        assertThat(jadwal.bentrok(sebelumnya)).isFalse();
    }
}
