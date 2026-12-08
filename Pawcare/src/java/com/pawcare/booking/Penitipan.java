package com.pawcare.booking;

import com.pawcare.hewan.Hewan;

/**
 * Layanan penitipan hewan (dihitung per hari).
 * Sesuai proposal, tidak memiliki atribut tambahan selain milik Layanan.
 */
public class Penitipan extends Layanan {
    private static final long serialVersionUID = 1L;

    public Penitipan(String kode, String nama, double hargaDasar) {
        super(kode, nama, hargaDasar);
    }

    @Override
    public double hitungBiaya(Hewan hewan, int jumlahHari) {
        if (hewan == null) {
            throw new IllegalArgumentException("Hewan tidak boleh null.");
        }
        if (jumlahHari <= 0) {
            throw new IllegalArgumentException("Jumlah hari penitipan harus lebih dari nol.");
        }
        return hargaDasar * jumlahHari;
    }

    @Override
    public int getDurasiMenit() {
        return 1440;
    }
}
