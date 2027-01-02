package id.ac.upb.asetpinjam.api.aset;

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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller REST untuk pengelolaan data aset ({@code /api/aset}, FR-1).
 *
 * <p>Kelas ini hanya menangani pemetaan HTTP, validasi masukan, dan delegasi ke
 * {@link AsetService} tanpa memuat logika bisnis maupun query SQL.
 */
@RestController
@RequestMapping("/api/aset")
@Tag(name = "Aset")
public class AsetController {

    private final AsetService service;

    /**
     * Membuat {@code AsetController} dengan layanan aset yang disuntikkan.
     *
     * @param service layanan aplikasi pengelolaan aset
     */
    public AsetController(AsetService service) {
        this.service = service;
    }

    /**
     * Menambahkan aset baru (RUANG, LAPTOP, atau ALAT_LAB).
     *
     * @param permintaan data aset yang akan dibuat
     * @return respons {@code 201 Created} berisi data aset yang tersimpan
     */
    @PostMapping
    @Operation(
            summary = "Buat aset baru",
            description = "Membuat aset bertipe RUANG, LAPTOP, atau ALAT_LAB melalui AsetFactory.")
    @ApiResponses({
        @ApiResponse(
                responseCode = "201",
                description = "Aset berhasil dibuat",
                content = @Content(schema = @Schema(implementation = AsetResponse.class))),
        @ApiResponse(
                responseCode = "400",
                description = "Validasi masukan atau aturan domain gagal",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class))),
        @ApiResponse(
                responseCode = "409",
                description = "Kode aset sudah terdaftar",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class)))
    })
    public ResponseEntity<AsetResponse> buat(@Valid @RequestBody AsetRequest permintaan) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.buat(permintaan));
    }

    /**
     * Mengambil seluruh daftar aset yang tersedia di sistem.
     *
     * @return daftar {@link AsetResponse}
     */
    @GetMapping
    @Operation(summary = "Daftar semua aset", description = "Mengembalikan seluruh aset terurut berdasarkan kode.")
    @ApiResponse(
            responseCode = "200",
            description = "Daftar aset berhasil diambil",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = AsetResponse.class))))
    public List<AsetResponse> semua() {
        return service.semua();
    }

    /**
     * Mencari satu aset berdasarkan kode unik.
     *
     * @param kode kode unik aset
     * @return data aset yang ditemukan
     */
    @GetMapping("/{kode}")
    @Operation(summary = "Cari aset berdasarkan kode")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "Aset ditemukan",
                content = @Content(schema = @Schema(implementation = AsetResponse.class))),
        @ApiResponse(
                responseCode = "404",
                description = "Aset tidak ditemukan",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class)))
    })
    public AsetResponse cari(
            @Parameter(description = "Kode unik aset", example = "R-101") @PathVariable String kode) {
        return service.cari(kode);
    }

    /**
     * Memperbarui atribut dasar aset (nama, status, atau kondisi).
     *
     * @param kode kode unik aset yang akan diubah
     * @param permintaan nilai atribut baru; field null tidak diubah
     * @return data aset setelah diperbarui
     */
    @PutMapping("/{kode}")
    @Operation(
            summary = "Perbarui atribut dasar aset",
            description = "Memperbarui nama, status, dan/atau kondisi aset. Field bernilai null tidak diubah.")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "Aset berhasil diperbarui",
                content = @Content(schema = @Schema(implementation = AsetResponse.class))),
        @ApiResponse(
                responseCode = "400",
                description = "Nilai perubahan tidak valid",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class))),
        @ApiResponse(
                responseCode = "404",
                description = "Aset tidak ditemukan",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class)))
    })
    public AsetResponse ubah(
            @Parameter(description = "Kode unik aset", example = "R-101") @PathVariable String kode,
            @RequestBody AsetUbahRequest permintaan) {
        return service.ubah(kode, permintaan);
    }

    /**
     * Menghapus aset berdasarkan kode unik.
     *
     * @param kode kode unik aset yang akan dihapus
     * @return respons {@code 204 No Content} jika penghapusan berhasil
     */
    @DeleteMapping("/{kode}")
    @Operation(summary = "Hapus aset berdasarkan kode")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Aset berhasil dihapus"),
        @ApiResponse(
                responseCode = "404",
                description = "Aset tidak ditemukan",
                content = @Content(schema = @Schema(implementation = KesalahanApi.class)))
    })
    public ResponseEntity<Void> hapus(
            @Parameter(description = "Kode unik aset", example = "R-101") @PathVariable String kode) {
        service.hapus(kode);
        return ResponseEntity.noContent().build();
    }
}
