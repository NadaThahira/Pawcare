package com.pawcare.booking;

import com.pawcare.hewan.Hewan;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Mengelola pembuatan booking, validasi bentrok jadwal petugas,
 * transisi status booking, dan pencarian jadwal.
 */
public class BookingService implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int MAKS_BOOKING_HARIAN_PETUGAS = 5;

    private List<Booking> daftarBooking;
    private KatalogLayanan katalog;
    private int counter;

    public BookingService(KatalogLayanan katalog) {
        if (katalog == null) {
            throw new IllegalArgumentException("KatalogLayanan tidak boleh null.");
        }
        this.daftarBooking = new ArrayList<>();
        this.katalog = katalog;
        this.counter = 0;
    }

    public Booking buatBooking(Hewan hewan, Layanan layanan, LocalDate tanggal, int jumlah, Staf petugas) {
        if (hewan == null || layanan == null || tanggal == null) {
            throw new IllegalArgumentException("Hewan, layanan, dan tanggal harus diisi.");
        }
        if (tanggal.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Tanggal booking tidak boleh sudah lewat.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah layanan/hari harus lebih dari nol.");
        }

        if (petugas != null) {
            if (!petugas.isAktif()) {
                throw new IllegalStateException("Petugas sedang tidak aktif.");
            }
            if (!petugas.bolehMenangani(layanan)) {
                throw new IllegalArgumentException(
                        petugas.getPeran() + " tidak berwenang menangani layanan " + layanan.getNama() + ".");
            }
            if (adaBentrok(petugas, tanggal)) {
                throw new IllegalStateException(
                        "Jadwal petugas penuh (maksimal " + MAKS_BOOKING_HARIAN_PETUGAS + " booking aktif pada tanggal tersebut).");
            }
        }

        counter++;
        String idBooking = String.format("B%03d", counter);
        Booking booking = new Booking(idBooking, hewan, layanan, tanggal, jumlah, petugas);
        daftarBooking.add(booking);
        return booking;
    }

    public Booking buatBooking(Hewan hewan, Layanan layanan, LocalDate tanggal, int jumlah) {
        return buatBooking(hewan, layanan, tanggal, jumlah, null);
    }

    public boolean adaBentrok(Staf petugas, LocalDate tanggal) {
        if (petugas == null || tanggal == null) {
            return false;
        }
        int jumlahAktif = 0;
        for (Booking b : daftarBooking) {
            boolean petugasSama = b.getPetugas() != null
                    && b.getPetugas().getId().equals(petugas.getId());
            boolean tanggalSama = b.getTanggal().equals(tanggal);
            boolean statusAktif = b.getStatus() == StatusBooking.DIJADWALKAN
                    || b.getStatus() == StatusBooking.BERLANGSUNG;

            if (petugasSama && tanggalSama && statusAktif) {
                jumlahAktif++;
            }
        }
        return jumlahAktif >= MAKS_BOOKING_HARIAN_PETUGAS;
    }

    public void ubahStatus(String idBooking, StatusBooking statusBaru) {
        if (idBooking == null || statusBaru == null) {
            throw new IllegalArgumentException("ID booking dan status baru wajib diisi.");
        }
        Booking target = cariById(idBooking);
        if (target == null) {
            throw new IllegalArgumentException("Booking dengan ID " + idBooking + " tidak ditemukan.");
        }

        switch (statusBaru) {
            case BERLANGSUNG:
                target.mulai();
                break;
            case SELESAI:
                target.selesaikan();
                break;
            case DIBATALKAN:
                target.batalkan();
                break;
            case DIJADWALKAN:
                throw new IllegalStateException("Status tidak dapat dikembalikan ke DIJADWALKAN.");
        }
    }

    public List<Booking> getJadwalHarian(LocalDate tanggal) {
        List<Booking> hasil = new ArrayList<>();
        if (tanggal == null) {
            return hasil;
        }
        for (Booking b : daftarBooking) {
            if (b.getTanggal().equals(tanggal)) {
                hasil.add(b);
            }
        }
        return hasil;
    }

    public List<Booking> getByStatus(StatusBooking status) {
        List<Booking> hasil = new ArrayList<>();
        if (status == null) {
            return hasil;
        }
        for (Booking b : daftarBooking) {
            if (b.getStatus() == status) {
                hasil.add(b);
            }
        }
        return hasil;
    }

    public List<Booking> getByHewan(String idHewan) {
        List<Booking> hasil = new ArrayList<>();
        if (idHewan == null) {
            return hasil;
        }
        for (Booking b : daftarBooking) {
            if (b.getHewan().getId().equals(idHewan)) {
                hasil.add(b);
            }
        }
        return hasil;
    }

    public KatalogLayanan getKatalog() {
        return katalog;
    }

    private Booking cariById(String idBooking) {
        for (Booking b : daftarBooking) {
            if (b.getIdBooking().equalsIgnoreCase(idBooking.trim())) {
                return b;
            }
        }
        return null;
    }
}
