package com.pawcare.booking;

import com.pawcare.config.DatabaseConnection;
import com.pawcare.hewan.Anjing;
import com.pawcare.hewan.Hewan;
import com.pawcare.hewan.Kucing;
import com.pawcare.hewan.Pemilik;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Kelas JDBC / Data Access Object (DAO) untuk Modul B (Layanan & Booking).
 * Terhubung ke database pawcare_db melalui com.pawcare.config.DatabaseConnection.
 */
public class BookingDAO {

    /**
     * Mengisi data contoh awal ke tabel pemilik, hewan, layanan, dan dokter_hewan
     * jika tabel-tabel tersebut masih kosong agar form booking langsung bisa diuji.
     */
    public void seedDataContohJikaKosong() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // 1. Seed pemilik jika kosong
            if (hitungBaris(conn, "pemilik") == 0) {
                String sql = "INSERT INTO pemilik (id_pemilik, nama_pemilik, no_telepon, email, alamat) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, "P001");
                    ps.setString(2, "Salwa Nabilah");
                    ps.setString(3, "081234567890");
                    ps.setString(4, "salwa@pawcare.local");
                    ps.setString(5, "Bandung");
                    ps.executeUpdate();
                }
            }

            // 2. Seed hewan jika kosong
            if (hitungBaris(conn, "hewan") == 0) {
                String sql = "INSERT INTO hewan (id_hewan, id_pemilik, nama_hewan, jenis_hewan, ras, jenis_kelamin, berat_kg, catatan_khusus) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, "H001");
                    ps.setString(2, "P001");
                    ps.setString(3, "Moci");
                    ps.setString(4, "Kucing");
                    ps.setString(5, "Persia");
                    ps.setString(6, "Betina");
                    ps.setDouble(7, 3.5);
                    ps.setString(8, "Bulu panjang");
                    ps.executeUpdate();

                    ps.setString(1, "H002");
                    ps.setString(2, "P001");
                    ps.setString(3, "Milo");
                    ps.setString(4, "Anjing");
                    ps.setString(5, "Poodle");
                    ps.setString(6, "Jantan");
                    ps.setDouble(7, 5.2);
                    ps.setString(8, "Aktif");
                    ps.executeUpdate();
                }
            }

            // 3. Seed layanan jika kosong
            if (hitungBaris(conn, "layanan") == 0) {
                String sql = "INSERT INTO layanan (id_layanan, nama_layanan, kategori_layanan, deskripsi, harga, durasi_menit) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, "L001");
                    ps.setString(2, "Grooming Lengkap");
                    ps.setString(3, "Grooming");
                    ps.setString(4, "Mandi, potong kuku, bersihkan telinga");
                    ps.setDouble(5, 30000);
                    ps.setInt(6, 90);
                    ps.executeUpdate();

                    ps.setString(1, "L002");
                    ps.setString(2, "Penitipan Reguler");
                    ps.setString(3, "Penitipan");
                    ps.setString(4, "Penitipan harian kandang AC & makan");
                    ps.setDouble(5, 60000);
                    ps.setInt(6, 1440);
                    ps.executeUpdate();
                }
            }

            // 4. Seed dokter_hewan jika kosong
            if (hitungBaris(conn, "dokter_hewan") == 0) {
                String sql = "INSERT INTO dokter_hewan (id_dokter, nama_dokter, spesialisasi, no_str, no_telepon) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, "S002");
                    ps.setString(2, "drh. Budi Santoso");
                    ps.setString(3, "Hewan Kecil");
                    ps.setString(4, "STR-001");
                    ps.setString(5, "081200002222");
                    ps.executeUpdate();
                }
            }
        }
    }

    private int hitungBaris(Connection conn, String namaTabel) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + namaTabel;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /**
     * Mengambil daftar hewan (beserta pemilik) untuk dropdown form booking.
     */
    public List<Map<String, String>> getDaftarHewan() throws SQLException {
        List<Map<String, String>> list = new ArrayList<>();
        String sql = "SELECT h.id_hewan, h.id_pemilik, h.nama_hewan, h.jenis_hewan, p.nama_pemilik "
                + "FROM hewan h JOIN pemilik p ON h.id_pemilik = p.id_pemilik ORDER BY h.id_hewan";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, String> row = new HashMap<>();
                row.put("id_hewan", rs.getString("id_hewan"));
                row.put("id_pemilik", rs.getString("id_pemilik"));
                row.put("nama_hewan", rs.getString("nama_hewan"));
                row.put("jenis_hewan", rs.getString("jenis_hewan"));
                row.put("nama_pemilik", rs.getString("nama_pemilik"));
                list.add(row);
            }
        }
        return list;
    }

    /**
     * Mengambil daftar layanan (Grooming & Penitipan) untuk dropdown form booking.
     */
    public List<Map<String, String>> getDaftarLayanan() throws SQLException {
        List<Map<String, String>> list = new ArrayList<>();
        String sql = "SELECT id_layanan, nama_layanan, kategori_layanan, harga, durasi_menit "
                + "FROM layanan ORDER BY id_layanan";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, String> row = new HashMap<>();
                row.put("id_layanan", rs.getString("id_layanan"));
                row.put("nama_layanan", rs.getString("nama_layanan"));
                row.put("kategori_layanan", rs.getString("kategori_layanan"));
                row.put("harga", String.valueOf(rs.getDouble("harga")));
                row.put("durasi_menit", String.valueOf(rs.getInt("durasi_menit")));
                list.add(row);
            }
        }
        return list;
    }

    /**
     * Membuat ID booking berurutan (B001, B002, dst.) berdasarkan data di DB.
     */
    public String generateIdBooking() throws SQLException {
        String sql = "SELECT id_booking FROM booking ORDER BY id_booking DESC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                String lastId = rs.getString("id_booking").replaceAll("[^0-9]", "");
                if (!lastId.isEmpty()) {
                    int next = Integer.parseInt(lastId) + 1;
                    return String.format("B%03d", next);
                }
            }
        }
        return "B001";
    }

    /**
     * Mengecek aturan bentrok: maksimal 5 booking aktif pada tanggal yang sama.
     */
    public int hitungBookingAktifTanggal(LocalDate tanggal) throws SQLException {
        String sql = "SELECT COUNT(*) FROM booking WHERE tanggal_booking = ? "
                + "AND status_booking IN ('Menunggu', 'Dikonfirmasi', 'Proses')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tanggal));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * Menyimpan booking baru ke tabel booking di pawcare_db.
     */
    public String tambahBooking(String idHewan, String idLayanan, LocalDate tanggal,
            LocalTime jam, int jumlah, String namaPetugas, String catatanTambahan) throws SQLException {
        if (tanggal.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Tanggal booking tidak boleh sudah lewat.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah layanan/hari harus lebih dari 0.");
        }
        if (hitungBookingAktifTanggal(tanggal) >= 5) {
            throw new IllegalStateException("Jadwal pada tanggal " + tanggal + " sudah penuh (maksimal 5 booking aktif).");
        }

        // Cari id_pemilik & data hewan untuk hitung estimasi biaya OOP
        String idPemilik = null;
        String namaHewan = "";
        String jenisHewan = "";
        String sqlHewan = "SELECT id_pemilik, nama_hewan, jenis_hewan FROM hewan WHERE id_hewan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlHewan)) {
            ps.setString(1, idHewan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    idPemilik = rs.getString("id_pemilik");
                    namaHewan = rs.getString("nama_hewan");
                    jenisHewan = rs.getString("jenis_hewan");
                }
            }
        }
        if (idPemilik == null) {
            throw new IllegalArgumentException("Data hewan tidak ditemukan di database.");
        }

        // Ambil data layanan untuk menghitung biaya dengan objek Grooming / Penitipan (OOP Polymorphism)
        Layanan layananObj = null;
        String sqlLayanan = "SELECT id_layanan, nama_layanan, kategori_layanan, harga FROM layanan WHERE id_layanan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlLayanan)) {
            ps.setString(1, idLayanan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String kategori = rs.getString("kategori_layanan");
                    double harga = rs.getDouble("harga");
                    String namaLayanan = rs.getString("nama_layanan");
                    if ("Grooming".equalsIgnoreCase(kategori)) {
                        layananObj = new Grooming(idLayanan, namaLayanan, harga, "Standar");
                    } else {
                        layananObj = new Penitipan(idLayanan, namaLayanan, harga);
                    }
                }
            }
        }
        if (layananObj == null) {
            throw new IllegalArgumentException("Data layanan tidak ditemukan di database.");
        }

        Pemilik pemilikStub = new Pemilik(idPemilik, "-", "080000000000");
        Hewan hewanObj = "Kucing".equalsIgnoreCase(jenisHewan)
                ? new Kucing(idHewan, namaHewan, 12, 3.0, pemilikStub)
                : new Anjing(idHewan, namaHewan, 12, 3.0, pemilikStub, "Sedang", "-");
        double totalBiaya = layananObj.hitungBiaya(hewanObj, jumlah);

        String idBooking = generateIdBooking();
        String catatanFinal = "Jumlah: " + jumlah
                + " | Petugas: " + (namaPetugas == null || namaPetugas.isBlank() ? "-" : namaPetugas.trim())
                + " | Estimasi: Rp" + String.format("%.0f", totalBiaya)
                + (catatanTambahan != null && !catatanTambahan.isBlank() ? " | " + catatanTambahan.trim() : "");

        String sqlInsert = "INSERT INTO booking (id_booking, id_pemilik, id_hewan, id_layanan, tanggal_booking, jam_booking, status_booking, catatan) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'Dikonfirmasi', ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
            ps.setString(1, idBooking);
            ps.setString(2, idPemilik);
            ps.setString(3, idHewan);
            ps.setString(4, idLayanan);
            ps.setDate(5, Date.valueOf(tanggal));
            ps.setTime(6, Time.valueOf(jam));
            ps.setString(7, catatanFinal);
            ps.executeUpdate();
        }
        return idBooking;
    }

    /**
     * Memperbarui status booking di database sesuai transisi yang sah.
     */
    public void ubahStatus(String idBooking, StatusBooking statusBaru) throws SQLException {
        String statusDb = toStatusDb(statusBaru);
        String sql = "UPDATE booking SET status_booking = ? WHERE id_booking = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusDb);
            ps.setString(2, idBooking);
            ps.executeUpdate();
        }
    }

    /**
     * Mengambil daftar booking (bisa difilter berdasarkan tanggal jika tidak null/kosong).
     */
    public List<Map<String, String>> getDaftarBooking(String filterTanggal) throws SQLException {
        List<Map<String, String>> list = new ArrayList<>();
        String sql = "SELECT b.id_booking, b.tanggal_booking, b.jam_booking, b.status_booking, b.catatan, "
                + "p.nama_pemilik, h.nama_hewan, h.jenis_hewan, l.nama_layanan, l.kategori_layanan "
                + "FROM booking b "
                + "JOIN pemilik p ON b.id_pemilik = p.id_pemilik "
                + "JOIN hewan h ON b.id_hewan = h.id_hewan "
                + "JOIN layanan l ON b.id_layanan = l.id_layanan ";
        boolean pakaiFilter = filterTanggal != null && !filterTanggal.isBlank();
        if (pakaiFilter) {
            sql += "WHERE b.tanggal_booking = ? ";
        }
        sql += "ORDER BY b.tanggal_booking DESC, b.jam_booking ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (pakaiFilter) {
                ps.setDate(1, Date.valueOf(LocalDate.parse(filterTanggal.trim())));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> row = new HashMap<>();
                    row.put("id_booking", rs.getString("id_booking"));
                    row.put("tanggal_booking", rs.getString("tanggal_booking"));
                    row.put("jam_booking", rs.getString("jam_booking"));
                    String statusDb = rs.getString("status_booking");
                    row.put("status_db", statusDb);
                    row.put("status_oop", fromStatusDb(statusDb).name());
                    row.put("catatan", rs.getString("catatan") != null ? rs.getString("catatan") : "-");
                    row.put("nama_pemilik", rs.getString("nama_pemilik"));
                    row.put("nama_hewan", rs.getString("nama_hewan"));
                    row.put("jenis_hewan", rs.getString("jenis_hewan"));
                    row.put("nama_layanan", rs.getString("nama_layanan"));
                    row.put("kategori_layanan", rs.getString("kategori_layanan"));
                    list.add(row);
                }
            }
        }
        return list;
    }

    private String toStatusDb(StatusBooking status) {
        switch (status) {
            case DIJADWALKAN:
                return "Dikonfirmasi";
            case BERLANGSUNG:
                return "Proses";
            case SELESAI:
                return "Selesai";
            case DIBATALKAN:
                return "Dibatalkan";
            default:
                return "Menunggu";
        }
    }

    private StatusBooking fromStatusDb(String statusDb) {
        if ("Proses".equalsIgnoreCase(statusDb)) {
            return StatusBooking.BERLANGSUNG;
        }
        if ("Selesai".equalsIgnoreCase(statusDb)) {
            return StatusBooking.SELESAI;
        }
        if ("Dibatalkan".equalsIgnoreCase(statusDb)) {
            return StatusBooking.DIBATALKAN;
        }
        return StatusBooking.DIJADWALKAN;
    }
}
