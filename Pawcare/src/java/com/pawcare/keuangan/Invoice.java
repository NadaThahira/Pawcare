/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pawcare.keuangan;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 *
 * @author Jie
 */

public class Invoice {

    private String idInvoice;
    private String nomorInvoice;
    private String idPemilik;
    private LocalDate tanggalInvoice;
    private BigDecimal totalTagihan;
    private StatusInvoice statusPembayaran;

    public Invoice(
            String idInvoice,
            String nomorInvoice,
            String idPemilik,
            LocalDate tanggalInvoice,
            BigDecimal totalTagihan) {

        this.idInvoice = idInvoice;
        this.nomorInvoice = nomorInvoice;
        this.idPemilik = idPemilik;
        this.tanggalInvoice = tanggalInvoice;
        this.totalTagihan = totalTagihan;
        this.statusPembayaran = StatusInvoice.BELUM_LUNAS;
    }

    public String getIdInvoice() {
        return idInvoice;
    }

    public String getNomorInvoice() {
        return nomorInvoice;
    }

    public String getIdPemilik() {
        return idPemilik;
    }

    public LocalDate getTanggalInvoice() {
        return tanggalInvoice;
    }

    public BigDecimal getTotalTagihan() {
        return totalTagihan;
    }

    public StatusInvoice getStatusPembayaran() {
        return statusPembayaran;
    }

    public void setStatusPembayaran(StatusInvoice statusPembayaran) {
        this.statusPembayaran = statusPembayaran;
    }
}