package com.pawcare.rekam;

import com.pawcare.hewan.Hewan;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Rekam kesehatan satu hewan. Catatan dibuat di luar lalu dimasukkan
 * lewat tambahCatatan() (agregasi).
 */
public class RekamKesehatan implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private Hewan hewan;
    private List<CatatanMedis> daftarCatatan;

    public RekamKesehatan(String id, Hewan hewan) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID rekam tidak boleh kosong.");
        }
        if (hewan == null) {
            throw new IllegalArgumentException("Hewan wajib diisi.");
        }
        this.id = id;
        this.hewan = hewan;
        this.daftarCatatan = new ArrayList<>();
    }

    public void tambahCatatan(CatatanMedis catatan) {
        if (catatan == null) {
            throw new IllegalArgumentException("Catatan tidak boleh null.");
        }
        daftarCatatan.add(catatan);
    }

    /** Riwayat diurutkan dari tanggal terbaru ke terlama. */
    public List<CatatanMedis> getRiwayat() {
        List<CatatanMedis> hasil = new ArrayList<>(daftarCatatan);
        hasil.sort(Comparator.comparing(CatatanMedis::getTanggal).reversed());
        return Collections.unmodifiableList(hasil);
    }

    /** Filter riwayat berdasarkan tipe, misalnya "Pemeriksaan" atau "Grooming". */
    public List<CatatanMedis> getRiwayatByTipe(String tipe) {
        List<CatatanMedis> hasil = new ArrayList<>();
        for (CatatanMedis c : getRiwayat()) {
            if (c.getTipe().equalsIgnoreCase(tipe)) {
                hasil.add(c);
            }
        }
        return hasil;
    }
}
