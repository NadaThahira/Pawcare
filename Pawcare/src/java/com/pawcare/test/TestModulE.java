package com.pawcare.test;

import com.pawcare.keuangan.Invoice;
import com.pawcare.keuangan.QRIS;
import com.pawcare.keuangan.Tunai;
import com.pawcare.keuangan.TransferBank;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Pengujian mandiri Modul E (Pembayaran, Invoice, dan Laporan).
 * Tidak memerlukan koneksi database: hanya menguji logika di kelas pembayaran dan invoice.
 */
public class TestModulE {

    private static int lulus = 0;
    private static int gagal = 0;

    public static void main(String[] args) {
        System.out.println("=== PENGUJIAN MANDIRI MODUL E (PEMBAYARAN, INVOICE, LAPORAN) ===\n");

        ujiInvoiceBaru();
        ujiTunaiKembalian();
        ujiTunaiUangKurang();
        ujiQrisReferensiKosong();
        ujiQrisReferensiValid();
        ujiTransferReferensiKosong();

        System.out.println("\nHasil: " + lulus + " lulus, " + gagal + " gagal");
    }

    private static void ujiInvoiceBaru() {
        Invoice inv = new Invoice("INV001", "NO-001", "P001",
                LocalDate.of(2026, 12, 29), new BigDecimal("45000"));
        cek("Invoice baru menyimpan total tagihan",
                inv.getTotalTagihan().compareTo(new BigDecimal("45000")) == 0);
    }

    private static void ujiTunaiKembalian() {
        Tunai t = new Tunai("PAY001", "INV001", new BigDecimal("45000"));
        BigDecimal kembali = t.hitungKembalian(new BigDecimal("50000"));
        cek("Tunai menghitung kembalian 50000 - 45000 = 5000",
                kembali.compareTo(new BigDecimal("5000")) == 0);
    }

    private static void ujiTunaiUangKurang() {
        Tunai t = new Tunai("PAY002", "INV001", new BigDecimal("45000"));
        cek("Tunai menolak uang diterima yang kurang dari total",
                lemparIllegalArgument(() -> t.hitungKembalian(new BigDecimal("40000"))));
        cek("Tunai menolak uang diterima kosong (null)",
                lemparIllegalArgument(() -> t.hitungKembalian(null)));
    }

    private static void ujiQrisReferensiKosong() {
        cek("QRIS menolak kode referensi kosong",
                lemparIllegalArgument(() -> new QRIS("PAY003", "INV001", new BigDecimal("45000"), "   ")));
        cek("QRIS menolak kode referensi null",
                lemparIllegalArgument(() -> new QRIS("PAY004", "INV001", new BigDecimal("45000"), null)));
    }

    private static void ujiQrisReferensiValid() {
        QRIS q = new QRIS("PAY005", "INV001", new BigDecimal("45000"), " REF-123 ");
        cek("QRIS menyimpan kode referensi yang sudah di-trim",
                "REF-123".equals(q.getReferensiPembayaran()));
    }

    private static void ujiTransferReferensiKosong() {
        cek("Transfer bank menolak nomor referensi kosong",
                lemparIllegalArgument(() -> new TransferBank("PAY006", "INV001",
                        new BigDecimal("45000"), "")));
    }

    // ----- utilitas -----

    private static boolean lemparIllegalArgument(Runnable aksi) {
        try {
            aksi.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    private static void cek(String keterangan, boolean kondisi) {
        if (kondisi) {
            lulus++;
            System.out.println("[OK]    " + keterangan);
        } else {
            gagal++;
            System.out.println("[GAGAL] " + keterangan);
        }
    }
}
