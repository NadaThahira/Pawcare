package com.pawcare.keuangan;

import com.pawcare.config.DatabaseConnection;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet Laporan Transaksi (Modul E — F06).
 * Mengambil data terintegrasi dari view v_laporan_transaksi / tabel invoice + pembayaran.
 */
@WebServlet(name = "LaporanServlet", urlPatterns = {"/LaporanServlet"})
public class LaporanServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String dari = request.getParameter("dari");
        String sampai = request.getParameter("sampai");
        String statusFilter = request.getParameter("status");

        List<Map<String, String>> daftarLaporan = new ArrayList<>();
        BigDecimal totalPendapatanLunas = BigDecimal.ZERO;
        BigDecimal totalBelumLunas = BigDecimal.ZERO;
        int jumlahLunas = 0;
        int jumlahBelumLunas = 0;

        StringBuilder sql = new StringBuilder(
                "SELECT i.id_invoice, i.nomor_invoice, i.tanggal_invoice, p.nama_pemilik, "
                + "i.total_tagihan, i.status_pembayaran, COALESCE(pb.metode_pembayaran, '-') AS metode_pembayaran, "
                + "COALESCE(pb.referensi_pembayaran, '-') AS referensi "
                + "FROM invoice i "
                + "JOIN pemilik p ON i.id_pemilik = p.id_pemilik "
                + "LEFT JOIN pembayaran pb ON i.id_invoice = pb.id_invoice WHERE 1=1 "
        );

        List<String> params = new ArrayList<>();
        if (dari != null && !dari.isBlank()) {
            sql.append("AND i.tanggal_invoice >= ? ");
            params.add(dari.trim());
        }
        if (sampai != null && !sampai.isBlank()) {
            sql.append("AND i.tanggal_invoice <= ? ");
            params.add(sampai.trim());
        }
        if (statusFilter != null && !statusFilter.isBlank() && !"SEMUA".equalsIgnoreCase(statusFilter)) {
            sql.append("AND i.status_pembayaran = ? ");
            params.add(statusFilter.trim());
        }
        sql.append("ORDER BY i.tanggal_invoice DESC, i.id_invoice DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int idx = 0; idx < params.size(); idx++) {
                ps.setString(idx + 1, params.get(idx));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> row = new HashMap<>();
                    BigDecimal total = rs.getBigDecimal("total_tagihan");
                    String status = rs.getString("status_pembayaran");

                    row.put("id_invoice", rs.getString("id_invoice"));
                    row.put("nomor_invoice", rs.getString("nomor_invoice"));
                    row.put("tanggal_invoice", rs.getString("tanggal_invoice"));
                    row.put("nama_pemilik", rs.getString("nama_pemilik"));
                    row.put("total_tagihan", total != null ? total.toPlainString() : "0");
                    row.put("status_pembayaran", status);
                    row.put("metode_pembayaran", rs.getString("metode_pembayaran"));
                    row.put("referensi", rs.getString("referensi"));
                    daftarLaporan.add(row);

                    if ("Lunas".equalsIgnoreCase(status) && total != null) {
                        totalPendapatanLunas = totalPendapatanLunas.add(total);
                        jumlahLunas++;
                    } else if ("Belum Lunas".equalsIgnoreCase(status) && total != null) {
                        totalBelumLunas = totalBelumLunas.add(total);
                        jumlahBelumLunas++;
                    }
                }
            }
        } catch (Exception e) {
            request.setAttribute("pesanError", "Gagal memuat laporan dari database: " + e.getMessage());
        }

        request.setAttribute("daftarLaporan", daftarLaporan);
        request.setAttribute("totalPendapatanLunas", totalPendapatanLunas);
        request.setAttribute("totalBelumLunas", totalBelumLunas);
        request.setAttribute("jumlahLunas", jumlahLunas);
        request.setAttribute("jumlahBelumLunas", jumlahBelumLunas);
        request.setAttribute("filterDari", dari != null ? dari : "");
        request.setAttribute("filterSampai", sampai != null ? sampai : "");
        request.setAttribute("filterStatus", statusFilter != null ? statusFilter : "SEMUA");

        request.getRequestDispatcher("/Laporan.jsp").forward(request, response);
    }
}
