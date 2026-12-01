package com.pawcare.booking;

/**
 * Petugas khusus layanan Grooming.
 */
public class Groomer extends Staf {
    private static final long serialVersionUID = 1L;

    private String levelSertifikasi;

    public Groomer(String id, String nama, String noHp, String shift, String levelSertifikasi) {
        super(id, nama, noHp, shift);
        if (levelSertifikasi == null || levelSertifikasi.isBlank()) {
            throw new IllegalArgumentException("Level sertifikasi tidak boleh kosong.");
        }
        this.levelSertifikasi = levelSertifikasi.trim();
    }

    public String getLevelSertifikasi() {
        return levelSertifikasi;
    }

    @Override
    public String getPeran() {
        return "Groomer";
    }

    @Override
    public boolean bolehMenangani(Layanan layanan) {
        return layanan instanceof Grooming;
    }
}
