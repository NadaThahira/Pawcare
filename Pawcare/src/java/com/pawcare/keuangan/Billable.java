/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.pawcare.keuangan;

import java.math.BigDecimal;
/**
 *
 * @author Jie
 */

public interface Billable {
    BigDecimal hitungTotal();
    String getDeskripsi();
    boolean siapDitagih();
    void setSudahDitagih(boolean status);
}