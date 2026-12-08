/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pawcare.test;

import com.pawcare.produk.Aksesoris;
import com.pawcare.produk.ProdukRepository;
import com.pawcare.produk.ProdukMakanan;
import com.pawcare.produk.ObatVitamin;
import com.pawcare.produk.Keranjang;
import com.pawcare.produk.Produk;
import java.util.List;
/**
 *
 * @author hp
 */
public class TestModulC {
    public static void main(String[] args) {
        System.out.println("=== MULAI PENGUJIAN MANDIRI MODUL C (PRODUK & CHECKOUT) ===\n");

        // 1. UJI TAMBAH, UBAH, CARI, DAN HAPUS PRODUK
        System.out.println("--- [Test 1] CRUD & Pencarian Produk ---");
        ProdukRepository repo = new ProdukRepository();

        Produk p1 = new ProdukMakanan("PRD01", "Royal Canin Hair & Skin 2kg", 250000, 10, "Kucing");
        Produk p2 = new Aksesoris("PRD02", "Kalung Lonceng Nylon", 35000, 5, "Nylon", "S");
        Produk p3 = new ObatVitamin("PRD03", "Vitamin Bulu NutriPlus", 120000, 3, "2x sehari 1 sdt", false);
        Produk p4 = new Aksesoris("PRD04", "Produk Sementara", 10000, 2, "Plastik", "M");

        repo.tambahProduk(p1);
        repo.tambahProduk(p2);
        repo.tambahProduk(p3);
        repo.tambahProduk(p4);
        System.out.println("Jumlah produk setelah ditambah: " + repo.getSemua().size() + " (Harapan: 4)");

        boolean statusUbah = repo.ubahProduk("PRD02", "Kalung Lonceng Premium", 40000);
        System.out.println("Ubah PRD02 berhasil? " + statusUbah + " | Nama baru: " + repo.cariByKode("PRD02").getNama() + " | Harga baru: " + repo.cariByKode("PRD02").getHarga());

        List<Produk> hasilCari = repo.cariProduk("kalung");
        System.out.println("Hasil pencarian 'kalung': " + hasilCari.size() + " produk ditemukan");

        boolean statusHapus = repo.hapusProduk("PRD04");
        System.out.println("Hapus PRD04 berhasil? " + statusHapus + " | Sisa produk di katalog: " + repo.getSemua().size() + "\n");

        // 2. UJI TAMBAH ITEM KE KERANJANG & VALIDASI STOK MELEBIHI BATAS
        System.out.println("--- [Test 2] Keranjang & Penolakan Stok Berlebih ---");
        Keranjang keranjang = new Keranjang();
        keranjang.tambahItem(p1, 2); // 2 x 250.000 = 500.000
        keranjang.tambahItem(p2, 1); // 1 x 40.000  = 40.000
        System.out.println("Subtotal keranjang saat ini: Rp" + keranjang.hitungSubtotal() + " (Harapan: Rp540000.0)");

        try {
            System.out.println("Mencoba menambah PRD03 sebanyak 5 (stok hanya 3)...");
            keranjang.tambahItem(p3, 5);
            System.out.println("GAGAL UJI: Seharusnya menolak pembelian melebihi stok!");
        } catch (IllegalArgumentException e) {
            System.out.println("BERHASIL DITOLAK: " + e.getMessage());
        }
        System.out.println("Status siapDitagih sebelum checkout: " + keranjang.siapDitagih() + " (Harapan: false)\n");

        // 3. UJI CHECKOUT & PENGURANGAN STOK OTOMATIS
        System.out.println("--- [Test 3] Checkout & Pengurangan Stok ---");
        System.out.println("Stok PRD01 sebelum checkout: " + p1.getStok() + " | Stok PRD02 sebelum checkout: " + p2.getStok());
        keranjang.checkout();
        System.out.println("Checkout berhasil!");
        System.out.println("Stok PRD01 setelah checkout: " + p1.getStok() + " (Harapan: 8)");
        System.out.println("Stok PRD02 setelah checkout: " + p2.getStok() + " (Harapan: 4)");
        System.out.println("Deskripsi Billable: " + keranjang.getDeskripsi());
        System.out.println("Total Billable: Rp" + keranjang.hitungTotal());
        System.out.println("Status siapDitagih setelah checkout: " + keranjang.siapDitagih() + " (Harapan: true)\n");

        // 4. UJI PENOLAKAN DOUBLE CHECKOUT & PENAGIHAN GANDA
        System.out.println("--- [Test 4] Penolakan Double Checkout & Penagihan Ganda ---");
        try {
            keranjang.checkout();
            System.out.println("GAGAL UJI: Seharusnya tidak bisa checkout dua kali!");
        } catch (IllegalStateException e) {
            System.out.println("BERHASIL DITOLAK (Double Checkout): " + e.getMessage());
        }

        keranjang.setSudahDitagih(true);
        System.out.println("Status siapDitagih setelah masuk Invoice: " + keranjang.siapDitagih() + " (Harapan: false)\n");

        System.out.println("=== SEMUA SKENARIO UJI MODUL C SELESAI ===");
    }
}
