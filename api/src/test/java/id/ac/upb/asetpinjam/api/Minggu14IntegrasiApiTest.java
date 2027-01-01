package id.ac.upb.asetpinjam.api;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import id.ac.upb.asetpinjam.config.Varian;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@Tag("week14")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class Minggu14IntegrasiApiTest {

    @Autowired
    private MockMvc mvc;

    private void buatRuang(String kode, int kapasitas) throws Exception {
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"jenis":"RUANG","kode":"%s","nama":"Ruang %s","kapasitas":%d}
                                """.formatted(kode, kode, kapasitas)))
                .andExpect(status().isCreated());
    }

    private void buatLaptop(String kode) throws Exception {
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"jenis":"LAPTOP","kode":"%s","nama":"Laptop %s","spesifikasi":"i5","nomorInventaris":"INV-%s"}
                                """.formatted(kode, kode, kode)))
                .andExpect(status().isCreated());
    }

    @Test
    void ubahAsetMemperbaruiAtributDasar() throws Exception {
        buatRuang("R-U1", 30);
        mvc.perform(put("/api/aset/R-U1").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nama":"Aula Baru","kondisi":"RUSAK_RINGAN"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nama").value("Aula Baru"))
                .andExpect(jsonPath("$.kondisi").value("RUSAK_RINGAN"));
    }

    @Test
    void alurLengkapAjukanSetujuiPinjamKembalikanDanDendaProgresif() throws Exception {
        buatLaptop("L-14");
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id":"PJ-14A",
                                  "peminjamId":"P-01",
                                  "peminjamNama":"Peminjam Contoh",
                                  "asetKode":"L-14",
                                  "mulai":"2026-11-10T08:00:00",
                                  "selesai":"2026-11-10T10:00:00"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DIAJUKAN"));

        mvc.perform(post("/api/peminjaman/PJ-14A/setujui"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DISETUJUI"));

        mvc.perform(post("/api/peminjaman/PJ-14A/pinjam"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIPINJAM"));

        mvc.perform(get("/api/aset/L-14"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIPINJAM"));

        // Terlambat 4 hari (96 jam) dengan laptop (multiplier 2x) dan aturan PROGRESIF:
        // hari 1-3: 3 * (2 * tarif), hari 4: 2 * (2 * tarif) -> total 5 * (2 * tarif)
        long tarifLaptop = 2L * Varian.aktif().dendaPerHari;
        mvc.perform(post("/api/peminjaman/PJ-14A/kembalikan").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "waktuKembali":"2026-11-14T10:00:00",
                                  "kondisiKembali":"BAIK",
                                  "aturanDenda":"PROGRESIF"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.peminjaman.status").value("DIKEMBALIKAN"))
                .andExpect(jsonPath("$.hariTerlambat").value(4))
                .andExpect(jsonPath("$.aturanDenda").value("PROGRESIF"))
                .andExpect(jsonPath("$.denda").value(5L * tarifLaptop));

        mvc.perform(get("/api/aset/L-14"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("TERSEDIA"));
    }

    @Test
    void terlambatSatuMenitDan25JamDibulatkanKeAtas() throws Exception {
        buatRuang("R-14T", 20);
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id":"PJ-T1",
                                  "peminjamId":"P-01",
                                  "peminjamNama":"Peminjam Contoh",
                                  "asetKode":"R-14T",
                                  "mulai":"2026-11-10T08:00:00",
                                  "selesai":"2026-11-10T10:00:00"
                                }
                                """))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/peminjaman/PJ-T1/setujui")).andExpect(status().isOk());
        mvc.perform(post("/api/peminjaman/PJ-T1/pinjam")).andExpect(status().isOk());
        mvc.perform(post("/api/peminjaman/PJ-T1/kembalikan").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"waktuKembali":"2026-11-10T10:01:00"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hariTerlambat").value(1))
                .andExpect(jsonPath("$.denda").value(Varian.aktif().dendaPerHari));

        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id":"PJ-T2",
                                  "peminjamId":"P-01",
                                  "peminjamNama":"Peminjam Contoh",
                                  "asetKode":"R-14T",
                                  "mulai":"2026-11-11T08:00:00",
                                  "selesai":"2026-11-11T10:00:00"
                                }
                                """))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/peminjaman/PJ-T2/setujui")).andExpect(status().isOk());
        mvc.perform(post("/api/peminjaman/PJ-T2/pinjam")).andExpect(status().isOk());
        mvc.perform(post("/api/peminjaman/PJ-T2/kembalikan").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"waktuKembali":"2026-11-12T11:00:00"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hariTerlambat").value(2))
                .andExpect(jsonPath("$.denda").value(2L * Varian.aktif().dendaPerHari));
    }

    @Test
    void bentrokDanBatasDurasiRuangDitolak() throws Exception {
        buatRuang("R-14B", 40);
        int batasJam = Varian.aktif().batasDurasiJam;
        String lebihBatas = "2026-11-10T%02d:01:00".formatted(8 + batasJam);

        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id":"PJ-OVER",
                                  "peminjamId":"P-01",
                                  "peminjamNama":"Peminjam Contoh",
                                  "asetKode":"R-14B",
                                  "mulai":"2026-11-10T08:00:00",
                                  "selesai":"%s"
                                }
                                """.formatted(lebihBatas)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.pesan").exists());

        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id":"PJ-B1",
                                  "peminjamId":"P-01",
                                  "peminjamNama":"Peminjam Contoh",
                                  "asetKode":"R-14B",
                                  "mulai":"2026-11-10T09:00:00",
                                  "selesai":"2026-11-10T11:00:00"
                                }
                                """))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id":"PJ-B2",
                                  "peminjamId":"P-02",
                                  "peminjamNama":"Budi",
                                  "asetKode":"R-14B",
                                  "mulai":"2026-11-10T10:00:00",
                                  "selesai":"2026-11-10T12:00:00"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void kuotaLaptopDitolakSaatAktifMelebihiBatas() throws Exception {
        int kuota = Varian.aktif().kuotaLaptop;
        for (int i = 1; i <= kuota + 1; i++) {
            buatLaptop("L-Q" + i);
        }
        for (int i = 1; i <= kuota; i++) {
            mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "id":"PJ-Q%d",
                                      "peminjamId":"P-Q",
                                      "peminjamNama":"Penguji Kuota",
                                      "asetKode":"L-Q%d",
                                      "mulai":"2026-11-10T08:00:00",
                                      "selesai":"2026-11-10T12:00:00"
                                    }
                                    """.formatted(i, i)))
                    .andExpect(status().isCreated());
            mvc.perform(post("/api/peminjaman/PJ-Q" + i + "/setujui")).andExpect(status().isOk());
        }
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id":"PJ-QOVER",
                                  "peminjamId":"P-Q",
                                  "peminjamNama":"Penguji Kuota",
                                  "asetKode":"L-Q%d",
                                  "mulai":"2026-11-10T08:00:00",
                                  "selesai":"2026-11-10T12:00:00"
                                }
                                """.formatted(kuota + 1)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void satuPeminjamBolehPinjamAsetSamaDuaKaliDiHariSamaDanLaporanPeriode() throws Exception {
        buatRuang("R-14S", 25);
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id":"PJ-S1",
                                  "peminjamId":"P-01",
                                  "peminjamNama":"Peminjam Contoh",
                                  "asetKode":"R-14S",
                                  "mulai":"2026-11-10T08:00:00",
                                  "selesai":"2026-11-10T10:00:00"
                                }
                                """))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id":"PJ-S2",
                                  "peminjamId":"P-01",
                                  "peminjamNama":"Peminjam Contoh",
                                  "asetKode":"R-14S",
                                  "mulai":"2026-11-10T13:00:00",
                                  "selesai":"2026-11-10T15:00:00"
                                }
                                """))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/laporan/peminjaman-per-periode")
                        .param("mulai", "2026-11-10T00:00:00")
                        .param("selesai", "2026-11-10T23:59:59"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void serahTerimaDiblokirJikaAsetRusakBeratDanDiajukanTidakBolehBatal() throws Exception {
        buatLaptop("L-RB");
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id":"PJ-RB",
                                  "peminjamId":"P-01",
                                  "peminjamNama":"Peminjam Contoh",
                                  "asetKode":"L-RB",
                                  "mulai":"2026-11-10T08:00:00",
                                  "selesai":"2026-11-10T10:00:00"
                                }
                                """))
                .andExpect(status().isCreated());

        // A-10: DIAJUKAN tidak boleh langsung DIBATALKAN
        mvc.perform(post("/api/peminjaman/PJ-RB/batalkan"))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/peminjaman/PJ-RB/setujui"))
                .andExpect(status().isOk());

        // Aset dinyatakan rusak berat sebelum serah terima
        mvc.perform(put("/api/aset/L-RB").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"kondisi":"RUSAK_BERAT","status":"RUSAK"}
                                """))
                .andExpect(status().isOk());

        // A-09: serah terima diblokir
        mvc.perform(post("/api/peminjaman/PJ-RB/pinjam"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.pesan").exists());
    }

    @Test
    void kembalikanRusakBeratMengubahStatusAsetMenjadiRusak() throws Exception {
        buatLaptop("L-K");
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id":"PJ-K",
                                  "peminjamId":"P-01",
                                  "peminjamNama":"Peminjam Contoh",
                                  "asetKode":"L-K",
                                  "mulai":"2026-11-10T08:00:00",
                                  "selesai":"2026-11-10T10:00:00"
                                }
                                """))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/peminjaman/PJ-K/setujui")).andExpect(status().isOk());
        mvc.perform(post("/api/peminjaman/PJ-K/pinjam")).andExpect(status().isOk());
        mvc.perform(post("/api/peminjaman/PJ-K/kembalikan").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"waktuKembali":"2026-11-10T09:50:00","kondisiKembali":"RUSAK_BERAT"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.denda").value(0));

        mvc.perform(get("/api/aset/L-K"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kondisi").value("RUSAK_BERAT"))
                .andExpect(jsonPath("$.status").value("RUSAK"));
    }
}
