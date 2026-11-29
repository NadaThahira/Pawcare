[README.md](https://github.com/user-attachments/files/35578808/README.md)
<p align="center">
  <img src="assets/pawcare-title.svg" alt="PawCare - Sistem Manajemen Pet Shop, Grooming dan Penitipan Hewan" width="700">
</p>

Tugas Besar mata kuliah Pemrograman Berorientasi Objek (PBO)
S1 Data Sains, Fakultas Informatika, Universitas Telkom, 2026

---

## Deskripsi

PawCare adalah aplikasi Java yang membantu staf pet shop mengelola data pemilik dan hewan, booking grooming dan penitipan, stok serta checkout produk, rekam kesehatan, pembayaran dan invoice, serta laporan transaksi dalam satu tempat.

Proyek ini dibuat untuk menerapkan konsep pemrograman berorientasi objek, yaitu inheritance, abstract class, interface, polymorphism, encapsulation, serta composition dan aggregation.

## Anggota Kelompok (Kelompok 8)

| Nama | NIM | Modul | Fitur |
|---|---|---|---|
| Mutiara Zahra | 103052400010 | A. Data Pemilik & Hewan | F01 |
| Salwa Nabilah Nur Bahri | 103052400013 | B. Layanan & Booking | F02 |
| Nada Thahira Sosa | 103052400049 | C. Produk, Stok & Checkout | F03 |
| Nayma Najely | 103052430004 | D. Rekam Kesehatan | F04 |
| Jihan Fauziah Rahmah | 103052430010 | E. Pembayaran, Invoice & Laporan | F05, F06 |

## Fitur Utama

1. **Data pemilik dan hewan:** tambah, lihat, ubah, cari, dan hapus data pemilik serta hewan (kucing dan anjing) dengan validasi dasar.
2. **Booking grooming dan penitipan:** pencatatan booking berdasarkan hewan, layanan, tanggal, dan status, beserta tampilan jadwal.
3. **Produk, stok, dan checkout:** pengelolaan produk dan stok, keranjang belanja, serta pengurangan stok setelah checkout.
4. **Rekam kesehatan hewan:** riwayat catatan pemeriksaan dan catatan kondisi setelah grooming untuk setiap hewan.
5. **Pembayaran dan invoice:** penggabungan tagihan booking dan produk ke dalam invoice, dengan pembayaran tunai, QRIS, atau transfer bank.
6. **Laporan transaksi:** ringkasan transaksi dan pendapatan pada periode tertentu.

## Pembagian Modul dan Kelas

| Modul | Kelas utama |
|---|---|
| A. Data Pemilik & Hewan | `Orang`, `Pemilik`, `Hewan`, `Kucing`, `Anjing`, `HewanService`, `FileStorage`, `DataAplikasi` |
| B. Layanan & Booking | `Staf`, `Groomer`, `DokterHewan`, `Layanan`, `Grooming`, `Penitipan`, `Booking`, `BookingService`, `KatalogLayanan`, `StatusBooking` |
| C. Produk, Stok & Checkout | `Produk`, `ProdukMakanan`, `Aksesoris`, `ObatVitamin`, `ItemKeranjang`, `Keranjang`, `ProdukRepository` |
| D. Rekam Kesehatan | `CatatanMedis`, `CatatanPemeriksaan`, `CatatanGrooming`, `RekamKesehatan`, `RekamKesehatanService` |
| E. Pembayaran, Invoice & Laporan | `Billable`, `Pembayaran`, `Tunai`, `QRIS`, `TransferBank`, `Invoice`, `Laporan`, `LaporanTransaksi`, `KeuanganService`, `StatusInvoice` |

Rincian atribut, method, dan relasi setiap kelas ada pada dokumen proposal dan class diagram kelompok.

## Penerapan Konsep OOP

| Konsep | Contoh di PawCare |
|---|---|
| Inheritance | `Orang` → `Pemilik`, `Staf`; `Hewan` → `Kucing`, `Anjing`; `Layanan` → `Grooming`, `Penitipan`; `Pembayaran` → `Tunai`, `QRIS`, `TransferBank` |
| Abstract class | `Orang`, `Hewan`, `Layanan`, `Produk`, `CatatanMedis`, `Pembayaran` |
| Interface | `Billable`, `Laporan` |
| Polymorphism | `hitungBiayaGroomingDasar()`, `hitungBiaya()`, `proses()`, `ringkasan()` |
| Encapsulation | Atribut `private`/`protected` dengan getter dan validasi |
| Composition & Aggregation | `Keranjang` – `ItemKeranjang`, `RekamKesehatan` – `CatatanMedis`, `Pemilik` – `Hewan` |

## Teknologi

- Bahasa pemrograman: Java
- Proyek: NetBeans (Ant)
- Version control: Git dan GitHub

## Struktur Repositori

```
Pawcare/
├── Database/      # skrip database
├── lib/           # library pendukung
├── nbproject/     # konfigurasi proyek NetBeans
├── src/
│   ├── conf/
│   └── java/com/pawcare/
│       ├── config/    # konfigurasi koneksi
│       └── rekam/     # Modul D: Rekam Kesehatan
├── web/
└── build.xml
```

Struktur ini akan bertambah seiring modul-modul lain digabungkan.

## Alur Kerja Tim

- `main` berisi kode yang sudah digabungkan dan disetujui kelompok.
- Setiap anggota mengerjakan modulnya di branch masing-masing (`Mutiara`, `Salwa`, `Nada`, `Nayma`, `Jihan`).
- Perubahan digabungkan ke `main` melalui pull request.
