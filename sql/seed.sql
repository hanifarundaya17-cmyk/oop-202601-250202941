-- Data awal. Tes DAO mengosongkan tabel aset dan peminjaman, tetapi tidak peminjam.
-- Jaga baris 'P-01' tetap 'Peminjam Contoh' karena dipakai oleh Minggu11DaoTest.
INSERT INTO peminjam (id, nama) VALUES
    ('P-01', 'Peminjam Contoh'),
    ('P-02', 'Budi Santoso'),
    ('P-03', 'Siti Rahmawati'),
    ('P-04', 'Dr. Ahmad Hidayat')
ON CONFLICT (id) DO NOTHING;

-- Data awal aset (Single Table Inheritance sesuai sql/schema.sql dan AsetFactory).
INSERT INTO aset (
    kode, nama, jenis, status, kondisi,
    kapasitas, spesifikasi, nomor_inventaris, laboratorium, tingkat_risiko
) VALUES
    ('R-01', 'Aula Utama',             'RUANG',    'TERSEDIA', 'BAIK',         100,  NULL,                NULL,          NULL,              NULL),
    ('R-02', 'Ruang Rapat A',          'RUANG',    'TERSEDIA', 'BAIK',         20,   NULL,                NULL,          NULL,              NULL),
    ('R-03', 'Ruang Seminar B',        'RUANG',    'DIPINJAM', 'RUSAK_RINGAN', 40,   NULL,                NULL,          NULL,              NULL),
    ('L-01', 'Laptop Lenovo ThinkPad', 'LAPTOP',   'TERSEDIA', 'BAIK',         NULL, 'i5/16GB/512GB',     'INV-LTP-001', NULL,              NULL),
    ('L-02', 'Laptop Dell Latitude',   'LAPTOP',   'DIPINJAM', 'BAIK',         NULL, 'i7/16GB/512GB',     'INV-LTP-002', NULL,              NULL),
    ('L-03', 'Laptop Asus VivoBook',   'LAPTOP',   'RUSAK',    'RUSAK_BERAT',  NULL, 'Ryzen 5/8GB/256GB', 'INV-LTP-003', NULL,              NULL),
    ('A-01', 'Mikroskop Binokuler',    'ALAT_LAB', 'TERSEDIA', 'BAIK',         NULL, NULL,                NULL,          'Lab Biologi',     'RENDAH'),
    ('A-02', 'Osiloskop Digital',      'ALAT_LAB', 'TERSEDIA', 'BAIK',         NULL, NULL,                NULL,          'Lab Elektronika', 'SEDANG'),
    ('A-03', 'Spektrofotometer UV-Vis','ALAT_LAB', 'TERSEDIA', 'BAIK',         NULL, NULL,                NULL,          'Lab Kimia',       'TINGGI')
ON CONFLICT (kode) DO NOTHING;

-- Data awal peminjaman (durasi ruang <= 6 jam dan kuota laptop <= 2 sesuai varian NIM 250202941).
INSERT INTO peminjaman (id, peminjam_id, aset_kode, mulai, selesai, status) VALUES
    ('PJ-001', 'P-02', 'R-03', '2026-11-10 09:00:00', '2026-11-10 12:00:00', 'DIPINJAM'),
    ('PJ-002', 'P-03', 'L-02', '2026-11-10 08:00:00', '2026-11-12 17:00:00', 'DIPINJAM'),
    ('PJ-003', 'P-04', 'A-02', '2026-11-11 13:00:00', '2026-11-11 16:00:00', 'DISETUJUI'),
    ('PJ-004', 'P-02', 'R-01', '2026-11-12 09:00:00', '2026-11-12 11:00:00', 'DIAJUKAN'),
    ('PJ-005', 'P-01', 'L-01', '2026-11-01 08:00:00', '2026-11-02 17:00:00', 'DIKEMBALIKAN'),
    ('PJ-006', 'P-03', 'R-02', '2026-11-05 10:00:00', '2026-11-05 12:00:00', 'DIBATALKAN')
ON CONFLICT (id) DO NOTHING;
