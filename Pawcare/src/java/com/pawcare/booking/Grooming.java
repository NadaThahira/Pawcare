package com.pawcare.booking;

import com.pawcare.hewan.Hewan;

/**
 * Layanan grooming hewan.
 * Biaya akhir = (hewan.hitungBiayaGroomingDasar() + hargaDasar paket) * jumlah.
 */
public class Grooming extends Layanan {
    private static final long serialVersionUID = 1L;

    private String paket;

    public Grooming(String kode, String nama, double hargaDasar, String paket) {
        super(kode, nama, hargaDasar);
        if (paket == null || paket.isBlank()) {
            throw new IllegalArgumentException("Nama paket grooming tidak boleh kosong.");
        }
        this.paket = paket.trim();
    }

    @Override
    public double hitungBiaya(Hewan hewan, int jumlah) {
        if (hewan == null) {
            throw new IllegalArgumentException("Hewan tidak boleh null.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah layanan harus lebih dari nol.");
        }
        return (hewan.hitungBiayaGroomingDasar() + hargaDasar) * jumlah;
    }

    @Override
    public int getDurasiMenit() {
        if (paket.equalsIgnoreCase("Lengkap") || paket.equalsIgnoreCase("Spa")) {
            return 90;
        }
        return 60;
    }

    public String getPaket() {
        return paket;
    }

    @Override
    public String getDeskripsi() {
        return super.getDeskripsi() + " [Paket: " + paket + "]";
    }
}
