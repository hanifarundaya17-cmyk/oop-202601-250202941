package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.api.aset.JdbcAsetRepository;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.kontrak.AturanDenda;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * Minggu 14: layanan aplikasi untuk siklus hidup peminjaman (FR-2 sampai FR-6).
 * Menggunakan JadwalPeminjaman, AsetRepository, PeminjamanRepository, dan AturanDenda (Strategy).
 */
@Service
public class PeminjamanService {

    private final AsetRepository asetRepository;
    private final PeminjamanRepository peminjamanRepository;

    public PeminjamanService(AsetRepository asetRepository, PeminjamanRepository peminjamanRepository) {
        this.asetRepository = asetRepository;
        this.peminjamanRepository = peminjamanRepository;
    }

    public PeminjamanResponse ajukan(AjukanPeminjamanRequest permintaan) {
        Aset aset = asetRepository.cariByKode(permintaan.asetKode())
                .orElseThrow(() -> new AsetTidakDitemukanException(permintaan.asetKode()));

        if (!aset.bisaDipinjam()) {
            throw new IllegalArgumentException(
                    "Aset " + aset.getKode() + " tidak dapat dipinjam (status="
                            + aset.getStatus() + ", kondisi=" + aset.getKondisi() + ")");
        }

        String id = (permintaan.id() == null || permintaan.id().isBlank())
                ? "PJ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT)
                : permintaan.id().trim();

        if (peminjamanRepository.cariById(id).isPresent()) {
            throw new IllegalArgumentException("Peminjaman dengan id " + id + " sudah ada");
        }

        Peminjaman baru = new Peminjaman(
                id,
                new Peminjam(permintaan.peminjamId(), permintaan.peminjamNama()),
                aset,
                permintaan.mulai(),
                permintaan.selesai());

        if (aset.getJenis() == JenisAset.RUANG) {
            int batasJam = Varian.aktif().batasDurasiJam;
            Duration durasi = Duration.between(baru.getMulai(), baru.getSelesai());
            if (durasi.compareTo(Duration.ofHours(batasJam)) > 0) {
                throw new IllegalArgumentException(
                        "Durasi peminjaman ruang melebihi batas maksimal " + batasJam + " jam");
            }
        }

        JadwalPeminjaman jadwal = muatJadwal();
        jadwal.ajukan(baru);
        peminjamanRepository.simpan(baru);
        return PeminjamanResponse.dari(baru);
    }

    public PeminjamanResponse setujui(String id) {
        Peminjaman peminjaman = cariEntitas(id);
        if (!peminjaman.getAset().bisaDipinjam()) {
            throw new IllegalArgumentException(
                    "Aset " + peminjaman.getAset().getKode() + " tidak dapat disetujui karena tidak layak pinjam");
        }
        peminjaman.ubahStatus(StatusPeminjaman.DISETUJUI);
        peminjamanRepository.perbaruiStatus(id, peminjaman.getStatus());
        return PeminjamanResponse.dari(peminjaman);
    }

    public PeminjamanResponse tolak(String id) {
        Peminjaman peminjaman = cariEntitas(id);
        peminjaman.ubahStatus(StatusPeminjaman.DITOLAK);
        peminjamanRepository.perbaruiStatus(id, peminjaman.getStatus());
        return PeminjamanResponse.dari(peminjaman);
    }

    public PeminjamanResponse batalkan(String id) {
        Peminjaman peminjaman = cariEntitas(id);
        peminjaman.ubahStatus(StatusPeminjaman.DIBATALKAN);
        peminjamanRepository.perbaruiStatus(id, peminjaman.getStatus());
        return PeminjamanResponse.dari(peminjaman);
    }

    public PeminjamanResponse pinjam(String id) {
        Peminjaman peminjaman = cariEntitas(id);
        Aset aset = peminjaman.getAset();
        // A-09: bila aset rusak sebelum serah terima, serah terima diblokir.
        if (!aset.bisaDipinjam()) {
            throw new IllegalArgumentException(
                    "Serah terima diblokir karena aset " + aset.getKode()
                            + " tidak tersedia atau rusak berat (status="
                            + aset.getStatus() + ", kondisi=" + aset.getKondisi() + ")");
        }
        peminjaman.ubahStatus(StatusPeminjaman.DIPINJAM);
        aset.setStatus(StatusAset.DIPINJAM);
        peminjamanRepository.perbaruiStatus(id, peminjaman.getStatus());
        simpanPerubahanAset(aset);
        return PeminjamanResponse.dari(peminjaman);
    }

    public PengembalianResponse kembalikan(String id, KembalikanPeminjamanRequest permintaan) {
        Peminjaman peminjaman = cariEntitas(id);
        LocalDateTime waktuKembali = (permintaan != null && permintaan.waktuKembali() != null)
                ? permintaan.waktuKembali()
                : LocalDateTime.now();
        String namaAturan = (permintaan != null && permintaan.aturanDenda() != null
                && !permintaan.aturanDenda().isBlank())
                ? permintaan.aturanDenda().trim().toUpperCase(Locale.ROOT)
                : "FLAT";

        AturanDenda aturan = switch (namaAturan) {
            case "FLAT" -> new DendaFlat();
            case "PROGRESIF" -> new DendaProgresif();
            default -> throw new IllegalArgumentException(
                    "Aturan denda tidak dikenali: " + namaAturan + " (gunakan FLAT atau PROGRESIF)");
        };

        int hariTerlambat = hitungHariTerlambat(peminjaman.getSelesai(), waktuKembali);
        if (hariTerlambat > 0 && peminjaman.getStatus() == StatusPeminjaman.DIPINJAM) {
            peminjaman.ubahStatus(StatusPeminjaman.TERLAMBAT);
        }
        peminjaman.ubahStatus(StatusPeminjaman.DIKEMBALIKAN);
        long denda = new LayananDenda(aturan).hitung(peminjaman.getAset(), hariTerlambat);

        Aset aset = peminjaman.getAset();
        if (permintaan != null && permintaan.kondisiKembali() != null) {
            aset.setKondisi(permintaan.kondisiKembali());
        }
        aset.setStatus(aset.getKondisi() == Kondisi.RUSAK_BERAT ? StatusAset.RUSAK : StatusAset.TERSEDIA);

        peminjamanRepository.perbaruiStatus(id, peminjaman.getStatus());
        simpanPerubahanAset(aset);

        return new PengembalianResponse(PeminjamanResponse.dari(peminjaman), hariTerlambat, namaAturan, denda);
    }

    public PeminjamanResponse cari(String id) {
        return PeminjamanResponse.dari(cariEntitas(id));
    }

    public List<PeminjamanResponse> semua() {
        return peminjamanRepository.semua().stream()
                .map(PeminjamanResponse::dari)
                .toList();
    }

    public List<PeminjamanResponse> laporanPeriode(LocalDateTime mulai, LocalDateTime selesai) {
        if (mulai == null || selesai == null) {
            throw new IllegalArgumentException("Parameter mulai dan selesai wajib diisi");
        }
        if (!selesai.isAfter(mulai)) {
            throw new IllegalArgumentException("Waktu selesai harus setelah waktu mulai");
        }
        return peminjamanRepository.semua().stream()
                .filter(p -> p.getMulai().isBefore(selesai) && p.getSelesai().isAfter(mulai))
                .map(PeminjamanResponse::dari)
                .toList();
    }

    /** A-06: keterlambatan berapa pun dibulatkan ke atas per 24 jam (1 menit -> 1 hari, 25 jam -> 2 hari). */
    public static int hitungHariTerlambat(LocalDateTime selesai, LocalDateTime waktuKembali) {
        if (selesai == null || waktuKembali == null) {
            throw new IllegalArgumentException("Waktu selesai dan kembali tidak boleh null");
        }
        if (!waktuKembali.isAfter(selesai)) {
            return 0;
        }
        Duration durasi = Duration.between(selesai, waktuKembali);
        long detik = durasi.getSeconds() + (durasi.getNano() > 0 ? 1L : 0L);
        return (int) Math.ceilDiv(detik, 86_400L);
    }

    private Peminjaman cariEntitas(String id) {
        return peminjamanRepository.cariById(id)
                .orElseThrow(() -> new PeminjamanTidakDitemukanException(id));
    }

    private JadwalPeminjaman muatJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        for (Peminjaman p : peminjamanRepository.semua()) {
            jadwal.tambah(p);
        }
        return jadwal;
    }

    private void simpanPerubahanAset(Aset aset) {
        if (asetRepository instanceof JdbcAsetRepository jdbc) {
            jdbc.perbarui(aset);
        } else {
            asetRepository.simpan(aset);
        }
    }
}
