package com.pawcare.rekam;

import com.pawcare.booking.Staf;
import java.time.LocalDate;

/** Catatan pemeriksaan yang ditambahkan langsung oleh dokter hewan. */
public class CatatanPemeriksaan extends CatatanMedis {

    private static final long serialVersionUID = 1L;

    private String diagnosis;
    private String resep;
    private double beratKg;

    public CatatanPemeriksaan(String id, LocalDate tanggal, String keterangan, Staf petugas,
                              String diagnosis, String resep, double beratKg) {
        super(id, tanggal, keterangan, petugas);
        if (diagnosis == null || diagnosis.isBlank()) {
            throw new IllegalArgumentException("Diagnosis tidak boleh kosong.");
        }
        if (beratKg <= 0) {
            throw new IllegalArgumentException("Berat hewan harus lebih dari nol.");
        }
        this.diagnosis = diagnosis.trim();
        this.resep = (resep == null) ? "" : resep.trim();
        this.beratKg = beratKg;
    }

    @Override
    public String getTipe() {
        return "Pemeriksaan";
    }

    @Override
    public String ringkasan() {
        return "Diagnosis: " + diagnosis
                + " | Resep: " + (resep.isEmpty() ? "-" : resep)
                + " | Berat: " + beratKg + " kg";
    }
}
