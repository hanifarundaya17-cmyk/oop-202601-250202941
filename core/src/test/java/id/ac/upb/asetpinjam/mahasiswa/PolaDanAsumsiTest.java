package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.katalog.KatalogAset;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tes tambahan buatan sendiri untuk minggu 10: memverifikasi pola Strategy, Factory,
 * konsistensi jadwal/katalog, dan asumsi A-02 serta A-03 di docs/asumsi.md.
 */
@Tag("week10")
class PolaDanAsumsiTest {

    @Test
    void dendaProgresifSesuaiRumusBertingkatA03() {
        Aset laptop = TestSupport.laptop("L-01");
        long tarifHarian = laptop.hitungDenda(1);
        DendaProgresif progresif = new DendaProgresif();

        assertThat(progresif.hitung(laptop, 0)).isZero();
        assertThat(progresif.hitung(laptop, 3)).isEqualTo(3L * tarifHarian);
        assertThat(progresif.hitung(laptop, 5)).isEqualTo(7L * tarifHarian);
        assertThat(progresif.hitung(laptop, 7)).isEqualTo(11L * tarifHarian);
        assertThat(progresif.hitung(laptop, 10)).isEqualTo(20L * tarifHarian);
        assertThat(progresif.hitung(laptop, 30)).isEqualTo(80L * tarifHarian);
    }

    @Test
    void dendaMenolakAsetNullDanHariNegatif() {
        Aset ruang = TestSupport.ruang("R-01");
        assertThatThrownBy(() -> new DendaFlat().hitung(null, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new DendaProgresif().hitung(null, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new DendaProgresif().hitung(ruang, -2)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void layananDendaMendukungPenggantianStrategi() {
        Aset ruang = TestSupport.ruang("R-01");
        LayananDenda flat = new LayananDenda(new DendaFlat());
        LayananDenda progresif = new LayananDenda(new DendaProgresif());
        LayananDenda khusus = new LayananDenda((a, hari) -> hari * 1000L);

        assertThat(flat.hitung(ruang, 10)).isEqualTo(ruang.hitungDenda(10));
        assertThat(progresif.hitung(ruang, 10)).isEqualTo(20L * ruang.hitungDenda(1));
        assertThat(khusus.hitung(ruang, 10)).isEqualTo(10_000L);
    }

    @Test
    void factoryMenolakAtributBerlebihNullDanNilaiTidakSah() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "40", "extra"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "0"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", new String[] {null}))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i5", "INV-1", "extra"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab", null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", (String[]) null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenyimpanKodeDanNamaApaAdanyaSesuaiA02() {
        Aset a = AsetFactory.buat(JenisAset.RUANG, "  r-01 ", " Aula Utama ", "50");
        assertThat(a.getKode()).isEqualTo("  r-01 ");
        assertThat(a.getNama()).isEqualTo(" Aula Utama ");
    }

    @Test
    void katalogCariTidakPekaHurufDanMemfilterJenis() {
        KatalogAset katalog = new KatalogAset();
        katalog.tambah(AsetFactory.buat(JenisAset.RUANG, "R-1", "Ruang LAB A", "30"));
        katalog.tambah(AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop lab", "i5", "INV-1"));
        katalog.tambah(AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Osiloskop", "Lab Elektro", "SEDANG"));

        assertThat(katalog.cari("LaB")).extracting(Aset::getKode).containsExactlyInAnyOrder("R-1", "L-1");
        assertThat(katalog.cari("LAB", JenisAset.LAPTOP)).extracting(Aset::getKode).containsExactly("L-1");
    }

    @Test
    void semuaUrutMulaiStabilDanTidakMengubahJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjam p = TestSupport.peminjam("P1");
        jadwal.tambah(pinjam("b", p, TestSupport.ruang("R-2"), 9, 10));
        jadwal.tambah(pinjam("a", p, TestSupport.ruang("R-1"), 9, 10));
        jadwal.tambah(pinjam("c", p, TestSupport.ruang("R-3"), 8, 9));

        var terurut = jadwal.semuaUrutMulai();
        assertThat(terurut).extracting(Peminjaman::getId).containsExactly("c", "a", "b");

        terurut.clear();
        assertThat(jadwal.semuaUrutMulai()).hasSize(3);
    }

    @Test
    void ajukanGagalKarenaKuotaTidakMengubahJadwal() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam budi = TestSupport.peminjam("P-BUDI");
        for (int i = 1; i <= kuota; i++) {
            Peminjaman aktif = pinjam("k" + i, budi, TestSupport.laptop("L-" + i), 8, 9);
            aktif.ubahStatus(StatusPeminjaman.DISETUJUI);
            jadwal.tambah(aktif);
        }

        Peminjaman melebihi = pinjam("over", budi, TestSupport.laptop("L-OVER"), 10, 11);
        assertThatThrownBy(() -> jadwal.ajukan(melebihi)).isInstanceOf(KuotaHabisException.class);
        assertThat(jadwal.semuaUrutMulai()).hasSize(kuota);
    }
}
