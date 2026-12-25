package com.pawcare.auth;

import com.pawcare.booking.BookingDAO;
import com.pawcare.booking.StatusBooking;
import com.pawcare.config.DatabaseConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Controller terpusat untuk dashboard berbasis role (Admin, Kasir, Groomer, Dokter Hewan),
 * antrean khusus Groomer (/grooming), antrean & rekam kesehatan Dokter (/dokter, /rekam),
 * serta manajemen pengguna Admin (/users).
 */
@WebServlet(name = "DashboardServlet", urlPatterns = {"/dashboard", "/grooming", "/dokter", "/rekam", "/users"})
public class DashboardServlet extends HttpServlet {

    private final BookingDAO bookingDAO = new BookingDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession(false).getAttribute(AuthServlet.SESSION_USER);
        String path = request.getServletPath();

        if ("/users".equals(path)) {
            request.setAttribute("daftarUser", userDAO.findAll());
            request.getRequestDispatcher("/WEB-INF/views/users.jsp").forward(request, response);
            return;
        }

        if ("/grooming".equals(path)) {
            muatDataGrooming(request);
            request.getRequestDispatcher("/WEB-INF/views/dashboard-groomer.jsp").forward(request, response);
            return;
        }

        if ("/dokter".equals(path)) {
            muatDataDokter(request);
            request.setAttribute("activeMenuOverride", "antrean_dokter");
            request.getRequestDispatcher("/WEB-INF/views/dashboard-dokter.jsp").forward(request, response);
            return;
        }

        if ("/rekam".equals(path)) {
            muatDataDokter(request);
            request.getRequestDispatcher("/WEB-INF/views/rekam-medis.jsp").forward(request, response);
            return;
        }

        switch (user.getRole()) {
            case ADMIN -> {
                muatDataAdmin(request);
                request.getRequestDispatcher("/WEB-INF/views/dashboard-admin.jsp").forward(request, response);
            }
            case KASIR -> {
                muatDataKasir(request);
                request.getRequestDispatcher("/WEB-INF/views/dashboard-kasir.jsp").forward(request, response);
            }
            case GROOMER -> {
                muatDataGrooming(request);
                request.getRequestDispatcher("/WEB-INF/views/dashboard-groomer.jsp").forward(request, response);
            }
            case DOKTER -> {
                muatDataDokter(request);
                request.getRequestDispatcher("/WEB-INF/views/dashboard-dokter.jsp").forward(request, response);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User currentUser = (User) request.getSession(false).getAttribute(AuthServlet.SESSION_USER);
        String path = request.getServletPath();
        String aksi = request.getParameter("aksi");

        try {
            if ("/users".equals(path)) {
                if ("tambah_user".equals(aksi)) {
                    String nama = request.getParameter("nama");
                    String email = request.getParameter("email");
                    String pass = request.getParameter("password");
                    Role role = Role.fromString(request.getParameter("role"));
                    if (nama == null || nama.isBlank() || email == null || email.isBlank() || pass == null || pass.length() < 6 || role == null) {
                        throw new IllegalArgumentException("Nama, email, role, dan password (min. 6 karakter) wajib diisi.");
                    }
                    String idBaru = userDAO.createUser(
                            nama,
                            email,
                            pass,
                            role,
                            request.getParameter("info_utama"),
                            request.getParameter("info_sekunder"),
                            request.getParameter("no_telepon")
                    );
                    request.setAttribute("pesanSukses", "Akun & data petugas " + nama + " (" + idBaru + ") berhasil ditambahkan.");
                } else if ("toggle_aktif".equals(aksi)) {
                    String idUser = request.getParameter("id_user");
                    boolean aktifBaru = "1".equals(request.getParameter("aktif_baru"));
                    if (currentUser != null && currentUser.getIdUser().equals(idUser) && !aktifBaru) {
                        throw new IllegalArgumentException("Anda tidak dapat menonaktifkan akun yang sedang dipakai.");
                    }
                    userDAO.toggleActive(idUser, aktifBaru);
                    request.setAttribute("pesanSukses", "Status akun " + idUser + " diperbarui.");
                } else if ("hapus_user".equals(aksi)) {
                    String idUser = request.getParameter("id_user");
                    if (currentUser != null && currentUser.getIdUser().equals(idUser)) {
                        throw new IllegalArgumentException("Anda tidak dapat menghapus akun sendiri.");
                    }
                    userDAO.deleteUser(idUser);
                    request.setAttribute("pesanSukses", "Akun nonaktif " + idUser + " berhasil dihapus permanen.");
                }
            } else if (("/grooming".equals(path) || "/dokter".equals(path) || "/dashboard".equals(path)) && "ubahStatus".equals(aksi)) {
                Role r = currentUser != null ? currentUser.getRole() : null;
                if (r != Role.GROOMER && r != Role.DOKTER) {
                    throw new IllegalStateException("Hanya Groomer atau Dokter Hewan yang dapat mengubah status pengerjaan pada antrean ini.");
                }
                String idBooking = request.getParameter("id_booking");
                String kat = bookingDAO.getKategoriBooking(idBooking);
                if (r == Role.DOKTER && ("Penitipan".equalsIgnoreCase(kat) || "Grooming".equalsIgnoreCase(kat))) {
                    throw new IllegalStateException("Dokter Hewan hanya menangani layanan Konsultasi dan Vaksinasi.");
                }
                if (r == Role.GROOMER && !"Grooming".equalsIgnoreCase(kat)) {
                    throw new IllegalStateException("Groomer hanya menangani layanan Grooming.");
                }
                StatusBooking statusBaru = StatusBooking.valueOf(request.getParameter("status_baru"));
                bookingDAO.ubahStatus(idBooking, statusBaru);
                request.setAttribute("pesanSukses", "Status pengerjaan " + idBooking + " diperbarui menjadi " + statusBaru + ".");
            } else if (("/dokter".equals(path) || "/rekam".equals(path)) && "tambah_rekam".equals(aksi)) {
                simpanRekamKesehatan(request);
                request.setAttribute("pesanSukses", "Catatan rekam kesehatan berhasil disimpan ke database.");
            }
        } catch (Exception e) {
            request.setAttribute("pesanError", e.getMessage());
        }

        doGet(request, response);
    }

    private void simpanRekamKesehatan(HttpServletRequest request) throws Exception {
        String idHewan = request.getParameter("id_hewan");
        String idBooking = request.getParameter("id_booking");
        String keluhan = request.getParameter("keluhan");
        String diagnosa = request.getParameter("diagnosa");
        String tindakan = request.getParameter("tindakan");
        String resep = request.getParameter("resep_obat");
        String catatan = request.getParameter("catatan");

        if (idHewan == null || idHewan.isBlank() || keluhan == null || keluhan.isBlank() || diagnosa == null || diagnosa.isBlank()) {
            throw new IllegalArgumentException("Hewan, keluhan, dan diagnosa wajib diisi.");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Pastikan dokter default tersedia
            String idDokter = "S002";
            try (PreparedStatement ps = conn.prepareStatement("SELECT id_dokter FROM dokter_hewan ORDER BY id_dokter LIMIT 1");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    idDokter = rs.getString("id_dokter");
                } else {
                    try (PreparedStatement ins = conn.prepareStatement(
                            "INSERT INTO dokter_hewan (id_dokter, nama_dokter, spesialisasi, no_str, no_telepon) VALUES ('S002','drh. Budi Santoso','Hewan Kecil','STR-001','081200002222')")) {
                        ins.executeUpdate();
                    }
                }
            }

            int maxRekam = 0;
            try (PreparedStatement psMax = conn.prepareStatement("SELECT id_rekam FROM rekam_kesehatan");
                 ResultSet rsMax = psMax.executeQuery()) {
                while (rsMax.next()) {
                    String digits = rsMax.getString("id_rekam").replaceAll("[^0-9]", "");
                    if (!digits.isEmpty()) {
                        int n = Integer.parseInt(digits);
                        if (n > maxRekam) maxRekam = n;
                    }
                }
            }
            String idRekam = String.format("RKM-%03d", maxRekam + 1);
            String sql = "INSERT INTO rekam_kesehatan (id_rekam, id_hewan, id_dokter, id_booking, keluhan, diagnosa, tindakan, resep_obat, catatan) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idRekam);
                ps.setString(2, idHewan);
                ps.setString(3, idDokter);
                ps.setString(4, (idBooking != null && !idBooking.isBlank()) ? idBooking : null);
                ps.setString(5, keluhan.trim());
                ps.setString(6, diagnosa.trim());
                ps.setString(7, tindakan != null ? tindakan.trim() : "");
                ps.setString(8, resep != null ? resep.trim() : "");
                ps.setString(9, catatan != null ? catatan.trim() : "");
                ps.executeUpdate();
            }
        }
    }

    private void muatDataAdmin(HttpServletRequest request) {
        int totalPelanggan = 0;
        int totalHewan = 0;
        int totalTransaksi = 0;
        int bookingMenunggu = 0;
        int bookingProses = 0;
        int bookingSelesai = 0;
        BigDecimal totalPendapatan = BigDecimal.ZERO;
        List<Map<String, String>> aktivitasTerbaru = new ArrayList<>();

        try {
            bookingDAO.seedDataContohJikaKosong();
            List<Map<String, String>> bookings = bookingDAO.getDaftarBooking(null);
            for (Map<String, String> b : bookings) {
                String st = b.get("status_oop");
                if ("DIJADWALKAN".equals(st)) bookingMenunggu++;
                else if ("BERLANGSUNG".equals(st)) bookingProses++;
                else if ("SELESAI".equals(st)) bookingSelesai++;
            }
            request.setAttribute("daftarBooking", bookings);

            try (Connection conn = DatabaseConnection.getConnection()) {
                totalPelanggan = queryInt(conn, "SELECT COUNT(*) FROM pemilik");
                totalHewan = queryInt(conn, "SELECT COUNT(*) FROM hewan WHERE jenis_hewan IN ('Kucing', 'Anjing')");
                totalTransaksi = queryInt(conn, "SELECT COUNT(*) FROM invoice");
                totalPendapatan = queryDecimal(conn, "SELECT COALESCE(SUM(total_tagihan), 0) FROM invoice WHERE status_pembayaran = 'Lunas'");

                String sqlInv = "SELECT i.id_invoice, i.nomor_invoice, i.tanggal_invoice, i.total_tagihan, i.status_pembayaran, p.nama_pemilik "
                        + "FROM invoice i JOIN pemilik p ON i.id_pemilik = p.id_pemilik ORDER BY i.tanggal_invoice DESC, i.id_invoice DESC LIMIT 6";
                try (PreparedStatement ps = conn.prepareStatement(sqlInv);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, String> row = new HashMap<>();
                        row.put("id_invoice", rs.getString("id_invoice"));
                        row.put("nomor_invoice", rs.getString("nomor_invoice"));
                        row.put("tanggal_invoice", rs.getString("tanggal_invoice"));
                        row.put("total_tagihan", rs.getBigDecimal("total_tagihan").toPlainString());
                        row.put("status_pembayaran", rs.getString("status_pembayaran"));
                        row.put("nama_pemilik", rs.getString("nama_pemilik"));
                        aktivitasTerbaru.add(row);
                    }
                }
            }
        } catch (Exception e) {
            request.setAttribute("dbWarning", "Mode ringkasan lokal: " + e.getMessage());
        }

        request.setAttribute("totalPelanggan", totalPelanggan);
        request.setAttribute("totalHewan", totalHewan);
        request.setAttribute("totalTransaksi", totalTransaksi);
        request.setAttribute("totalPendapatan", totalPendapatan);
        request.setAttribute("bookingMenunggu", bookingMenunggu);
        request.setAttribute("bookingProses", bookingProses);
        request.setAttribute("bookingSelesai", bookingSelesai);
        request.setAttribute("aktivitasTerbaru", aktivitasTerbaru);
        request.setAttribute("jumlahUser", userDAO.findAll().size());
    }

    private void muatDataKasir(HttpServletRequest request) {
        int belumLunas = 0;
        int lunasHariIni = 0;
        BigDecimal omzetHariIni = BigDecimal.ZERO;
        List<Map<String, String>> invoiceTerbaru = new ArrayList<>();

        try {
            bookingDAO.seedDataContohJikaKosong();
            request.setAttribute("daftarBooking", bookingDAO.getDaftarBooking(null));

            try (Connection conn = DatabaseConnection.getConnection()) {
                belumLunas = queryInt(conn, "SELECT COUNT(*) FROM invoice WHERE status_pembayaran = 'Belum Lunas'");
                lunasHariIni = queryInt(conn, "SELECT COUNT(*) FROM invoice WHERE status_pembayaran = 'Lunas'");
                omzetHariIni = queryDecimal(conn, "SELECT COALESCE(SUM(total_tagihan), 0) FROM invoice WHERE status_pembayaran = 'Lunas'");

                String sql = "SELECT i.id_invoice, i.nomor_invoice, i.tanggal_invoice, i.total_tagihan, i.status_pembayaran, p.nama_pemilik "
                        + "FROM invoice i JOIN pemilik p ON i.id_pemilik = p.id_pemilik ORDER BY i.status_pembayaran ASC, i.tanggal_invoice DESC LIMIT 8";
                try (PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, String> row = new HashMap<>();
                        row.put("id_invoice", rs.getString("id_invoice"));
                        row.put("nomor_invoice", rs.getString("nomor_invoice"));
                        row.put("tanggal_invoice", rs.getString("tanggal_invoice"));
                        row.put("total_tagihan", rs.getBigDecimal("total_tagihan").toPlainString());
                        row.put("status_pembayaran", rs.getString("status_pembayaran"));
                        row.put("nama_pemilik", rs.getString("nama_pemilik"));
                        invoiceTerbaru.add(row);
                    }
                }
            }
        } catch (Exception e) {
            request.setAttribute("dbWarning", "Mode ringkasan lokal: " + e.getMessage());
        }

        request.setAttribute("belumLunas", belumLunas);
        request.setAttribute("lunasHariIni", lunasHariIni);
        request.setAttribute("omzetHariIni", omzetHariIni);
        request.setAttribute("invoiceTerbaru", invoiceTerbaru);
    }

    private void muatDataGrooming(HttpServletRequest request) {
        int menunggu = 0;
        int berlangsung = 0;
        int selesai = 0;
        String filterTanggal = request.getParameter("tanggal");
        List<Map<String, String>> bookings = new ArrayList<>();
        try {
            bookingDAO.seedDataContohJikaKosong();
            bookings = bookingDAO.getDaftarBooking(filterTanggal, "GROOMING_ONLY");
            for (Map<String, String> b : bookings) {
                String st = b.get("status_oop");
                if ("DIJADWALKAN".equals(st)) menunggu++;
                else if ("BERLANGSUNG".equals(st)) berlangsung++;
                else if ("SELESAI".equals(st)) selesai++;
            }
        } catch (Exception e) {
            request.setAttribute("dbWarning", "Gagal memuat antrean grooming: " + e.getMessage());
        }
        request.setAttribute("daftarBooking", bookings);
        request.setAttribute("filterTanggal", filterTanggal != null ? filterTanggal : "");
        request.setAttribute("bookingMenunggu", menunggu);
        request.setAttribute("bookingProses", berlangsung);
        request.setAttribute("bookingSelesai", selesai);
    }

    private void muatDataDokter(HttpServletRequest request) {
        int menunggu = 0;
        int berlangsung = 0;
        int selesai = 0;
        String filterTanggal = request.getParameter("tanggal");
        List<Map<String, String>> bookings = new ArrayList<>();
        List<Map<String, String>> daftarRekam = new ArrayList<>();
        List<Map<String, String>> daftarHewan = new ArrayList<>();
        try {
            bookingDAO.seedDataContohJikaKosong();
            bookings = bookingDAO.getDaftarBooking(filterTanggal, "DOKTER_ONLY");
            daftarHewan = bookingDAO.getDaftarHewan();
            for (Map<String, String> b : bookings) {
                String st = b.get("status_oop");
                if ("DIJADWALKAN".equals(st)) menunggu++;
                else if ("BERLANGSUNG".equals(st)) berlangsung++;
                else if ("SELESAI".equals(st)) selesai++;
            }

            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "SELECT r.id_rekam, r.tanggal_periksa, r.keluhan, r.diagnosa, r.tindakan, r.resep_obat, r.catatan, "
                        + "h.nama_hewan, h.jenis_hewan, p.nama_pemilik, d.nama_dokter "
                        + "FROM rekam_kesehatan r "
                        + "JOIN hewan h ON r.id_hewan = h.id_hewan "
                        + "JOIN pemilik p ON h.id_pemilik = p.id_pemilik "
                        + "LEFT JOIN dokter_hewan d ON r.id_dokter = d.id_dokter "
                        + "WHERE h.jenis_hewan IN ('Kucing', 'Anjing') "
                        + "ORDER BY r.tanggal_periksa DESC LIMIT 20";
                try (PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"));
                    while (rs.next()) {
                        Map<String, String> row = new HashMap<>();
                        row.put("id_rekam", rs.getString("id_rekam"));
                        Timestamp ts = rs.getTimestamp("tanggal_periksa");
                        row.put("tanggal_periksa", ts != null ? ts.toLocalDateTime().format(fmt) : "-");
                        row.put("nama_hewan", rs.getString("nama_hewan"));
                        row.put("jenis_hewan", rs.getString("jenis_hewan"));
                        row.put("nama_pemilik", rs.getString("nama_pemilik"));
                        row.put("nama_dokter", rs.getString("nama_dokter") != null ? rs.getString("nama_dokter") : "-");
                        row.put("keluhan", rs.getString("keluhan"));
                        row.put("diagnosa", rs.getString("diagnosa"));
                        row.put("tindakan", rs.getString("tindakan") != null ? rs.getString("tindakan") : "-");
                        row.put("resep_obat", rs.getString("resep_obat") != null ? rs.getString("resep_obat") : "-");
                        daftarRekam.add(row);
                    }
                }
            }
        } catch (Exception e) {
            request.setAttribute("dbWarning", "Gagal memuat data dokter: " + e.getMessage());
        }
        request.setAttribute("daftarBooking", bookings);
        request.setAttribute("daftarRekam", daftarRekam);
        request.setAttribute("daftarHewan", daftarHewan);
        request.setAttribute("filterTanggal", filterTanggal != null ? filterTanggal : "");
        request.setAttribute("bookingMenunggu", menunggu);
        request.setAttribute("bookingProses", berlangsung);
        request.setAttribute("bookingSelesai", selesai);
    }

    private int queryInt(Connection conn, String sql) {
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    private BigDecimal queryDecimal(Connection conn, String sql) {
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getBigDecimal(1) != null ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }
}
