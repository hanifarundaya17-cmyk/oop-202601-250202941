package id.ac.upb.asetpinjam.api.laporan;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.api.peminjaman.PeminjamanResponse;
import id.ac.upb.asetpinjam.api.peminjaman.PeminjamanService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Minggu 13-14: laporan memakai stream (FR-7). */
@RestController
@RequestMapping("/api/laporan")
public class LaporanController {

    private final AsetRepository repository;
    private final PeminjamanService peminjamanService;

    public LaporanController(AsetRepository repository, PeminjamanService peminjamanService) {
        this.repository = repository;
        this.peminjamanService = peminjamanService;
    }

    /**
     * Minggu 13: jumlah aset per jenis, mis. {"RUANG":2,"LAPTOP":1}. Jenis yang belum punya aset
     * boleh tidak muncul. Menggunakan stream dengan Collectors.groupingBy dan counting.
     */
    @GetMapping("/aset-per-jenis")
    public Map<String, Long> asetPerJenis() {
        return repository.semua().stream()
                .collect(Collectors.groupingBy(aset -> aset.getJenis().name(), Collectors.counting()));
    }

    /** Minggu 14 (FR-7): daftar peminjaman yang beririsan dengan rentang periode tertentu. */
    @GetMapping("/peminjaman-per-periode")
    public List<PeminjamanResponse> peminjamanPerPeriode(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime mulai,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime selesai) {
        return peminjamanService.laporanPeriode(mulai, selesai);
    }
}
