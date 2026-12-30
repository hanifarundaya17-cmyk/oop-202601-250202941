package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Keputusan A-04 (docs/asumsi.md):
 * - Status DIAJUKAN tidak dihitung dalam kuota laptop (hanya DISETUJUI dan DIPINJAM).
 * - Status DITOLAK dan DIBATALKAN tidak lagi menempati jadwal sehingga slot waktu bisa diajukan ulang.
 */
@Tag("week9")
class AturanStatusJadwalTest {

    @Test
    void diajukanTidakDihitungDalamKuotaLaptop() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam budi = TestSupport.peminjam("P-BUDI");
        for (int i = 1; i <= kuota; i++) {
            jadwal.ajukan(pinjam("d" + i, budi, TestSupport.laptop("L-" + i), 8, 9));
        }
        Peminjaman tambahan = pinjam("d-extra", budi, TestSupport.laptop("L-EXTRA"), 8, 9);
        assertThatCode(() -> jadwal.ajukan(tambahan)).doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(kuota + 1);
    }

    @Test
    void ditolakDanDibatalkanTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);

        Peminjaman ditolak = pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11);
        ditolak.ubahStatus(StatusPeminjaman.DITOLAK);
        jadwal.tambah(ditolak);

        Peminjaman dibatalkan = pinjam("2", TestSupport.peminjam("P2"), TestSupport.ruang("R-2"), 9, 11);
        dibatalkan.ubahStatus(StatusPeminjaman.DISETUJUI);
        dibatalkan.ubahStatus(StatusPeminjaman.DIBATALKAN);
        jadwal.tambah(dibatalkan);

        assertThat(jadwal.bentrok(pinjam("3", TestSupport.peminjam("P3"), TestSupport.ruang("R-1"), 9, 11))).isFalse();
        assertThat(jadwal.bentrok(pinjam("4", TestSupport.peminjam("P3"), TestSupport.ruang("R-2"), 9, 11))).isFalse();
        assertThatCode(() -> jadwal.ajukan(pinjam("5", TestSupport.peminjam("P3"), TestSupport.ruang("R-1"), 9, 11)))
                .doesNotThrowAnyException();
    }
}
