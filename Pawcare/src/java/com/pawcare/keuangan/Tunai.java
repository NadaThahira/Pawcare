/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pawcare.keuangan;

import java.math.BigDecimal;

/**
 *
 * @author Jie
 */

public class Tunai extends Pembayaran {

    public Tunai(
            String idPembayaran,
            String idInvoice,
            BigDecimal jumlahBayar) {

        super(idPembayaran, idInvoice, jumlahBayar, null);
    }

    @Override
    public String getMetodePembayaran() {
        return "Tunai";
    }

    public BigDecimal hitungKembalian(BigDecimal uangDiterima) {
        return uangDiterima.subtract(jumlahBayar);
    }
}