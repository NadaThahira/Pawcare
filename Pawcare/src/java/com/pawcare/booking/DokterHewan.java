package com.pawcare.booking;

/**
 * Petugas pengawasan layanan Penitipan dan pencatat rekam medis (Modul D).
 */
public class DokterHewan extends Staf {
    private static final long serialVersionUID = 1L;

    private String noSTR;
    private String spesialisasi;

    public DokterHewan(String id, String nama, String noHp, String shift, String noSTR, String spesialisasi) {
        super(id, nama, noHp, shift);
        if (noSTR == null || noSTR.isBlank()) {
            throw new IllegalArgumentException("Nomor STR dokter hewan tidak boleh kosong.");
        }
        if (spesialisasi == null || spesialisasi.isBlank()) {
            throw new IllegalArgumentException("Spesialisasi dokter hewan tidak boleh kosong.");
        }
        this.noSTR = noSTR.trim();
        this.spesialisasi = spesialisasi.trim();
    }

    public String getNoSTR() {
        return noSTR;
    }

    public String getSpesialisasi() {
        return spesialisasi;
    }

    @Override
    public String getPeran() {
        return "Dokter Hewan";
    }

    @Override
    public boolean bolehMenangani(Layanan layanan) {
        return layanan instanceof Penitipan;
    }
}
