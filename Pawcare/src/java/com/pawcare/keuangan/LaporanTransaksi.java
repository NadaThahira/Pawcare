/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.pawcare.keuangan;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
 
/**
 *
 * @author Jie
 */
     
public class LaporanTransaksi implements Laporan {

    private KeuanganService keuanganService;

    private String idInvoice;
    private String nomorInvoice;
    private LocalDate tanggalInvoice;
    private String idPemilik;
    private String namaPemilik;
    private BigDecimal totalTagihan;
    private String statusPembayaran;
    private String metodePembayaran;
    private LocalDateTime tanggalBayar;
    private BigDecimal jumlahBayar;

    /** Constructor untuk laporan: data diambil lewat KeuanganService. */
    public LaporanTransaksi(KeuanganService keuanganService) {
        this.keuanganService = keuanganService;
    }

    /** Constructor untuk satu baris hasil query. */
    public LaporanTransaksi(
            String idInvoice,
            String nomorInvoice,
            LocalDate tanggalInvoice,
            String idPemilik,
            String namaPemilik,
            BigDecimal totalTagihan,
            String statusPembayaran,
            String metodePembayaran,
            LocalDateTime tanggalBayar,
            BigDecimal jumlahBayar) {

        this.idInvoice = idInvoice;
        this.nomorInvoice = nomorInvoice;
        this.tanggalInvoice = tanggalInvoice;
        this.idPemilik = idPemilik;
        this.namaPemilik = namaPemilik;
        this.totalTagihan = totalTagihan;
        this.statusPembayaran = statusPembayaran;
        this.metodePembayaran = metodePembayaran;
        this.tanggalBayar = tanggalBayar;
        this.jumlahBayar = jumlahBayar;
    }

    @Override
    public String getJudul() {
        return "Laporan Transaksi";
    }

    @Override
    public List<LaporanTransaksi> generate(LocalDate tanggalMulai, LocalDate tanggalAkhir) {
        if (keuanganService == null) {
            throw new IllegalStateException(
                    "LaporanTransaksi ini adalah baris data, bukan laporan. "
                    + "Gunakan constructor dengan KeuanganService.");
        }
        try {
            return keuanganService.ambilLaporan(tanggalMulai, tanggalAkhir);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Gagal mengambil laporan transaksi: " + e.getMessage(), e);
        }
    }

    public String getIdInvoice() {
        return idInvoice;
    }

    public String getNomorInvoice() {
        return nomorInvoice;
    }

    public LocalDate getTanggalInvoice() {
        return tanggalInvoice;
    }

    public String getIdPemilik() {
        return idPemilik;
    }

    public String getNamaPemilik() {
        return namaPemilik;
    }

    public BigDecimal getTotalTagihan() {
        return totalTagihan;
    }

    public String getStatusPembayaran() {
        return statusPembayaran;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public LocalDateTime getTanggalBayar() {
        return tanggalBayar;
    }

    public BigDecimal getJumlahBayar() {
        return jumlahBayar;
    }
}
