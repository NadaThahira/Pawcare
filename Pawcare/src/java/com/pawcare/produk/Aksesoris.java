/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pawcare.produk;

/**
 *
 * @author hp
 */
public class Aksesoris extends Produk {
    private final String bahan;
    private final String ukuran;

    public Aksesoris(String kode, String nama, double harga, int stok, String bahan, String ukuran) {
        super(kode, nama, harga, stok);
        this.bahan = bahan;
        this.ukuran = ukuran;
    }

    @Override
    public double hitungHargaJual() {
        return harga;
    }

    @Override
    public boolean isLayakJual() {
        return stok > 0 && harga > 0;
    }

    public String getInfoTambahan() {
        return "Bahan: " + bahan + ", Ukuran: " + ukuran;
    }

    public String getBahan() {
        return bahan;
    }

    public String getUkuran() {
        return ukuran;
    }
}
