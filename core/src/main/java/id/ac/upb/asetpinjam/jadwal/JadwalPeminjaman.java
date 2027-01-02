package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pengelola jadwal peminjaman di memori untuk validasi bentrok waktu dan kuota laptop aktif.
 *
 * <p>Interval waktu peminjaman diperlakukan sebagai interval setengah terbuka {@code [mulai, selesai)}
 * sehingga dua peminjaman berurutan dengan {@code selesai == mulai} tidak dianggap bentrok (asumsi {@code A-01}).
 * Peminjaman berstatus {@code DITOLAK} atau {@code DIBATALKAN} tidak lagi menempati jadwal (asumsi {@code A-04}).
 * Metode {@link #tambah(Peminjaman)} sengaja disediakan tanpa validasi untuk kebutuhan pemuatan/pengujian.
 */
public class JadwalPeminjaman {

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    /** Menambah apa adanya tanpa pemeriksaan. */
    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /**
     * Minggu 7: true jika {@code baru} bentrok dengan peminjaman yang sudah ada untuk ASET YANG SAMA.
     * Menggunakan interval setengah terbuka [mulai, selesai), sehingga selesai == mulai tidak bentrok (A-01).
     */
    public boolean bentrok(Peminjaman baru) {
        if (baru == null) {
            throw new IllegalArgumentException("Peminjaman tidak boleh null");
        }
        String kodeBaru = baru.getAset().getKode();
        for (Peminjaman ada : daftar) {
            if (ada.getStatus() == StatusPeminjaman.DITOLAK
                    || ada.getStatus() == StatusPeminjaman.DIBATALKAN) {
                continue;
            }
            if (!ada.getAset().getKode().equals(kodeBaru)) {
                continue;
            }
            if (baru.getMulai().isBefore(ada.getSelesai()) && ada.getMulai().isBefore(baru.getSelesai())) {
                return true;
            }
        }
        return false;
    }

    /** Minggu 7: semua peminjaman, diurutkan menaik menurut waktu mulai (tie-breaker id). */
    public List<Peminjaman> semuaUrutMulai() {
        List<Peminjaman> salinan = new ArrayList<>(daftar);
        salinan.sort(Comparator.comparing(Peminjaman::getMulai).thenComparing(Peminjaman::getId));
        return salinan;
    }

    /** Minggu 7: peminjaman dikelompokkan menurut kode aset. */
    public Map<String, List<Peminjaman>> perAset() {
        Map<String, List<Peminjaman>> kelompok = new LinkedHashMap<>();
        for (Peminjaman p : daftar) {
            kelompok.computeIfAbsent(p.getAset().getKode(), k -> new ArrayList<>()).add(p);
        }
        return kelompok;
    }

    /** Minggu 7: hapus peminjaman berdasarkan id. True jika ada yang terhapus. */
    public boolean hapus(String id) {
        if (id == null) {
            return false;
        }
        return daftar.removeIf(p -> p.getId().equals(id));
    }

    /**
     * Minggu 9: periksa bentrok dan kuota laptop lalu tambahkan.
     * Bentrok: PeminjamanBentrokException. Peminjam sudah memegang {@link #kuotaLaptop()} laptop yang
     * aktif (status DISETUJUI atau DIPINJAM) dan mengajukan laptop lagi: KuotaHabisException.
     */
    public void ajukan(Peminjaman baru) {
        if (baru == null) {
            throw new IllegalArgumentException("Peminjaman tidak boleh null");
        }
        if (bentrok(baru)) {
            throw new PeminjamanBentrokException(baru.getAset().getKode());
        }
        if (baru.getAset().getJenis() == JenisAset.LAPTOP) {
            String idPeminjam = baru.getPeminjam().id();
            long laptopAktif = daftar.stream()
                    .filter(p -> p.getAset().getJenis() == JenisAset.LAPTOP)
                    .filter(p -> p.getPeminjam().id().equals(idPeminjam))
                    .filter(p -> p.getStatus() == StatusPeminjaman.DISETUJUI
                            || p.getStatus() == StatusPeminjaman.DIPINJAM)
                    .count();
            if (laptopAktif >= kuotaLaptop) {
                throw new KuotaHabisException(idPeminjam, kuotaLaptop);
            }
        }
        daftar.add(baru);
    }
}
