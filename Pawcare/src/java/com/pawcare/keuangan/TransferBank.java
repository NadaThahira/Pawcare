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
public class TransferBank extends Pembayaran {

    public TransferBank(
            String idPembayaran,
            String idInvoice,
            BigDecimal jumlahBayar,
            String referensiPembayaran) {

        super(
            idPembayaran,
            idInvoice,
            jumlahBayar,
            wajibIsi(referensiPembayaran, "Nomor referensi transfer bank wajib diisi.")
        );
    }

    @Override
    public String getMetodePembayaran() {
        return "Transfer Bank";
    }
}
