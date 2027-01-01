package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.StatusAset;

/** Minggu 14: permintaan untuk memperbarui atribut dasar aset (FR-1). */
public record AsetUbahRequest(String nama, StatusAset status, Kondisi kondisi) {
}
