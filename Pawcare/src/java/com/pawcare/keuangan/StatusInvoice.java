/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package com.pawcare.keuangan;

/**
 *
 * @author Jie
 */

public enum StatusInvoice {
    BELUM_LUNAS("Belum Lunas"),
    LUNAS("Lunas"),
    DIBATALKAN("Dibatalkan");

    private final String nilaiDatabase;

    StatusInvoice(String nilaiDatabase) {
        this.nilaiDatabase = nilaiDatabase;
    }

    public String getNilaiDatabase() {
        return nilaiDatabase;
    }

    public static StatusInvoice fromDatabase(String nilai) {
        for (StatusInvoice status : values()) {
            if (status.nilaiDatabase.equalsIgnoreCase(nilai)) {
                return status;
            }
        }

        throw new IllegalArgumentException(
            "Status invoice tidak dikenal: " + nilai
        );
    }
}