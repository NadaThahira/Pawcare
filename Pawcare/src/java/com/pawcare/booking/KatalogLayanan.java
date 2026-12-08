package com.pawcare.booking;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Menyimpan daftar layanan yang tersedia di PawCare (agregasi 1:* ke Layanan).
 */
public class KatalogLayanan implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Layanan> daftarLayanan;

    public KatalogLayanan() {
        this.daftarLayanan = new ArrayList<>();
    }

    public void tambahLayanan(Layanan layanan) {
        if (layanan == null) {
            throw new IllegalArgumentException("Layanan tidak boleh null.");
        }
        if (cariByKode(layanan.getKode()) != null) {
            throw new IllegalArgumentException("Layanan dengan kode " + layanan.getKode() + " sudah ada.");
        }
        daftarLayanan.add(layanan);
    }

    public Layanan cariByKode(String kode) {
        if (kode == null) {
            return null;
        }
        for (Layanan l : daftarLayanan) {
            if (l.getKode().equalsIgnoreCase(kode.trim())) {
                return l;
            }
        }
        return null;
    }

    public List<Layanan> getSemua() {
        return Collections.unmodifiableList(daftarLayanan);
    }
}
