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
 * Layanan aplikasi untuk seluruh siklus hidup peminjaman aset (FR-2 sampai FR-6).
 *
 * <p>Mengorkestrasi validasi kelayakan aset, batas durasi ruang sesuai varian aktif,
 * pengecekan bentrok jadwal serta kuota laptop melalui {@link JadwalPeminjaman},
 * pembaruan status peminjaman dan aset, serta perhitungan denda menggunakan pola Strategy
 * ({@link AturanDenda} dan {@link LayananDenda}).
 */
@Service
public class PeminjamanService {

    private final AsetRepository asetRepository;
    private final PeminjamanRepository peminjamanRepository;

    /**
     * Membuat {@code PeminjamanService} dengan repository aset dan peminjaman yang disuntikkan.
     *
     * @param asetRepository penyimpanan data aset
     * @param peminjamanRepository penyimpanan data peminjaman
     */
    public PeminjamanService(AsetRepository asetRepository, PeminjamanRepository peminjamanRepository) {
        this.asetRepository = asetRepository;
        this.peminjamanRepository = peminjamanRepository;
    }

    /**
     * Mengajukan peminjaman aset baru (FR-2 &amp; FR-3).
     *
     * <p>Memeriksa keberadaan dan kelayakan aset, keunikan id, batas durasi ruang berdasarkan
     * {@link Varian#aktif()}, bentrok interval setengah terbuka {@code [mulai, selesai)},
     * serta kuota laptop aktif peminjam.
     *
     * @param permintaan detail pengajuan peminjaman
     * @return data peminjaman baru berstatus {@code DIAJUKAN}
     * @throws AsetTidakDitemukanException jika kode aset tidak terdaftar
     * @throws IllegalArgumentException jika aset tidak layak pinjam, id sudah ada, atau durasi ruang melebihi batas
     * @throws id.ac.upb.asetpinjam.exception.PeminjamanBentrokException jika jadwal bertumpukan
     * @throws id.ac.upb.asetpinjam.exception.KuotaHabisException jika kuota laptop aktif sudah penuh
     */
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

    /**
     * Menyetujui pengajuan peminjaman ({@code DIAJUKAN -> DISETUJUI}).
     *
     * @param id pengenal unik peminjaman
     * @return data peminjaman setelah disetujui
     * @throws PeminjamanTidakDitemukanException jika id tidak ditemukan
     * @throws IllegalArgumentException jika aset sudah tidak layak pinjam
     * @throws id.ac.upb.asetpinjam.exception.StatusTidakSahException jika transisi status tidak sah
     */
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

    /**
     * Menolak pengajuan peminjaman ({@code DIAJUKAN -> DITOLAK}).
     *
     * @param id pengenal unik peminjaman
     * @return data peminjaman setelah ditolak
     * @throws PeminjamanTidakDitemukanException jika id tidak ditemukan
     * @throws id.ac.upb.asetpinjam.exception.StatusTidakSahException jika transisi status tidak sah
     */
    public PeminjamanResponse tolak(String id) {
        Peminjaman peminjaman = cariEntitas(id);
        peminjaman.ubahStatus(StatusPeminjaman.DITOLAK);
        peminjamanRepository.perbaruiStatus(id, peminjaman.getStatus());
        return PeminjamanResponse.dari(peminjaman);
    }

    /**
     * Membatalkan peminjaman yang telah disetujui ({@code DISETUJUI -> DIBATALKAN}).
     * Sesuai asumsi {@code A-10}, status {@code DIAJUKAN} tidak dapat langsung dibatalkan.
     *
     * @param id pengenal unik peminjaman
     * @return data peminjaman setelah dibatalkan
     * @throws PeminjamanTidakDitemukanException jika id tidak ditemukan
     * @throws id.ac.upb.asetpinjam.exception.StatusTidakSahException jika transisi status tidak sah
     */
    public PeminjamanResponse batalkan(String id) {
        Peminjaman peminjaman = cariEntitas(id);
        peminjaman.ubahStatus(StatusPeminjaman.DIBATALKAN);
        peminjamanRepository.perbaruiStatus(id, peminjaman.getStatus());
        return PeminjamanResponse.dari(peminjaman);
    }

    /**
     * Mencatat serah terima aset kepada peminjam ({@code DISETUJUI -> DIPINJAM}, FR-5).
     * Sesuai asumsi {@code A-09}, serah terima diblokir apabila aset rusak berat atau tidak tersedia.
     *
     * @param id pengenal unik peminjaman
     * @return data peminjaman setelah status menjadi {@code DIPINJAM}
     * @throws PeminjamanTidakDitemukanException jika id tidak ditemukan
     * @throws IllegalArgumentException jika aset tidak layak pinjam saat serah terima
     * @throws id.ac.upb.asetpinjam.exception.StatusTidakSahException jika transisi status tidak sah
     */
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

    /**
     * Mencatat pengembalian aset, memperbarui kondisi/status aset ({@code A-08}), dan menghitung denda
     * menggunakan strategi {@code FLAT} (default) atau {@code PROGRESIF} (FR-5 &amp; FR-6).
     *
     * @param id pengenal unik peminjaman
     * @param permintaan detail opsional pengembalian (boleh {@code null})
     * @return ringkasan pengembalian beserta jumlah hari terlambat dan nominal denda
     * @throws PeminjamanTidakDitemukanException jika id tidak ditemukan
     * @throws IllegalArgumentException jika nama aturan denda tidak dikenali
     * @throws id.ac.upb.asetpinjam.exception.StatusTidakSahException jika transisi status tidak sah
     */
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

    /**
     * Mencari satu peminjaman berdasarkan id.
     *
     * @param id pengenal unik peminjaman
     * @return data peminjaman yang ditemukan
     * @throws PeminjamanTidakDitemukanException jika id tidak ditemukan
     */
    public PeminjamanResponse cari(String id) {
        return PeminjamanResponse.dari(cariEntitas(id));
    }

    /**
     * Mengambil seluruh daftar peminjaman yang tersimpan.
     *
     * @return daftar representasi respons peminjaman
     */
    public List<PeminjamanResponse> semua() {
        return peminjamanRepository.semua().stream()
                .map(PeminjamanResponse::dari)
                .toList();
    }

    /**
     * Mengambil daftar peminjaman yang rentang waktunya beririsan dengan periode {@code [mulai, selesai)} (FR-7).
     *
     * @param mulai awal rentang laporan (tidak boleh {@code null})
     * @param selesai akhir rentang laporan (harus setelah {@code mulai})
     * @return daftar peminjaman yang beririsan dengan periode laporan
     * @throws IllegalArgumentException jika parameter null atau {@code selesai} tidak setelah {@code mulai}
     */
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

    /**
     * Menghitung jumlah hari keterlambatan dengan pembulatan ke atas per 24 jam penuh (asumsi {@code A-06}).
     * Contoh: tepat waktu = 0 hari, terlambat 1 menit = 1 hari, terlambat 25 jam = 2 hari.
     *
     * @param selesai batas waktu pengembalian seharusnya
     * @param waktuKembali waktu aktual pengembalian
     * @return jumlah hari keterlambatan bulat (&ge; 0)
     * @throws IllegalArgumentException jika salah satu argumen bernilai {@code null}
     */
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
