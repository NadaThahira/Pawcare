/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pawcare.produk;

/**
 *
 * @author hp
 */
public class ObatVitamin extends Produk {
    private String dosis;
    private boolean perluResep;

    public ObatVitamin(String kode, String nama, double harga, int stok, String dosis, boolean perluResep) {
        super(kode, nama, harga, stok);
        this.dosis = dosis;
        this.perluResep = perluResep;
    }

    @Override
    public double hitungHargaJual() {
        return harga;
    }

    @Override
    public boolean isLayakJual() {
        return stok > 0 && harga > 0 && dosis != null && !dosis.trim().isEmpty();
    }

    public String getDosis() {
        return dosis;
    }

    public boolean isPerluResep() {
        return perluResep;
    }
}
