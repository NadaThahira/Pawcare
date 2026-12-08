package com.pawcare.booking;

import com.pawcare.hewan.Hewan;
import com.pawcare.keuangan.Billable;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entitas pemesanan layanan grooming atau penitipan.
 * Mengimplementasikan Billable dari Modul E agar dapat ditagihkan ke Invoice.
 */
public class Booking implements Billable, Serializable {
    private static final long serialVersionUID = 1L;

    private String idBooking;
    private Hewan hewan;
    private Layanan layanan;
    private LocalDate tanggal;
    private int jumlah;
    private Staf petugas;
    private StatusBooking status;
    private boolean sudahDitagih;

    public Booking(String idBooking, Hewan hewan, Layanan layanan, LocalDate tanggal, int jumlah, Staf petugas) {
        if (idBooking == null || idBooking.isBlank()) {
            throw new IllegalArgumentException("ID booking tidak boleh kosong.");
        }
        if (hewan == null || layanan == null || tanggal == null) {
            throw new IllegalArgumentException("Hewan, layanan, dan tanggal wajib diisi.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah/hari layanan harus lebih dari nol.");
        }
        this.idBooking = idBooking.trim();
        this.hewan = hewan;
        this.layanan = layanan;
        this.tanggal = tanggal;
        this.jumlah = jumlah;
        this.petugas = petugas;
        this.status = StatusBooking.DIJADWALKAN;
        this.sudahDitagih = false;
    }

    void mulai() {
        if (this.status != StatusBooking.DIJADWALKAN) {
            throw new IllegalStateException("Booking hanya bisa dimulai jika berstatus DIJADWALKAN.");
        }
        this.status = StatusBooking.BERLANGSUNG;
    }

    void selesaikan() {
        if (this.status != StatusBooking.BERLANGSUNG) {
            throw new IllegalStateException("Booking hanya bisa diselesaikan jika berstatus BERLANGSUNG.");
        }
        this.status = StatusBooking.SELESAI;
    }

    void batalkan() {
        if (this.status != StatusBooking.DIJADWALKAN) {
            throw new IllegalStateException("Booking hanya bisa dibatalkan jika berstatus DIJADWALKAN.");
        }
        if (this.tanggal.isBefore(LocalDate.now())) {
            throw new IllegalStateException("Booking yang tanggalnya sudah lewat tidak dapat dibatalkan.");
        }
        this.status = StatusBooking.DIBATALKAN;
    }

    @Override
    public BigDecimal hitungTotal() {
        return BigDecimal.valueOf(layanan.hitungBiaya(hewan, jumlah));
    }

    @Override
    public String getDeskripsi() {
        return idBooking + " - " + layanan.getDeskripsi()
                + " (" + hewan.getNama() + ", " + jumlah + ")";
    }

    @Override
    public boolean siapDitagih() {
        return this.status == StatusBooking.SELESAI && !this.sudahDitagih;
    }

    @Override
    public void setSudahDitagih(boolean sudahDitagih) {
        this.sudahDitagih = sudahDitagih;
    }

    public String getIdBooking() {
        return idBooking;
    }

    public Hewan getHewan() {
        return hewan;
    }

    public Layanan getLayanan() {
        return layanan;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public int getJumlah() {
        return jumlah;
    }

    public Staf getPetugas() {
        return petugas;
    }

    public StatusBooking getStatus() {
        return status;
    }

    public boolean isSudahDitagih() {
        return sudahDitagih;
    }
}
