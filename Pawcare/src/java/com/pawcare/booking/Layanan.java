package com.pawcare.booking;

import com.pawcare.hewan.Hewan;
import java.io.Serializable;

/**
 * Kelas abstrak induk untuk layanan pet shop (Grooming dan Penitipan).
 */
public abstract class Layanan implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String kode;
    protected String nama;
    protected double hargaDasar;

    protected Layanan(String kode, String nama, double hargaDasar) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException("Kode layanan tidak boleh kosong.");
        }
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama layanan tidak boleh kosong.");
        }
        if (hargaDasar < 0) {
            throw new IllegalArgumentException("Harga dasar tidak boleh negatif.");
        }
        this.kode = kode.trim();
        this.nama = nama.trim();
        this.hargaDasar = hargaDasar;
    }

    public abstract double hitungBiaya(Hewan hewan, int jumlah);

    public abstract int getDurasiMenit();

    public String getDeskripsi() {
        return kode + " - " + nama;
    }

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    public double getHargaDasar() {
        return hargaDasar;
    }
}
