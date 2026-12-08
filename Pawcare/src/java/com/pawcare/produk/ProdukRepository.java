/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pawcare.produk;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 *
 * @author hp
 */
public class ProdukRepository implements Serializable {
    private List<Produk> daftarProduk;

    public ProdukRepository() {
        this.daftarProduk = new ArrayList<>();
    }

    public void tambahProduk(Produk produk) {
        if (produk == null) {
            throw new IllegalArgumentException("Objek produk tidak boleh null.");
        }
        if (cariByKode(produk.getKode()) != null) {
            throw new IllegalArgumentException("Kode produk '" + produk.getKode() + "' sudah terdaftar.");
        }
        daftarProduk.add(produk);
    }

    public boolean ubahProduk(String kode, String nama, double harga) {
        Produk produk = cariByKode(kode);
        if (produk == null || nama == null || nama.trim().isEmpty() || harga < 0) {
            return false;
        }
        produk.setNama(nama);
        produk.setHarga(harga);
        return true;
    }

    public boolean hapusProduk(String kode) {
        Produk produk = cariByKode(kode);
        if (produk == null) {
            return false;
        }
        return daftarProduk.remove(produk);
    }

    public List<Produk> cariProduk(String kataKunci) {
        List<Produk> hasil = new ArrayList<>();
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return new ArrayList<>(daftarProduk);
        }
        String key = kataKunci.toLowerCase().trim();
        for (Produk p : daftarProduk) {
            if (p.getKode().toLowerCase().contains(key) || p.getNama().toLowerCase().contains(key)) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    public Produk cariByKode(String kode) {
        if (kode == null) {
            return null;
        }
        for (Produk p : daftarProduk) {
            if (p.getKode().equalsIgnoreCase(kode.trim())) {
                return p;
            }
        }
        return null;
    }

    public List<Produk> getSemua() {
        return Collections.unmodifiableList(daftarProduk);
    }
}
