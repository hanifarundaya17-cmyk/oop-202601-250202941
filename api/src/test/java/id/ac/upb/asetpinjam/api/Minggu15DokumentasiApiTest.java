package id.ac.upb.asetpinjam.api;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@Tag("week15")
@SpringBootTest
@AutoConfigureMockMvc
class Minggu15DokumentasiApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void spesifikasiOpenApiMemuatMetadataDanSemuaKelompokEndpoint() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Aset-Pinjam REST API"))
                .andExpect(jsonPath("$.info.version").value("0.1.0"))
                .andExpect(content().string(containsString("/api/aset")))
                .andExpect(content().string(containsString("/api/peminjaman")))
                .andExpect(content().string(containsString("/api/peminjaman/{id}/kembalikan")))
                .andExpect(content().string(containsString("/api/laporan/aset-per-jenis")))
                .andExpect(content().string(containsString("/api/laporan/peminjaman-per-periode")))
                .andExpect(content().string(containsString("\"Aset\"")))
                .andExpect(content().string(containsString("\"Peminjaman\"")))
                .andExpect(content().string(containsString("\"Laporan\"")));
    }
}
