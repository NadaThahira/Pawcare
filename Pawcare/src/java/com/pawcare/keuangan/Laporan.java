/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.pawcare.keuangan;

import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author Jie
 */

public interface Laporan {

    String getJudul();

    List<LaporanTransaksi> generate(
        LocalDate tanggalMulai,
        LocalDate tanggalAkhir
    );
}
