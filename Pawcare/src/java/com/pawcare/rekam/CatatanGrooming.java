package com.pawcare.rekam;

import com.pawcare.booking.Staf;
import java.time.LocalDate;

/** Catatan kondisi hewan setelah grooming selesai. */
public class CatatanGrooming extends CatatanMedis {

    private static final long serialVersionUID = 1L;

    private String kondisiKulit;
    private boolean adaKutu;

    public CatatanGrooming(String id, LocalDate tanggal, String keterangan, Staf petugas,
                           String kondisiKulit, boolean adaKutu) {
        super(id, tanggal, keterangan, petugas);
        if (kondisiKulit == null || kondisiKulit.isBlank()) {
            throw new IllegalArgumentException("Kondisi kulit tidak boleh kosong.");
        }
        this.kondisiKulit = kondisiKulit.trim();
        this.adaKutu = adaKutu;
    }

    @Override
    public String getTipe() {
        return "Grooming";
    }

    @Override
    public String ringkasan() {
        return "Kondisi kulit: " + kondisiKulit + " | Kutu: " + (adaKutu ? "ada" : "tidak ada");
    }
}
