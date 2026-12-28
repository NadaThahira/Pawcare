/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pawcare.keuangan;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 *
 * @author Jie
 */

public abstract class Pembayaran {

    protected String idPembayaran;
    protected String idInvoice;
    protected LocalDateTime tanggalBayar;
    protected BigDecimal jumlahBayar;
    protected String referensiPembayaran;

    /** Mengembalikan nilai yang sudah di-trim, atau melempar exception jika kosong. */
    protected static String wajibIsi(String nilai, String pesan) {
        if (nilai == null || nilai.isBlank()) {
            throw new IllegalArgumentException(pesan);
        }
        return nilai.trim();
    }

    public Pembayaran(
            String idPembayaran,
            String idInvoice,
            BigDecimal jumlahBayar,
            String referensiPembayaran) {

        this.idPembayaran = idPembayaran;
        this.idInvoice = idInvoice;
        this.jumlahBayar = jumlahBayar;
        this.referensiPembayaran = referensiPembayaran;
        this.tanggalBayar = LocalDateTime.now();
    }

    public String getIdPembayaran() {
        return idPembayaran;
    }

    public String getIdInvoice() {
        return idInvoice;
    }

    public LocalDateTime getTanggalBayar() {
        return tanggalBayar;
    }

    public BigDecimal getJumlahBayar() {
        return jumlahBayar;
    }

    public String getReferensiPembayaran() {
        return referensiPembayaran;
    }

    public abstract String getMetodePembayaran();
}
