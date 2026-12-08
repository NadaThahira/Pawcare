/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pawcare.produk;

import com.pawcare.keuangan.Billable;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 *
 * @author hp
 */
public class Keranjang implements Billable, Serializable {
    private List<ItemKeranjang> items;
    private boolean sudahCheckout;
    private boolean sudahDitagih;

    public Keranjang() {
        this.items = new ArrayList<>();
        this.sudahCheckout = false;
        this.sudahDitagih = false;
    }

    public void tambahItem(Produk produk, int jumlah) {
        if (sudahCheckout) {
            throw new IllegalStateException("Keranjang sudah di-checkout, tidak bisa menambah barang.");
        }
        if (produk == null || !produk.isLayakJual()) {
            throw new IllegalArgumentException("Produk tidak tersedia atau tidak layak jual.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah barang minimal 1.");
        }

        for (ItemKeranjang item : items) {
            if (item.getProduk().getKode().equalsIgnoreCase(produk.getKode())) {
                int totalBaru = item.getJumlah() + jumlah;
                if (totalBaru > produk.getStok()) {
                    throw new IllegalArgumentException("Jumlah melebihi stok tersedia (" + produk.getStok() + ").");
                }
                item.tambahJumlah(jumlah);
                return;
            }
        }

        if (jumlah > produk.getStok()) {
            throw new IllegalArgumentException("Jumlah melebihi stok tersedia (" + produk.getStok() + ").");
        }
        items.add(new ItemKeranjang(produk, jumlah));
    }

    public void hapusItem(String kodeProduk) {
        if (sudahCheckout) {
            throw new IllegalStateException("Keranjang sudah di-checkout, tidak bisa menghapus barang.");
        }
        items.removeIf(item -> item.getProduk().getKode().equalsIgnoreCase(kodeProduk));
    }

    public double hitungSubtotal() {
        double total = 0;
        for (ItemKeranjang item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    @Override
    public BigDecimal hitungTotal() {
        return BigDecimal.valueOf(hitungSubtotal());
    }

    @Override
    public String getDeskripsi() {
        StringBuilder sb = new StringBuilder("Pembelian Produk (" + items.size() + " item): ");
        for (int i = 0; i < items.size(); i++) {
            ItemKeranjang item = items.get(i);
            sb.append(item.getProduk().getNama())
              .append(" x")
              .append(item.getJumlah());
            if (i < items.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    public void checkout() {
        if (sudahCheckout) {
            throw new IllegalStateException("Checkout gagal: keranjang sudah pernah di-checkout.");
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("Checkout gagal: keranjang masih kosong.");
        }

        for (ItemKeranjang item : items) {
            if (item.getJumlah() > item.getProduk().getStok()) {
                throw new IllegalStateException("Stok tidak mencukupi untuk produk: " + item.getProduk().getNama());
            }
        }

        for (ItemKeranjang item : items) {
            Produk p = item.getProduk();
            p.setStok(p.getStok() - item.getJumlah());
        }

        this.sudahCheckout = true;
    }

    @Override
    public boolean siapDitagih() {
        return sudahCheckout && !items.isEmpty() && !sudahDitagih;
    }

    @Override
    public void setSudahDitagih(boolean sudahDitagih) {
        this.sudahDitagih = sudahDitagih;
    }

    public List<ItemKeranjang> getItems() {
        return Collections.unmodifiableList(items);
    }

    public boolean isSudahCheckout() {
        return sudahCheckout;
    }

    public boolean isSudahDitagih() {
        return sudahDitagih;
    }
}
