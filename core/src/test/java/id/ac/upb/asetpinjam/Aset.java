package id.ac.upb.asetpinjam.model;

public class Aset {
    private final String kode;
    private String nama;
    private StatusAset status;
    private Kondisi kondisi;

    public Aset(String kode, String nama) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException("Kode tidak boleh kosong");
        }
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong");
        }
        this.kode = kode;
        this.nama = nama;
        this.status = StatusAset.TERSEDIA;
        this.kondisi = Kondisi.BAIK;
    }

    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public StatusAset getStatus() { return status; }
    public Kondisi getKondisi() { return kondisi; }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong");
        }
        this.nama = nama;
    }

    public void setStatus(StatusAset status) {
        if (status == null) throw new IllegalArgumentException("Status tidak boleh null");
        this.status = status;
    }

    public void setKondisi(Kondisi kondisi) {
        if (kondisi == null) throw new IllegalArgumentException("Kondisi tidak boleh null");
        this.kondisi = kondisi;
    }
}