package com.pawcare.booking;

import com.pawcare.hewan.Hewan;
import com.pawcare.hewan.Kucing;
import com.pawcare.hewan.Pemilik;
import java.time.LocalDate;
import java.util.List;

/**
 * Kelas penguji mandiri untuk Modul B (Layanan & Booking).
 * Jalankan di NetBeans: klik kanan -> Run File (Shift + F6).
 */
public class TestModulB {
    public static void main(String[] args) {
        System.out.println("=== UJI MANDIRI MODUL B (PAWCARE) ===\n");

        Pemilik pemilik = new Pemilik("P001", "Salwa", "081234567890");
        Hewan moci = new Kucing("H001", "Moci", 12, 3.5, pemilik, true, false);
        Hewan milo = new Kucing("H002", "Milo", 8, 2.8, pemilik, false, false);

        Groomer groomer = new Groomer("S001", "Rani", "081200001111", "Pagi", "Senior");
        DokterHewan dokter = new DokterHewan("S002", "drh. Budi", "081200002222", "Pagi", "STR-001", "Hewan Kecil");

        KatalogLayanan katalog = new KatalogLayanan();
        Layanan groomingLengkap = new Grooming("L001", "Grooming Lengkap", 30000, "Lengkap");
        Layanan penitipanHarian = new Penitipan("L002", "Penitipan Reguler", 60000);
        katalog.tambahLayanan(groomingLengkap);
        katalog.tambahLayanan(penitipanHarian);

        BookingService service = new BookingService(katalog);
        LocalDate besok = LocalDate.now().plusDays(1);

        Booking b1 = service.buatBooking(moci, groomingLengkap, besok, 1, groomer);
        Booking b2 = service.buatBooking(milo, penitipanHarian, besok, 3, dokter);
        System.out.println("[OK] Booking 1: " + b1.getDeskripsi() + " | Total: Rp" + b1.hitungTotal());
        System.out.println("[OK] Booking 2: " + b2.getDeskripsi() + " | Total: Rp" + b2.hitungTotal());

        try {
            service.buatBooking(moci, penitipanHarian, besok, 2, groomer);
            System.out.println("[GAGAL] Seharusnya Groomer ditolak untuk Penitipan!");
        } catch (IllegalArgumentException e) {
            System.out.println("[OK] Validasi petugas berhasil: " + e.getMessage());
        }

        service.ubahStatus(b1.getIdBooking(), StatusBooking.BERLANGSUNG);
        service.ubahStatus(b1.getIdBooking(), StatusBooking.SELESAI);
        System.out.println("[OK] Status b1: " + b1.getStatus() + " | siapDitagih = " + b1.siapDitagih());
        b1.setSudahDitagih(true);
        System.out.println("[OK] Setelah ditagih, siapDitagih = " + b1.siapDitagih());

        Booking bBatal = service.buatBooking(milo, groomingLengkap, besok, 1);
        service.ubahStatus(bBatal.getIdBooking(), StatusBooking.DIBATALKAN);
        System.out.println("[OK] Status bBatal: " + bBatal.getStatus());

        LocalDate lusa = LocalDate.now().plusDays(2);
        for (int i = 1; i <= 5; i++) {
            service.buatBooking(moci, groomingLengkap, lusa, 1, groomer);
        }
        System.out.println("[OK] 5 booking aktif untuk " + groomer.getNama() + " pada " + lusa + " berhasil dibuat.");

        try {
            service.buatBooking(moci, groomingLengkap, lusa, 1, groomer);
            System.out.println("[GAGAL] Booking ke-6 seharusnya ditolak!");
        } catch (IllegalStateException e) {
            System.out.println("[OK] Booking ke-6 berhasil ditolak: " + e.getMessage());
        }

        List<Booking> jadwalLusa = service.getJadwalHarian(lusa);
        System.out.println("[OK] Jumlah booking pada " + lusa + ": " + jadwalLusa.size());
        System.out.println("\n=== SEMUA SKENARIO UJI MODUL B SELESAI ===");
    }
}
