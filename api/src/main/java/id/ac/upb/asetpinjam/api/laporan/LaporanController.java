package id.ac.upb.asetpinjam.api.laporan;

import id.ac.upb.asetpinjam.api.aset.AsetService;
import id.ac.upb.asetpinjam.api.error.KesalahanApi;
import id.ac.upb.asetpinjam.api.peminjaman.PeminjamanResponse;
import id.ac.upb.asetpinjam.api.peminjaman.PeminjamanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller REST untuk laporan agregasi aset dan peminjaman ({@code /api/laporan}, FR-7).
 *
 * <p>Seluruh perhitungan dan pengambilan data didelegasikan ke {@link AsetService} dan
 * {@link PeminjamanService} agar batas lapisan arsitektur tetap konsisten.
 */
@RestController
@RequestMapping("/api/laporan")
@Tag(name = "Laporan")
public class LaporanController {

    private final AsetService asetService;
    private final PeminjamanService peminjamanService;

    /**
     * Membuat {@code LaporanController} dengan layanan aset dan layanan peminjaman.
     *
     * @param asetService layanan pengelolaan dan agregasi aset
     * @param peminjamanService layanan siklus hidup dan laporan peminjaman
     */
    public LaporanController(AsetService asetService, PeminjamanService peminjamanService) {
        this.asetService = asetService;
        this.peminjamanService = peminjamanService;
    }

    /**
     * Menghitung jumlah aset yang dikelompokkan per jenis (mis. {@code {"RUANG":2,"LAPTOP":1}}).
     *
     * @return peta nama jenis aset ke jumlahnya
     */
    @GetMapping("/aset-per-jenis")
    @Operation(
            summary = "Jumlah aset per jenis",
            description = "Mengelompokkan seluruh aset berdasarkan jenisnya menggunakan Stream Collectors.groupingBy.")
    @ApiResponse(responseCode = "200", description = "Rekap jumlah aset per jenis")
    public Map<String, Long> asetPerJenis() {
        return asetService.jumlahPerJenis();
    }

    /**
     * Mengambil daftar peminjaman yang rentang waktunya beririsan dengan periode yang diminta (FR-7).
     *
     * @param mulai awal rentang waktu laporan (ISO-8601)
     * @param selesai akhir rentang waktu laporan (ISO-8601), harus setelah {@code mulai}
     * @return daftar peminjaman dalam periode tersebut
     */
    @GetMapping("/peminjaman-per-periode")
    @Operation(
            summary = "Daftar peminjaman per periode",
            description = "Mengembalikan peminjaman yang rentang [mulai, selesai) beririsan dengan periode laporan.")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "Daftar peminjaman pada periode tersebut",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = PeminjamanResponse.class)))),
        @ApiResponse(
                responseCode = "400",
                description = "Parameter mulai/selesai tidak valid",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class)))
    })
    public List<PeminjamanResponse> peminjamanPerPeriode(
            @Parameter(description = "Waktu mulai periode (ISO-8601)", example = "2026-11-01T00:00:00")
                    @RequestParam
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                    LocalDateTime mulai,
            @Parameter(description = "Waktu selesai periode (ISO-8601)", example = "2026-11-30T23:59:59")
                    @RequestParam
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                    LocalDateTime selesai) {
        return peminjamanService.laporanPeriode(mulai, selesai);
    }
}
