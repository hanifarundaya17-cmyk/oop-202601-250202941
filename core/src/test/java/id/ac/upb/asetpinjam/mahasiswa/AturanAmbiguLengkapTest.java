package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tes buatan sendiri untuk melengkapi cakupan seluruh aturan ambigu A-01 s.d. A-10 (docs/asumsi.md).
 */
@Tag("week14")
class AturanAmbiguLengkapTest {

    @Test
    void dendaHariBulatSetelahPembulatanA06() {
        Aset ruang = TestSupport.ruang("R-A06");
        long tarifHarian = Varian.aktif().dendaPerHari;

        assertThat(new DendaFlat().hitung(ruang, 1)).isEqualTo(tarifHarian);
        assertThat(new DendaFlat().hitung(ruang, 2)).isEqualTo(2L * tarifHarian);
        assertThat(new DendaProgresif().hitung(ruang, 1)).isEqualTo(tarifHarian);
        assertThat(new DendaProgresif().hitung(ruang, 2)).isEqualTo(2L * tarifHarian);
    }

    @Test
    void satuPeminjamBolehPinjamAsetSamaDuaKaliAsalTidakBentrok() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjam ani = TestSupport.peminjam("P-ANI");
        Aset ruang = TestSupport.ruang("R-A07");

        Peminjaman pagi = pinjam("p1", ani, ruang, 8, 10);
        Peminjaman sore = pinjam("p2", ani, ruang, 13, 15);

        assertThatCode(() -> {
            jadwal.ajukan(pagi);
            jadwal.ajukan(sore);
        }).doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }

    @Test
    void asetRusakBeratSetelahPengembalianTidakBisaDipinjamA08() {
        Aset laptop = TestSupport.laptop("L-A08");
        laptop.setKondisi(Kondisi.RUSAK_BERAT);
        laptop.setStatus(StatusAset.RUSAK);

        assertThat(laptop.bisaDipinjam()).isFalse();
    }

    @Test
    void asetRusakBeratDiblokirSaatSerahTerimaA09() {
        Aset alat = new AlatLab("T-A09", "Osiloskop", "Lab Elektro", TingkatRisiko.SEDANG);
        Peminjaman peminjaman = pinjam("p-a09", TestSupport.peminjam("P-1"), alat, 9, 11);
        peminjaman.ubahStatus(StatusPeminjaman.DISETUJUI);

        alat.setKondisi(Kondisi.RUSAK_BERAT);
        assertThat(alat.bisaDipinjam()).isFalse();

        // Tetap bisa dibatalkan setelah aset rusak berat
        peminjaman.ubahStatus(StatusPeminjaman.DIBATALKAN);
        assertThat(peminjaman.getStatus()).isEqualTo(StatusPeminjaman.DIBATALKAN);
    }

    @Test
    void diajukanTidakBolehLangsungDibatalkanA10() {
        Peminjaman peminjaman = pinjam("p-a10", TestSupport.peminjam("P-1"), TestSupport.ruang("R-A10"), 9, 11);
        assertThat(peminjaman.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);

        assertThatThrownBy(() -> peminjaman.ubahStatus(StatusPeminjaman.DIBATALKAN))
                .isInstanceOf(StatusTidakSahException.class);
        assertThat(peminjaman.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);

        // Hanya setelah DISETUJUI baru boleh DIBATALKAN
        peminjaman.ubahStatus(StatusPeminjaman.DISETUJUI);
        peminjaman.ubahStatus(StatusPeminjaman.DIBATALKAN);
        assertThat(peminjaman.getStatus()).isEqualTo(StatusPeminjaman.DIBATALKAN);
    }
}
