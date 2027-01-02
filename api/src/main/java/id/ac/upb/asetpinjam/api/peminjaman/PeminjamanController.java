package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.api.error.KesalahanApi;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller REST untuk siklus hidup peminjaman aset ({@code /api/peminjaman}, FR-2 s.d. FR-6).
 *
 * <p>Kelas ini hanya mendelegasikan seluruh operasi ke {@link PeminjamanService}
 * tanpa memuat query SQL ataupun logika aturan bisnis.
 */
@RestController
@RequestMapping("/api/peminjaman")
@Tag(name = "Peminjaman")
public class PeminjamanController {

    private final PeminjamanService service;

    /**
     * Membuat {@code PeminjamanController} dengan layanan peminjaman yang disuntikkan.
     *
     * @param service layanan aplikasi siklus hidup peminjaman
     */
    public PeminjamanController(PeminjamanService service) {
        this.service = service;
    }

    /**
     * Mengajukan peminjaman aset baru dengan validasi kelayakan, durasi, bentrok, dan kuota.
     *
     * @param permintaan data pengajuan peminjaman
     * @return respons {@code 201 Created} berisi data peminjaman baru
     */
    @PostMapping
    @Operation(
            summary = "Ajukan peminjaman baru",
            description = "Memvalidasi kelayakan aset, batas durasi ruang, bentrok jadwal [mulai, selesai), dan kuota laptop.")
    @ApiResponses({
        @ApiResponse(
                responseCode = "201",
                description = "Peminjaman berhasil diajukan",
                content = @Content(schema = @Schema(implementation = PeminjamanResponse.class))),
        @ApiResponse(
                responseCode = "400",
                description = "Validasi masukan, durasi ruang, atau kelayakan aset gagal",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class))),
        @ApiResponse(
                responseCode = "404",
                description = "Aset tidak ditemukan",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class))),
        @ApiResponse(
                responseCode = "409",
                description = "Jadwal bentrok atau kuota laptop habis",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class)))
    })
    public ResponseEntity<PeminjamanResponse> ajukan(@Valid @RequestBody AjukanPeminjamanRequest permintaan) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.ajukan(permintaan));
    }

    /**
     * Mengambil seluruh daftar peminjaman yang tersimpan.
     *
     * @return daftar {@link PeminjamanResponse}
     */
    @GetMapping
    @Operation(summary = "Daftar semua peminjaman", description = "Mengembalikan peminjaman terurut menurut waktu mulai dan id.")
    @ApiResponse(
            responseCode = "200",
            description = "Daftar peminjaman berhasil diambil",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = PeminjamanResponse.class))))
    public List<PeminjamanResponse> semua() {
        return service.semua();
    }

    /**
     * Mencari satu peminjaman berdasarkan id.
     *
     * @param id pengenal unik peminjaman
     * @return data peminjaman yang ditemukan
     */
    @GetMapping("/{id}")
    @Operation(summary = "Cari peminjaman berdasarkan id")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "Peminjaman ditemukan",
                content = @Content(schema = @Schema(implementation = PeminjamanResponse.class))),
        @ApiResponse(
                responseCode = "404",
                description = "Peminjaman tidak ditemukan",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class)))
    })
    public PeminjamanResponse cari(
            @Parameter(description = "ID peminjaman", example = "PJ-1001") @PathVariable String id) {
        return service.cari(id);
    }

    /**
     * Menyetujui pengajuan peminjaman ({@code DIAJUKAN -> DISETUJUI}).
     *
     * @param id pengenal unik peminjaman
     * @return data peminjaman setelah disetujui
     */
    @PostMapping("/{id}/setujui")
    @Operation(summary = "Setujui pengajuan peminjaman", description = "Transisi DIAJUKAN -> DISETUJUI bila aset layak pinjam.")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "Peminjaman disetujui",
                content = @Content(schema = @Schema(implementation = PeminjamanResponse.class))),
        @ApiResponse(
                responseCode = "404",
                description = "Peminjaman tidak ditemukan",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class))),
        @ApiResponse(
                responseCode = "409",
                description = "Transisi status tidak sah",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class)))
    })
    public PeminjamanResponse setujui(
            @Parameter(description = "ID peminjaman", example = "PJ-1001") @PathVariable String id) {
        return service.setujui(id);
    }

    /**
     * Menolak pengajuan peminjaman ({@code DIAJUKAN -> DITOLAK}).
     *
     * @param id pengenal unik peminjaman
     * @return data peminjaman setelah ditolak
     */
    @PostMapping("/{id}/tolak")
    @Operation(summary = "Tolak pengajuan peminjaman", description = "Transisi DIAJUKAN -> DITOLAK.")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "Peminjaman ditolak",
                content = @Content(schema = @Schema(implementation = PeminjamanResponse.class))),
        @ApiResponse(
                responseCode = "404",
                description = "Peminjaman tidak ditemukan",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class))),
        @ApiResponse(
                responseCode = "409",
                description = "Transisi status tidak sah",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class)))
    })
    public PeminjamanResponse tolak(
            @Parameter(description = "ID peminjaman", example = "PJ-1001") @PathVariable String id) {
        return service.tolak(id);
    }

    /**
     * Membatalkan peminjaman yang sudah disetujui ({@code DISETUJUI -> DIBATALKAN}).
     *
     * @param id pengenal unik peminjaman
     * @return data peminjaman setelah dibatalkan
     */
    @PostMapping("/{id}/batalkan")
    @Operation(
            summary = "Batalkan peminjaman",
            description = "Transisi DISETUJUI -> DIBATALKAN. Sesuai asumsi A-10, DIAJUKAN tidak dapat langsung dibatalkan.")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "Peminjaman dibatalkan",
                content = @Content(schema = @Schema(implementation = PeminjamanResponse.class))),
        @ApiResponse(
                responseCode = "404",
                description = "Peminjaman tidak ditemukan",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class))),
        @ApiResponse(
                responseCode = "409",
                description = "Transisi status tidak sah",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class)))
    })
    public PeminjamanResponse batalkan(
            @Parameter(description = "ID peminjaman", example = "PJ-1001") @PathVariable String id) {
        return service.batalkan(id);
    }

    /**
     * Mencatat serah terima aset kepada peminjam ({@code DISETUJUI -> DIPINJAM}).
     *
     * @param id pengenal unik peminjaman
     * @return data peminjaman setelah serah terima
     */
    @PostMapping("/{id}/pinjam")
    @Operation(
            summary = "Serah terima aset (pinjam)",
            description = "Transisi DISETUJUI -> DIPINJAM dan mengubah status aset menjadi DIPINJAM. Diblokir jika aset rusak (A-09).")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "Aset berhasil diserahkan",
                content = @Content(schema = @Schema(implementation = PeminjamanResponse.class))),
        @ApiResponse(
                responseCode = "400",
                description = "Aset tidak tersedia atau rusak berat",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class))),
        @ApiResponse(
                responseCode = "404",
                description = "Peminjaman tidak ditemukan",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class))),
        @ApiResponse(
                responseCode = "409",
                description = "Transisi status tidak sah",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class)))
    })
    public PeminjamanResponse pinjam(
            @Parameter(description = "ID peminjaman", example = "PJ-1001") @PathVariable String id) {
        return service.pinjam(id);
    }

    /**
     * Mencatat pengembalian aset dan menghitung denda keterlambatan berdasarkan aturan yang dipilih.
     *
     * @param id pengenal unik peminjaman
     * @param permintaan detail opsional pengembalian (waktu kembali, kondisi, aturan denda)
     * @return ringkasan pengembalian beserta rincian hari terlambat dan denda
     */
    @PostMapping("/{id}/kembalikan")
    @Operation(
            summary = "Kembalikan aset dan hitung denda",
            description = "Mencatat pengembalian aset, memperbarui kondisi/status aset (A-08), dan menghitung denda "
                    + "dengan pembulatan ke atas per 24 jam (A-06) memakai aturan FLAT atau PROGRESIF.")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "Pengembalian berhasil dicatat",
                content = @Content(schema = @Schema(implementation = PengembalianResponse.class))),
        @ApiResponse(
                responseCode = "400",
                description = "Aturan denda tidak dikenali atau data pengembalian tidak valid",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class))),
        @ApiResponse(
                responseCode = "404",
                description = "Peminjaman tidak ditemukan",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class))),
        @ApiResponse(
                responseCode = "409",
                description = "Transisi status tidak sah",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class)))
    })
    public PengembalianResponse kembalikan(
            @Parameter(description = "ID peminjaman", example = "PJ-1001") @PathVariable String id,
            @RequestBody(required = false) KembalikanPeminjamanRequest permintaan) {
        return service.kembalikan(id, permintaan);
    }
}
