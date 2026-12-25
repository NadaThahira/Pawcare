package com.pawcare.produk;

import com.pawcare.config.DatabaseConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Servlet Etalase & Kasir Produk (Modul C — F03) untuk Admin dan Kasir.
 * Terintegrasi langsung dengan tabel produk, penjualan_produk, detail_penjualan_produk, dan invoice.
 */
@WebServlet(name = "ProdukKasirServlet", urlPatterns = {"/etalase"})
public class ProdukKasirServlet extends HttpServlet {

    private static final String CART_ATTR = "pawcareEtalaseCart";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        muatDataEtalase(request);
        request.getRequestDispatcher("/WEB-INF/views/etalase.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String aksi = request.getParameter("aksi");
        Map<String, Integer> cart = getCart(request.getSession(true));

        try {
            if ("tambah_keranjang".equals(aksi)) {
                String idProduk = request.getParameter("id_produk");
                int stokTersedia = getStokProduk(idProduk);
                int currentQty = cart.getOrDefault(idProduk, 0);
                if (currentQty + 1 > stokTersedia) {
                    throw new IllegalStateException("Stok tidak mencukupi (tersedia: " + stokTersedia + ").");
                }
                cart.put(idProduk, currentQty + 1);
                request.setAttribute("pesanSukses", "Produk ditambahkan ke keranjang kasir.");

            } else if ("kurangi_keranjang".equals(aksi)) {
                String idProduk = request.getParameter("id_produk");
                int qty = cart.getOrDefault(idProduk, 0) - 1;
                if (qty <= 0) cart.remove(idProduk);
                else cart.put(idProduk, qty);

            } else if ("hapus_keranjang".equals(aksi)) {
                cart.remove(request.getParameter("id_produk"));

            } else if ("checkout".equals(aksi)) {
                if (cart.isEmpty()) {
                    throw new IllegalStateException("Keranjang masih kosong.");
                }
                String idPemilik = request.getParameter("id_pemilik");
                if (idPemilik == null || idPemilik.isBlank()) {
                    throw new IllegalArgumentException("Pilih pelanggan terlebih dahulu.");
                }
                String idInvoice = prosesCheckout(idPemilik, cart);
                cart.clear();
                request.setAttribute("pesanSukses", "Checkout berhasil! Stok berkurang dan Invoice " + idInvoice + " otomatis masuk ke menu Transaksi & Pembayaran.");

            } else if ("restock".equals(aksi)) {
                String idProduk = request.getParameter("id_produk");
                String qtyStr = request.getParameter("jumlah_restock");
                int jumlahRestock = (qtyStr != null && !qtyStr.isBlank()) ? Integer.parseInt(qtyStr) : 12;
                if (jumlahRestock <= 0) {
                    throw new IllegalArgumentException("Jumlah restock harus lebih dari 0.");
                }
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement("UPDATE produk SET stok = stok + ? WHERE id_produk = ?")) {
                    ps.setInt(1, jumlahRestock);
                    ps.setString(2, idProduk);
                    ps.executeUpdate();
                }
                request.setAttribute("pesanSukses", "Stok produk " + idProduk + " berhasil ditambah +" + jumlahRestock + " pcs.");

            } else if ("tambah_produk".equals(aksi)) {
                String nama = request.getParameter("nama_produk");
                String kategori = request.getParameter("kategori_produk");
                BigDecimal harga = new BigDecimal(request.getParameter("harga"));
                int stok = Integer.parseInt(request.getParameter("stok"));
                String idBaru = "PRD-" + String.format("%03d", (int) (System.currentTimeMillis() % 900 + 100));
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(
                             "INSERT INTO produk (id_produk, nama_produk, kategori_produk, harga, stok, deskripsi) VALUES (?, ?, ?, ?, ?, '')")) {
                    ps.setString(1, idBaru);
                    ps.setString(2, nama.trim());
                    ps.setString(3, kategori);
                    ps.setBigDecimal(4, harga);
                    ps.setInt(5, stok);
                    ps.executeUpdate();
                }
                request.setAttribute("pesanSukses", "Produk baru " + nama + " (" + idBaru + ") berhasil ditambahkan.");
            }
        } catch (Exception e) {
            request.setAttribute("pesanError", e.getMessage());
        }

        muatDataEtalase(request);
        request.getRequestDispatcher("/WEB-INF/views/etalase.jsp").forward(request, response);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Integer> getCart(HttpSession session) {
        Object obj = session.getAttribute(CART_ATTR);
        if (obj instanceof Map<?, ?>) {
            return (Map<String, Integer>) obj;
        }
        Map<String, Integer> cart = new LinkedHashMap<>();
        session.setAttribute(CART_ATTR, cart);
        return cart;
    }

    private int getStokProduk(String idProduk) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT stok FROM produk WHERE id_produk = ?")) {
            ps.setString(1, idProduk);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("stok") : 0;
            }
        }
    }

    private String prosesCheckout(String idPemilik, Map<String, Integer> cart) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal total = BigDecimal.ZERO;
                Map<String, BigDecimal> hargaMap = new HashMap<>();
                Map<String, String> namaMap = new HashMap<>();

                for (Map.Entry<String, Integer> e : cart.entrySet()) {
                    try (PreparedStatement ps = conn.prepareStatement("SELECT nama_produk, harga, stok FROM produk WHERE id_produk = ? FOR UPDATE")) {
                        ps.setString(1, e.getKey());
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) throw new SQLException("Produk " + e.getKey() + " tidak ditemukan.");
                            int stok = rs.getInt("stok");
                            if (stok < e.getValue()) throw new SQLException("Stok " + rs.getString("nama_produk") + " tidak mencukupi.");
                            BigDecimal harga = rs.getBigDecimal("harga");
                            hargaMap.put(e.getKey(), harga);
                            namaMap.put(e.getKey(), rs.getString("nama_produk"));
                            total = total.add(harga.multiply(BigDecimal.valueOf(e.getValue())));
                        }
                    }
                }

                String idPenjualan = "POS" + String.format("%08d", System.currentTimeMillis() % 100000000L);
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO penjualan_produk (id_penjualan, id_pemilik, total_harga) VALUES (?, ?, ?)")) {
                    ps.setString(1, idPenjualan);
                    ps.setString(2, idPemilik);
                    ps.setBigDecimal(3, total);
                    ps.executeUpdate();
                }

                for (Map.Entry<String, Integer> e : cart.entrySet()) {
                    try (PreparedStatement psDet = conn.prepareStatement(
                            "INSERT INTO detail_penjualan_produk (id_penjualan, id_produk, jumlah, harga_satuan) VALUES (?, ?, ?, ?)")) {
                        psDet.setString(1, idPenjualan);
                        psDet.setString(2, e.getKey());
                        psDet.setInt(3, e.getValue());
                        psDet.setBigDecimal(4, hargaMap.get(e.getKey()));
                        psDet.executeUpdate();
                    }
                    try (PreparedStatement psUp = conn.prepareStatement("UPDATE produk SET stok = stok - ? WHERE id_produk = ?")) {
                        psUp.setInt(1, e.getValue());
                        psUp.setString(2, e.getKey());
                        psUp.executeUpdate();
                    }
                }

                // Buat Invoice otomatis agar langsung sinkron dengan menu Transaksi & Pembayaran
                String idInvoice = "INV" + String.format("%08d", (System.currentTimeMillis() + 7) % 100000000L);
                String nomorInvoice = "INV-" + LocalDate.now().toString().replace("-", "") + "-" + idPenjualan.substring(3, 7);
                try (PreparedStatement psInv = conn.prepareStatement(
                        "INSERT INTO invoice (id_invoice, nomor_invoice, id_pemilik, tanggal_invoice, total_tagihan, status_pembayaran) VALUES (?, ?, ?, CURDATE(), ?, 'Belum Lunas')")) {
                    psInv.setString(1, idInvoice);
                    psInv.setString(2, nomorInvoice);
                    psInv.setString(3, idPemilik);
                    psInv.setBigDecimal(4, total);
                    psInv.executeUpdate();
                }
                try (PreparedStatement psItem = conn.prepareStatement(
                        "INSERT INTO invoice_item (id_invoice, tipe_item, id_penjualan, deskripsi, jumlah, harga_satuan) VALUES (?, 'PenjualanProduk', ?, ?, 1, ?)")) {
                    psItem.setString(1, idInvoice);
                    psItem.setString(2, idPenjualan);
                    psItem.setString(3, "Pembelian Produk Etalase (" + cart.size() + " jenis · " + idPenjualan + ")");
                    psItem.setBigDecimal(4, total);
                    psItem.executeUpdate();
                }

                conn.commit();
                return idInvoice;
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    private void seedProdukJikaKosong(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM produk");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next() && rs.getInt(1) == 0) {
                String sql = "INSERT INTO produk (id_produk, nama_produk, kategori_produk, harga, stok, deskripsi) VALUES (?, ?, ?, ?, ?, ?)";
                Object[][] seed = {
                    {"PRD-001", "Royal Canin Indoor Cat 2kg", "ProdukMakanan", 245000, 12, "Pakan kering kucing dewasa"},
                    {"PRD-002", "ProPlan Adult Dog 3kg", "ProdukMakanan", 310000, 8, "Pakan anjing dewasa"},
                    {"PRD-003", "Kalung Kulit & Lonceng", "Aksesoris", 65000, 15, "Ukuran M, nyaman dipakai"},
                    {"PRD-004", "Sisir Slicker Anti-Kusut", "Aksesoris", 85000, 10, "Untuk bulu panjang kucing/anjing"},
                    {"PRD-005", "Vitamin Bulu Nutri-Plus", "ObatVitamin", 135000, 9, "Suplemen bulu dan nafsu makan"}
                };
                try (PreparedStatement ins = conn.prepareStatement(sql)) {
                    for (Object[] row : seed) {
                        ins.setString(1, (String) row[0]);
                        ins.setString(2, (String) row[1]);
                        ins.setString(3, (String) row[2]);
                        ins.setInt(4, (Integer) row[3]);
                        ins.setInt(5, (Integer) row[4]);
                        ins.setString(6, (String) row[5]);
                        ins.executeUpdate();
                    }
                }
            }
        }
    }

    private void muatDataEtalase(HttpServletRequest request) {
        String filterKat = request.getParameter("kategori");
        String q = request.getParameter("q");
        List<Map<String, String>> daftarProduk = new ArrayList<>();
        List<Map<String, String>> daftarPemilik = new ArrayList<>();
        Map<String, Map<String, String>> produkById = new HashMap<>();

        try (Connection conn = DatabaseConnection.getConnection()) {
            seedProdukJikaKosong(conn);
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM produk ORDER BY id_produk ASC");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> row = new HashMap<>();
                    row.put("id_produk", rs.getString("id_produk"));
                    row.put("nama_produk", rs.getString("nama_produk"));
                    row.put("kategori_produk", rs.getString("kategori_produk"));
                    row.put("harga", rs.getBigDecimal("harga").toPlainString());
                    row.put("stok", String.valueOf(rs.getInt("stok")));
                    produkById.put(row.get("id_produk"), row);

                    boolean matchKat = (filterKat == null || filterKat.isBlank() || "SEMUA".equals(filterKat) || filterKat.equals(row.get("kategori_produk")));
                    boolean matchQ = (q == null || q.isBlank() || row.get("nama_produk").toLowerCase().contains(q.toLowerCase()) || row.get("id_produk").toLowerCase().contains(q.toLowerCase()));
                    if (matchKat && matchQ) {
                        daftarProduk.add(row);
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement("SELECT id_pemilik, nama_pemilik FROM pemilik ORDER BY nama_pemilik ASC");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> p = new HashMap<>();
                    p.put("id_pemilik", rs.getString("id_pemilik"));
                    p.put("nama_pemilik", rs.getString("nama_pemilik"));
                    daftarPemilik.add(p);
                }
            }
        } catch (Exception e) {
            request.setAttribute("pesanError", "Gagal memuat etalase: " + e.getMessage());
        }

        Map<String, Integer> cart = getCart(request.getSession(true));
        List<Map<String, String>> cartItems = new ArrayList<>();
        BigDecimal cartTotal = BigDecimal.ZERO;
        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            Map<String, String> p = produkById.get(entry.getKey());
            if (p != null) {
                BigDecimal harga = new BigDecimal(p.get("harga"));
                BigDecimal sub = harga.multiply(BigDecimal.valueOf(entry.getValue()));
                cartTotal = cartTotal.add(sub);
                Map<String, String> item = new HashMap<>(p);
                item.put("qty", String.valueOf(entry.getValue()));
                item.put("subtotal", sub.toPlainString());
                cartItems.add(item);
            }
        }

        request.setAttribute("daftarProduk", daftarProduk);
        request.setAttribute("daftarPemilik", daftarPemilik);
        request.setAttribute("cartItems", cartItems);
        request.setAttribute("cartTotal", cartTotal);
        request.setAttribute("filterKat", filterKat != null ? filterKat : "SEMUA");
        request.setAttribute("q", q != null ? q : "");
    }
}
