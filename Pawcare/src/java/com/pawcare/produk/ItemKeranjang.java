/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pawcare.produk;

import java.io.Serializable;
/**
 *
 * @author hp
 */
public class ItemKeranjang implements Serializable {
    private Produk produk;
    private int jumlah;

    public ItemKeranjang(Produk produk, int jumlah) {
        if (produk == null) {
            throw new IllegalArgumentException("Produk tidak boleh kosong.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pembelian harus lebih dari 0.");
        }
        this.produk = produk;
        this.jumlah = jumlah;
    }

    public double getSubtotal() {
        return produk.hitungHargaJual() * jumlah;
    }

    public void tambahJumlah(int tambahan) {
        if (tambahan <= 0) {
            throw new IllegalArgumentException("Tambahan jumlah harus lebih dari 0.");
        }
        this.jumlah += tambahan;
    }

    public Produk getProduk() {
        return produk;
    }

    public int getJumlah() {
        return jumlah;
    }
}
