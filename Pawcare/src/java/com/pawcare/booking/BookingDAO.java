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

            // 3. Seed layanan default (INSERT IGNORE agar L003 & L004 otomatis masuk meski L001 & L002 sudah ada)
            String sqlSeedLayanan = "INSERT IGNORE INTO layanan (id_layanan, nama_layanan, kategori_layanan, deskripsi, harga, durasi_menit) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlSeedLayanan)) {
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

                ps.setString(1, "L003");
                ps.setString(2, "Konsultasi Dokter Hewan");
                ps.setString(3, "Konsultasi");
                ps.setString(4, "Pemeriksaan kesehatan umum oleh dokter hewan");
                ps.setDouble(5, 100000);
                ps.setInt(6, 30);
                ps.executeUpdate();

                ps.setString(1, "L004");
                ps.setString(2, "Vaksinasi Dasar");
                ps.setString(3, "Vaksinasi");
                ps.setString(4, "Pemberian vaksin rutin kucing atau anjing");
                ps.setDouble(5, 150000);
                ps.setInt(6, 30);
                ps.executeUpdate();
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

            // 5. Pastikan tabel groomer tersedia & seed jika kosong
            try (java.sql.Statement st = conn.createStatement()) {
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS groomer (
                        id_groomer VARCHAR(15) NOT NULL PRIMARY KEY,
                        nama_groomer VARCHAR(100) NOT NULL,
                        level_sertifikasi VARCHAR(60) DEFAULT 'Junior',
                        shift VARCHAR(30) DEFAULT 'Pagi',
                        no_telepon VARCHAR(20) DEFAULT '-',
                        aktif TINYINT(1) NOT NULL DEFAULT 1
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);
            }
            if (hitungBaris(conn, "groomer") == 0) {
                String sqlG = "INSERT INTO groomer (id_groomer, nama_groomer, level_sertifikasi, shift, no_telepon, aktif) VALUES (?, ?, ?, ?, ?, 1)";
                try (PreparedStatement ps = conn.prepareStatement(sqlG)) {
                    ps.setString(1, "G001");
                    ps.setString(2, "Rani");
                    ps.setString(3, "Senior");
                    ps.setString(4, "Pagi");
                    ps.setString(5, "081200001111");
                    ps.executeUpdate();
                }
            }
        }
    }

    /**
     * Mengambil daftar seluruh petugas aktif (Groomer, Dokter Hewan, & Staf Penitipan) untuk form booking.
     */
    public List<Map<String, String>> getDaftarPetugas() throws SQLException {
        List<Map<String, String>> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT id_groomer, nama_groomer, level_sertifikasi, shift FROM groomer WHERE aktif = 1 ORDER BY nama_groomer ASC");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> row = new HashMap<>();
                    String nama = rs.getString("nama_groomer");
                    row.put("id", rs.getString("id_groomer"));
                    row.put("nama", nama);
                    row.put("peran", "Groomer");
                    row.put("info", rs.getString("level_sertifikasi") + " · Shift " + rs.getString("shift"));
                    row.put("value", nama + " (Groomer)");
                    list.add(row);
                }
            } catch (SQLException ignored) {}

            try (PreparedStatement ps = conn.prepareStatement("SELECT id_dokter, nama_dokter, spesialisasi FROM dokter_hewan ORDER BY nama_dokter ASC");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> row = new HashMap<>();
                    String nama = rs.getString("nama_dokter");
                    row.put("id", rs.getString("id_dokter"));
                    row.put("nama", nama);
                    row.put("peran", "Dokter Hewan");
                    row.put("info", rs.getString("spesialisasi") != null ? rs.getString("spesialisasi") : "Umum");
                    row.put("value", nama + " (Dokter Hewan)");
                    list.add(row);
                }
            }
        }

        // Opsi petugas khusus layanan Penitipan (dikelola Admin / Staf Pet Hotel)
        Map<String, String> stafPenitipan = new HashMap<>();
        stafPenitipan.put("id", "ADM-PEN");
        stafPenitipan.put("nama", "Staf Penitipan");
        stafPenitipan.put("peran", "Admin");
        stafPenitipan.put("info", "Pengelola Kandang & Harian");
        stafPenitipan.put("value", "Staf Penitipan (Admin)");
        list.add(stafPenitipan);

        return list;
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
                + "FROM hewan h JOIN pemilik p ON h.id_pemilik = p.id_pemilik "
                + "WHERE h.jenis_hewan IN ('Kucing', 'Anjing') "
                + "ORDER BY h.id_hewan";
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
     * Mengambil daftar layanan (Grooming, Penitipan, Konsultasi, Vaksinasi) untuk dropdown form booking.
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
     * Membuat ID booking berurutan (BKG-001, BKG-002, dst.) berdasarkan data di DB.
     */
    public String generateIdBooking() throws SQLException {
        String sql = "SELECT id_booking FROM booking";
        int maxNum = 0;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String digits = rs.getString("id_booking").replaceAll("[^0-9]", "");
                if (!digits.isEmpty()) {
                    int num = Integer.parseInt(digits);
                    if (num > maxNum) maxNum = num;
                }
            }
        }
        return String.format("BKG-%03d", maxNum + 1);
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
        String kategoriLayanan = null;
        String sqlLayanan = "SELECT id_layanan, nama_layanan, kategori_layanan, harga FROM layanan WHERE id_layanan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlLayanan)) {
            ps.setString(1, idLayanan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    kategoriLayanan = rs.getString("kategori_layanan");
                    double harga = rs.getDouble("harga");
                    String namaLayanan = rs.getString("nama_layanan");
                    if ("Grooming".equalsIgnoreCase(kategoriLayanan)) {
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

        // Validasi kesesuaian peran petugas dengan kategori layanan
        String petugasLower = namaPetugas != null ? namaPetugas.toLowerCase() : "";
        if ("Grooming".equalsIgnoreCase(kategoriLayanan) && !petugasLower.contains("groomer")) {
            throw new IllegalArgumentException("Layanan Grooming hanya dapat ditangani oleh Groomer.");
        }
        if (("Konsultasi".equalsIgnoreCase(kategoriLayanan) || "Vaksinasi".equalsIgnoreCase(kategoriLayanan))
                && !petugasLower.contains("dokter")) {
            throw new IllegalArgumentException("Layanan " + kategoriLayanan + " hanya dapat ditangani oleh Dokter Hewan.");
        }
        if ("Penitipan".equalsIgnoreCase(kategoriLayanan) && petugasLower.contains("groomer")) {
            throw new IllegalArgumentException("Layanan Penitipan ditangani oleh Staf Penitipan (Admin) atau Dokter Hewan.");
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
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                ps.setString(1, idBooking);
                ps.setString(2, idPemilik);
                ps.setString(3, idHewan);
                ps.setString(4, idLayanan);
                ps.setDate(5, Date.valueOf(tanggal));
                ps.setTime(6, Time.valueOf(jam));
                ps.setString(7, catatanFinal);
                ps.executeUpdate();
            }

            // Sinkronisasi otomatis ke tabel invoice & invoice_item agar langsung muncul di menu Pembayaran
            String idInvoice = "INV" + String.format("%08d", System.currentTimeMillis() % 100000000L);
            String nomorInvoice = "INV-" + LocalDate.now().toString().replace("-", "") + "-" + idBooking;
            String sqlInv = "INSERT INTO invoice (id_invoice, nomor_invoice, id_pemilik, tanggal_invoice, total_tagihan, status_pembayaran) "
                    + "VALUES (?, ?, ?, CURDATE(), ?, 'Belum Lunas')";
            try (PreparedStatement psInv = conn.prepareStatement(sqlInv)) {
                psInv.setString(1, idInvoice);
                psInv.setString(2, nomorInvoice);
                psInv.setString(3, idPemilik);
                psInv.setDouble(4, totalBiaya);
                psInv.executeUpdate();
            }
            String sqlItem = "INSERT INTO invoice_item (id_invoice, tipe_item, id_booking, deskripsi, jumlah, harga_satuan) "
                    + "VALUES (?, 'Booking', ?, ?, ?, ?)";
            try (PreparedStatement psItem = conn.prepareStatement(sqlItem)) {
                psItem.setString(1, idInvoice);
                psItem.setString(2, idBooking);
                psItem.setString(3, layananObj.getNama() + " - " + namaHewan + " (" + idBooking + ")");
                psItem.setInt(4, jumlah);
                psItem.setDouble(5, totalBiaya / Math.max(1, jumlah));
                psItem.executeUpdate();
            }
        }
        return idBooking;
    }

    /**
     * Mengambil kategori layanan dari suatu booking (mis. Grooming, Penitipan, Konsultasi, Vaksinasi).
     */
    public String getKategoriBooking(String idBooking) throws SQLException {
        String sql = "SELECT l.kategori_layanan FROM booking b JOIN layanan l ON b.id_layanan = l.id_layanan WHERE b.id_booking = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idBooking);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("kategori_layanan") : null;
            }
        }
    }

    /**
     * Khusus Admin: Mengubah detail jadwal, durasi hari, status, dan catatan pada booking kategori Penitipan,
     * sekaligus menyinkronkan nominal invoice Belum Lunas yang terhubung.
     */
    public void editBookingPenitipan(String idBooking, LocalDate tanggal, LocalTime jam,
            int jumlahHari, StatusBooking statusBaru, String catatanTambahan) throws SQLException {
        if (jumlahHari <= 0) {
            throw new IllegalArgumentException("Durasi hari penitipan minimal 1 hari.");
        }
        String kategori = getKategoriBooking(idBooking);
        if (kategori == null) {
            throw new IllegalArgumentException("Data booking " + idBooking + " tidak ditemukan.");
        }
        if (!"Penitipan".equalsIgnoreCase(kategori)) {
            throw new IllegalStateException("Admin hanya diperbolehkan mengedit booking dengan layanan Penitipan.");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            double hargaPerHari = 60000;
            String sqlHarga = "SELECT l.harga FROM booking b JOIN layanan l ON b.id_layanan = l.id_layanan WHERE b.id_booking = ?";
            try (PreparedStatement psH = conn.prepareStatement(sqlHarga)) {
                psH.setString(1, idBooking);
                try (ResultSet rs = psH.executeQuery()) {
                    if (rs.next()) {
                        hargaPerHari = rs.getDouble("harga");
                    }
                }
            }

            Penitipan penitipanObj = new Penitipan("L-PEN", "Penitipan", hargaPerHari);
            double totalBaru = penitipanObj.hitungBiaya(null, jumlahHari);
            String catatanFinal = "Jumlah: " + jumlahHari + " hari"
                    + " | Estimasi: Rp" + String.format("%.0f", totalBaru)
                    + (catatanTambahan != null && !catatanTambahan.isBlank() ? " | " + catatanTambahan.trim() : "");

            String statusDb = toStatusDb(statusBaru);
            String sqlUp = "UPDATE booking SET tanggal_booking = ?, jam_booking = ?, status_booking = ?, catatan = ? WHERE id_booking = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlUp)) {
                ps.setDate(1, Date.valueOf(tanggal));
                ps.setTime(2, Time.valueOf(jam));
                ps.setString(3, statusDb);
                ps.setString(4, catatanFinal);
                ps.setString(5, idBooking);
                ps.executeUpdate();
            }

            // Sinkronkan invoice_item & invoice jika masih Belum Lunas
            String sqlInvItem = "UPDATE invoice_item it JOIN invoice i ON it.id_invoice = i.id_invoice "
                    + "SET it.jumlah = ?, it.harga_satuan = ?, i.total_tagihan = ? "
                    + "WHERE it.id_booking = ? AND i.status_pembayaran = 'Belum Lunas'";
            try (PreparedStatement psIt = conn.prepareStatement(sqlInvItem)) {
                psIt.setInt(1, jumlahHari);
                psIt.setDouble(2, hargaPerHari);
                psIt.setDouble(3, totalBaru);
                psIt.setString(4, idBooking);
                psIt.executeUpdate();
            }

            if (statusBaru == StatusBooking.DIBATALKAN) {
                String sqlCancelInv = "UPDATE invoice i JOIN invoice_item it ON i.id_invoice = it.id_invoice "
                        + "SET i.status_pembayaran = 'Dibatalkan' "
                        + "WHERE it.id_booking = ? AND i.status_pembayaran = 'Belum Lunas'";
                try (PreparedStatement psC = conn.prepareStatement(sqlCancelInv)) {
                    psC.setString(1, idBooking);
                    psC.executeUpdate();
                }
            }
        }
    }

    /**
     * Memperbarui status booking di database sesuai transisi yang sah.
     */
    public void ubahStatus(String idBooking, StatusBooking statusBaru) throws SQLException {
        String statusDb = toStatusDb(statusBaru);
        String sql = "UPDATE booking SET status_booking = ? WHERE id_booking = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, statusDb);
                ps.setString(2, idBooking);
                ps.executeUpdate();
            }
            if (statusBaru == StatusBooking.DIBATALKAN) {
                String sqlCancelInv = "UPDATE invoice i JOIN invoice_item it ON i.id_invoice = it.id_invoice "
                        + "SET i.status_pembayaran = 'Dibatalkan' "
                        + "WHERE it.id_booking = ? AND i.status_pembayaran = 'Belum Lunas'";
                try (PreparedStatement psC = conn.prepareStatement(sqlCancelInv)) {
                    psC.setString(1, idBooking);
                    psC.executeUpdate();
                }
            }
        }
    }

    /**
     * Mengambil daftar booking (bisa difilter berdasarkan tanggal dan kategori layanan).
     */
    public List<Map<String, String>> getDaftarBooking(String filterTanggal) throws SQLException {
        return getDaftarBooking(filterTanggal, null);
    }

    public List<Map<String, String>> getDaftarBooking(String filterTanggal, String modeKategori) throws SQLException {
        List<Map<String, String>> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT b.id_booking, b.tanggal_booking, b.jam_booking, b.status_booking, b.catatan, "
                + "p.nama_pemilik, h.id_hewan, h.nama_hewan, h.jenis_hewan, l.nama_layanan, l.kategori_layanan "
                + "FROM booking b "
                + "JOIN pemilik p ON b.id_pemilik = p.id_pemilik "
                + "JOIN hewan h ON b.id_hewan = h.id_hewan "
                + "JOIN layanan l ON b.id_layanan = l.id_layanan "
                + "WHERE h.jenis_hewan IN ('Kucing', 'Anjing') ");

        if ("GROOMING_ONLY".equals(modeKategori)) {
            sql.append("AND l.kategori_layanan = 'Grooming' ");
        } else if ("DOKTER_ONLY".equals(modeKategori)) {
            sql.append("AND l.kategori_layanan IN ('Konsultasi', 'Vaksinasi') ");
        }

        boolean pakaiFilter = filterTanggal != null && !filterTanggal.isBlank();
        if (pakaiFilter) {
            sql.append("AND b.tanggal_booking = ? ");
        }
        sql.append("ORDER BY CASE b.status_booking "
                + "WHEN 'Proses' THEN 1 "
                + "WHEN 'Dikonfirmasi' THEN 2 "
                + "WHEN 'Menunggu' THEN 2 "
                + "WHEN 'Selesai' THEN 3 "
                + "WHEN 'Dibatalkan' THEN 4 "
                + "ELSE 5 END ASC, b.tanggal_booking DESC, b.jam_booking ASC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (pakaiFilter) {
                ps.setDate(1, Date.valueOf(LocalDate.parse(filterTanggal.trim())));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> row = new HashMap<>();
                    row.put("id_booking", rs.getString("id_booking"));
                    row.put("id_hewan", rs.getString("id_hewan"));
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