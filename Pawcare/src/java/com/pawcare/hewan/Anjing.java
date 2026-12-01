/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.pawcare.hewan;

public class Anjing extends Hewan {
    private String ukuran;
    private String ras;

    public Anjing(String id, String nama, int umurBulan, double beratKg, Pemilik pemilik,
                  String ukuran, String ras) {
        super(id, nama, umurBulan, beratKg, pemilik);
        this.ukuran = ukuran;
        this.ras = ras;
    }

    public String getUkuran() { return ukuran; }
    public String getRas() { return ras; }

    @Override
    public String getJenis() {
        return "Anjing";
    }

    @Override
    public double hitungBiayaGroomingDasar() {
        if ("Besar".equalsIgnoreCase(ukuran) || beratKg > 20.0) return 120000;
        if ("Sedang".equalsIgnoreCase(ukuran) || beratKg >= 10.0) return 90000;
        return 65000;
    }

    @Override
    public String getCatatanKhusus() {
        return "Ukuran: " + (ukuran != null ? ukuran : "Sedang") +
               (ras != null && !ras.isEmpty() ? ", Ras: " + ras : "");
    }
}


