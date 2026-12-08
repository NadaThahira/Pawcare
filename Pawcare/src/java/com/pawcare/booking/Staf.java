package com.pawcare.booking;

import com.pawcare.hewan.Orang;

import java.io.Serializable;

/**
 * Kelas abstrak induk untuk petugas pet shop (Groomer dan DokterHewan).
 * Mewarisi Orang dari Modul A.
 */
public abstract class Staf extends Orang implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String shift;
    protected boolean aktif;

    protected Staf(String id, String nama, String noHp, String shift) {
        super(id, nama, noHp);
        if (shift == null || shift.isBlank()) {
            throw new IllegalArgumentException("Shift staf tidak boleh kosong.");
        }
        this.shift = shift.trim();
        this.aktif = true;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public void setShift(String shift) {
        if (shift == null || shift.isBlank()) {
            throw new IllegalArgumentException("Shift staf tidak boleh kosong.");
        }
        this.shift = shift.trim();
    }

    public String getShift() {
        return shift;
    }

    public abstract boolean bolehMenangani(Layanan layanan);
}
