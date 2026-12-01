/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.pawcare.hewan;

public abstract class Hewan {
    protected String id;
    protected String nama;
    protected int umurBulan;
    protected double beratKg;
    protected Pemilik pemilik;

    protected Hewan(String id, String nama, int umurBulan, double beratKg, Pemilik pemilik) {
        this.id = id;
        this.nama = nama;
        this.umurBulan = umurBulan;
        this.beratKg = beratKg;
        this.pemilik = pemilik;
    }

    public abstract String getJenis();
    public abstract double hitungBiayaGroomingDasar();
    public abstract String getCatatanKhusus();

    public String tampilkanInfo() {
        String namaPemilik = (pemilik != null) ? pemilik.getNama() : "-";
        return String.format("[%s] %s (%s) - %.1f kg | Pemilik: %s", id, nama, getJenis(), beratKg, namaPemilik);
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public int getUmurBulan() { return umurBulan; }
    public void setBeratKg(double beratKg) { this.beratKg = beratKg; }
    public double getBeratKg() { return beratKg; }
    public Pemilik getPemilik() { return pemilik; }
}