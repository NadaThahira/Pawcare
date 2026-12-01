/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pawcare.hewan;

public class Kucing extends Hewan {
    private boolean berbuluPanjang;
    private boolean sudahSteril;

    public Kucing(String id, String nama, int umurBulan, double beratKg, Pemilik pemilik,
                  boolean berbuluPanjang, boolean sudahSteril) {
        super(id, nama, umurBulan, beratKg, pemilik);
        this.berbuluPanjang = berbuluPanjang;
        this.sudahSteril = sudahSteril;
    }

    public Kucing(String id, String nama, int umurBulan, double beratKg, Pemilik pemilik) {
        this(id, nama, umurBulan, beratKg, pemilik, false, false);
    }

    public boolean isBerbuluPanjang() { return berbuluPanjang; }
    public boolean isSudahSteril() { return sudahSteril; }

    @Override
    public String getJenis() {
        return "Kucing";
    }

    @Override
    public double hitungBiayaGroomingDasar() {
        double biaya = 50000;
        if (berbuluPanjang) biaya += 20000;
        if (beratKg > 5.0) biaya += 10000;
        return biaya;
    }

    @Override
    public String getCatatanKhusus() {
        return "Bulu " + (berbuluPanjang ? "panjang" : "pendek") + ", " +
               (sudahSteril ? "sudah steril" : "belum steril");
    }
}

