/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pawcare.produk;

/**
 *
 * @author hp
 */
public class ProdukMakanan extends Produk{

    private String untukJenisHewan;

    public ProdukMakanan(String kode, String nama, double harga, int stok, String untukJenisHewan) {
        super(kode, nama, harga, stok);
        this.untukJenisHewan = untukJenisHewan;
    }

    @Override
    public double hitungHargaJual() {
        return harga;
    }

    @Override
    public boolean isLayakJual() {
        return stok > 0 && harga > 0;
    }

    public String getUntukJenisHewan() {
        return untukJenisHewan;
    }

    public void setUntukJenisHewan(String untukJenisHewan) {
        this.untukJenisHewan = untukJenisHewan;
    }
}
