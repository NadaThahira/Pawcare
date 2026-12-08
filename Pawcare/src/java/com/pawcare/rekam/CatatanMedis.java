package com.pawcare.rekam;

import com.pawcare.booking.Staf;
import java.io.Serializable;
import java.time.LocalDate;

/*
 * Kelas induk (abstract) untuk semua catatan kesehatan hewan.
 * Dipakai oleh CatatanPemeriksaan dan CatatanGrooming.
 */
public abstract class CatatanMedis implements Serializable {

    private static final long serialVersionUID = 1L;

    protected String id;
    protected LocalDate tanggal;
    protected String keterangan;
    protected Staf petugas;

    protected CatatanMedis(String id, LocalDate tanggal, String keterangan, Staf petugas) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID catatan tidak boleh kosong.");
        }
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal catatan wajib diisi.");
        }
        if (tanggal.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Tanggal catatan tidak boleh di masa depan.");
        }
        if (petugas == null) {
            throw new IllegalArgumentException("Petugas pencatat wajib diisi.");
        }
        this.id = id.trim();
        this.tanggal = tanggal;
        this.keterangan = (keterangan == null) ? "" : keterangan.trim();
        this.petugas = petugas;
    }

    /* Jenis catatan, misalnya "Pemeriksaan" atau "Grooming". */
    public abstract String getTipe();

    /* Ringkasan satu baris untuk ditampilkan di riwayat. */
    public abstract String ringkasan();

    public String getId() { return id; }
    public LocalDate getTanggal() { return tanggal; }
    public String getKeterangan() { return keterangan; }
    public Staf getPetugas() { return petugas; }
}
