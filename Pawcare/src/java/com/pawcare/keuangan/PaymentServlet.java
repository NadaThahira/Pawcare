package com.pawcare.keuangan;

import com.pawcare.config.DatabaseConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Servlet untuk halaman Pembayaran Online (Payment Gateway Midtrans)
 * dan endpoint webhook notifikasi pembayaran (/api/payment/webhook).
 */
@WebServlet(name = "PaymentServlet", urlPatterns = {"/pembayaran", "/api/payment/webhook"})
public class PaymentServlet extends HttpServlet {

    private final PaymentGatewayService gatewayService = new PaymentGatewayService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        muatDataHalaman(request);
        request.getRequestDispatcher("/pembayaran.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        if ("/api/payment/webhook".equals(request.getServletPath())) {
            tanganiWebhook(request, response);
            return;
        }

        String aksi = request.getParameter("aksi");
        try {
            if ("buat_invoice".equals(aksi)) {
                String idPemilik = request.getParameter("id_pemilik");
                BigDecimal total = new BigDecimal(request.getParameter("total_tagihan"));
                String idInvoice = generateId("INV");
                String nomorInvoice = "INV-" + LocalDate.now().toString().replace("-", "") + "-" + idInvoice.substring(3);

                try (Connection conn = DatabaseConnection.getConnection()) {
                    KeuanganService keuanganService = new KeuanganService(conn);
                    Invoice inv = new Invoice(idInvoice, nomorInvoice, idPemilik, LocalDate.now(), total);
                    keuanganService.simpanInvoice(inv);
                }
                request.setAttribute("pesanSukses", "Invoice " + idInvoice + " (" + nomorInvoice + ") berhasil dibuat.");

            } else if ("bayar_gateway".equals(aksi)) {
                String idInvoice = request.getParameter("id_invoice");
                String metode = request.getParameter("metode");
                String namaPelanggan = request.getParameter("nama_pelanggan");

                try (Connection conn = DatabaseConnection.getConnection()) {
                    KeuanganService keuanganService = new KeuanganService(conn);
                    Invoice inv = keuanganService.cariInvoice(idInvoice);
                    if (inv == null) {
                        throw new IllegalArgumentException("Invoice " + idInvoice + " tidak ditemukan.");
                    }
                    if (inv.getStatusPembayaran() == StatusInvoice.LUNAS) {
                        throw new IllegalStateException("Invoice " + idInvoice + " sudah berstatus Lunas.");
                    }

                    String orderId = inv.getIdInvoice() + "-" + (System.currentTimeMillis() % 100000);
                    PaymentGatewayService.PaymentResult hasil = gatewayService.buatTransaksi(
                            orderId,
                            inv.getTotalTagihan(),
                            namaPelanggan,
                            metode
                    );

                    request.setAttribute("hasilGateway", hasil);
                    request.setAttribute("gatewayInvoiceId", inv.getIdInvoice());
                    request.setAttribute("gatewayMetode", metode);
                    request.setAttribute("gatewayNominal", inv.getTotalTagihan());

                    if (hasil.isSukses()) {
                        request.setAttribute("pesanSukses", hasil.getPesan());
                    } else {
                        request.setAttribute("pesanError", hasil.getPesan());
                    }
                }

            } else if ("gabung_tagihan".equals(aksi)) {
                String idPemilik = request.getParameter("id_pemilik");
                try (Connection conn = DatabaseConnection.getConnection()) {
                    KeuanganService keuanganService = new KeuanganService(conn);
                    String idGabungan = keuanganService.gabungTagihan(idPemilik);
                    if (idGabungan == null) {
                        request.setAttribute("pesanError",
                                "Tidak ada tagihan booking selesai atau penjualan produk yang bisa digabung untuk pemilik ini.");
                    } else {
                        request.setAttribute("pesanSukses",
                                "Tagihan gabungan " + idGabungan + " berhasil dibuat.");
                    }
                }
            } else if ("konfirmasi_lunas".equals(aksi)) {
                String idInvoice = request.getParameter("id_invoice");
                String metode = request.getParameter("metode");
                String referensi = request.getParameter("referensi");
                String infoKembalian = "";

                try (Connection conn = DatabaseConnection.getConnection()) {
                    KeuanganService keuanganService = new KeuanganService(conn);
                    Invoice inv = keuanganService.cariInvoice(idInvoice);
                    if (inv == null) {
                        throw new IllegalArgumentException("Invoice tidak ditemukan.");
                    }

                    Pembayaran pembayaran = buatObjekPembayaran(
                            generateId("PAY"),
                            inv.getIdInvoice(),
                            inv.getTotalTagihan(),
                            metode,
                            referensi
                    );
                    if (pembayaran instanceof Tunai) {
                        String uangStr = request.getParameter("uang_diterima");
                        BigDecimal uangDiterima = (uangStr == null || uangStr.isBlank())
                                ? null : new BigDecimal(uangStr.trim());
                        BigDecimal kembali = ((Tunai) pembayaran).hitungKembalian(uangDiterima);
                        infoKembalian = " Kembalian: Rp" + kembali.toPlainString() + ".";
                    }

                    if (!keuanganService.simpanPembayaran(pembayaran)) {
                        throw new IllegalStateException(
                                "Pembayaran ditolak: jumlah tidak sama dengan total tagihan atau invoice sudah lunas.");
                    }
                }
                request.setAttribute("pesanSukses",
                        "Pembayaran untuk invoice " + idInvoice + " berhasil dikonfirmasi LUNAS (Ref: "
                        + referensi + ")." + infoKembalian);
            }
        } catch (Exception e) {
            request.setAttribute("pesanError", "Gagal memproses: " + e.getMessage());
        }

        muatDataHalaman(request);
        request.getRequestDispatcher("/pembayaran.jsp").forward(request, response);
    }

    /**
     * Endpoint REST Webhook yang dipanggil otomatis oleh server Midtrans
     * ketika status pembayaran berubah (settlement / capture / expire).
     */
    private void tanganiWebhook(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        String json = sb.toString();

        String orderId = PaymentGatewayService.extractJsonString(json, "order_id");
        String statusCode = PaymentGatewayService.extractJsonString(json, "status_code");
        String grossAmount = PaymentGatewayService.extractJsonString(json, "gross_amount");
        String signatureKey = PaymentGatewayService.extractJsonString(json, "signature_key");
        String transactionStatus = PaymentGatewayService.extractJsonString(json, "transaction_status");
        String paymentType = PaymentGatewayService.extractJsonString(json, "payment_type");

        if (!gatewayService.verifikasiSignatureWebhook(orderId, statusCode, grossAmount, signatureKey)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("{\"status\":\"error\",\"message\":\"Signature tidak valid\"}");
            return;
        }

        if ("settlement".equalsIgnoreCase(transactionStatus) || "capture".equalsIgnoreCase(transactionStatus)) {
            String idInvoice = orderId.contains("-") ? orderId.substring(0, orderId.indexOf('-')) : orderId;
            try (Connection conn = DatabaseConnection.getConnection()) {
                KeuanganService keuanganService = new KeuanganService(conn);
                Invoice inv = keuanganService.cariInvoice(idInvoice);
                if (inv != null && inv.getStatusPembayaran() != StatusInvoice.LUNAS) {
                    String metode = paymentType.toLowerCase().contains("qris") ? "QRIS" : "Transfer Bank";
                    Pembayaran p = buatObjekPembayaran(
                            generateId("PAY"),
                            inv.getIdInvoice(),
                            inv.getTotalTagihan(),
                            metode,
                            "MIDTRANS-" + orderId
                    );
                    keuanganService.simpanPembayaran(p);
                }
            } catch (SQLException e) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}");
                return;
            }
        }

        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().write("{\"status\":\"ok\",\"order_id\":\"" + orderId + "\"}");
    }

    private Pembayaran buatObjekPembayaran(String idPembayaran, String idInvoice,
                                           BigDecimal jumlah, String metode, String referensi) {
        if ("QRIS".equalsIgnoreCase(metode)) {
            return new QRIS(idPembayaran, idInvoice, jumlah, referensi);
        } else if ("Transfer Bank".equalsIgnoreCase(metode)) {
            return new TransferBank(idPembayaran, idInvoice, jumlah, referensi);
        }
        return new Tunai(idPembayaran, idInvoice, jumlah);
    }

    private String generateId(String prefix) {
        long suffix = System.currentTimeMillis() % 100000000L;
        return prefix + String.format("%08d", suffix);
    }

    private void muatDataHalaman(HttpServletRequest request) {
        request.setAttribute("liveSandbox", PaymentGatewayConfig.isLiveSandboxConfigured());
        List<Map<String, String>> daftarInvoice = new ArrayList<>();
        List<Map<String, String>> daftarPemilik = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sqlInv = "SELECT i.id_invoice, i.nomor_invoice, i.id_pemilik, p.nama_pemilik, "
                    + "i.tanggal_invoice, i.total_tagihan, i.status_pembayaran "
                    + "FROM invoice i LEFT JOIN pemilik p ON i.id_pemilik = p.id_pemilik "
                    + "ORDER BY i.tanggal_invoice DESC, i.id_invoice DESC";
            try (PreparedStatement ps = conn.prepareStatement(sqlInv);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> row = new HashMap<>();
                    row.put("id_invoice", rs.getString("id_invoice"));
                    row.put("nomor_invoice", rs.getString("nomor_invoice"));
                    row.put("id_pemilik", rs.getString("id_pemilik"));
                    row.put("nama_pemilik", rs.getString("nama_pemilik") != null ? rs.getString("nama_pemilik") : "-");
                    row.put("tanggal_invoice", String.valueOf(rs.getDate("tanggal_invoice")));
                    row.put("total_tagihan", String.valueOf(rs.getBigDecimal("total_tagihan")));
                    row.put("status_pembayaran", rs.getString("status_pembayaran"));
                    daftarInvoice.add(row);
                }
            }

            String sqlPemilik = "SELECT id_pemilik, nama_pemilik FROM pemilik ORDER BY nama_pemilik ASC";
            try (PreparedStatement ps = conn.prepareStatement(sqlPemilik);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> row = new HashMap<>();
                    row.put("id_pemilik", rs.getString("id_pemilik"));
                    row.put("nama_pemilik", rs.getString("nama_pemilik"));
                    daftarPemilik.add(row);
                }
            }
        } catch (SQLException e) {
            request.setAttribute("pesanError", "Gagal memuat data dari pawcare_db: " + e.getMessage());
        }

        request.setAttribute("daftarInvoice", daftarInvoice);
        request.setAttribute("daftarPemilik", daftarPemilik);
    }
}
