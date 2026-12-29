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
                try (Connection conn = DatabaseConnection.getConnection()) {
                    conn.setAutoCommit(false);
                    try {
                        try (PreparedStatement ps = conn.prepareStatement(
                                "INSERT INTO produk (id_produk, nama_produk, kategori_produk, harga, stok, deskripsi) VALUES (?, ?, ?, ?, ?, '')")) {
                            ps.setString(1, idBaru);
                            ps.setString(2, nama.trim());
                            ps.setString(3, kategori);
                            ps.setBigDecimal(4, harga);
                            ps.setInt(5, stok);
                            ps.executeUpdate();
                        }
                        simpanDetailSubkategori(conn, idBaru, kategori, request);
                        conn.commit();
                    } catch (Exception ex) {
                        conn.rollback();
                        throw ex;
                    }
                }
                request.setAttribute("pesanSukses", "Produk baru " + nama + " (" + idBaru + ") berhasil ditambahkan.");

            } else if ("ubah_produk".equals(aksi)) {
                String idProduk = request.getParameter("id_produk");
                String namaBaru = request.getParameter("nama_produk");
                String hargaStr = request.getParameter("harga");
                if (idProduk == null || idProduk.isBlank() || namaBaru == null || namaBaru.isBlank()) {
                    throw new IllegalArgumentException("ID produk dan nama produk wajib diisi.");
                }
                BigDecimal hargaBaru = new BigDecimal(hargaStr);
                if (hargaBaru.compareTo(BigDecimal.ZERO) < 0) {
                    throw new IllegalArgumentException("Harga produk tidak boleh negatif.");
                }
                try (Connection conn = DatabaseConnection.getConnection()) {
                    conn.setAutoCommit(false);
                    try {
                        String kategori = request.getParameter("kategori_produk");
                        try (PreparedStatement ps = conn.prepareStatement("UPDATE produk SET nama_produk = ?, harga = ? WHERE id_produk = ?")) {
                            ps.setString(1, namaBaru.trim());
                            ps.setBigDecimal(2, hargaBaru);
                            ps.setString(3, idProduk.trim());
                            int updated = ps.executeUpdate();
                            if (updated == 0) {
                                throw new IllegalArgumentException("Produk " + idProduk + " tidak ditemukan.");
                            }
                        }
                        if (kategori == null || kategori.isBlank()) {
                            try (PreparedStatement pKat = conn.prepareStatement("SELECT kategori_produk FROM produk WHERE id_produk = ?")) {
                                pKat.setString(1, idProduk.trim());
                                try (ResultSet rs = pKat.executeQuery()) {
                                    if (rs.next()) kategori = rs.getString("kategori_produk");
                                }
                            }
                        }
                        if (kategori != null && !kategori.isBlank()) {
                            simpanDetailSubkategori(conn, idProduk.trim(), kategori, request);
                        }
                        conn.commit();
                    } catch (Exception ex) {
                        conn.rollback();
                        throw ex;
                    }
                }
                request.setAttribute("pesanSukses", "Data produk " + idProduk + " berhasil diperbarui.");

            } else if ("hapus_produk".equals(aksi)) {
                String idProduk = request.getParameter("id_produk");
                if (idProduk == null || idProduk.isBlank()) {
                    throw new IllegalArgumentException("ID produk tidak valid.");
                }
                try (Connection conn = DatabaseConnection.getConnection()) {
                    try (PreparedStatement cek = conn.prepareStatement("SELECT COUNT(*) FROM detail_penjualan_produk WHERE id_produk = ?")) {
                        cek.setString(1, idProduk.trim());
                        try (ResultSet rs = cek.executeQuery()) {
                            if (rs.next() && rs.getInt(1) > 0) {
                                throw new IllegalStateException("Produk " + idProduk + " tidak dapat dihapus karena sudah tercatat pada riwayat transaksi penjualan.");
                            }
                        }
                    }
                    try (PreparedStatement del = conn.prepareStatement("DELETE FROM produk WHERE id_produk = ?")) {
                        del.setString(1, idProduk.trim());
                        int deleted = del.executeUpdate();
                        if (deleted == 0) {
                            throw new IllegalArgumentException("Produk " + idProduk + " tidak ditemukan.");
                        }
                    }
                }
                cart.remove(idProduk.trim());
                request.setAttribute("pesanSukses", "Produk " + idProduk + " berhasil dihapus dari katalog.");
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

    private void simpanDetailSubkategori(Connection conn, String idProduk, String kategori, HttpServletRequest request)
            throws SQLException {
        if ("ProdukMakanan".equals(kategori)) {
            String beratStr = request.getParameter("berat_gram");
            int beratGram = (beratStr != null && !beratStr.isBlank()) ? Integer.parseInt(beratStr.trim()) : 500;
            if (beratGram <= 0) {
                throw new IllegalArgumentException("Berat makanan (gram) harus lebih dari 0.");
            }
            String rasa = request.getParameter("rasa");
            String targetUsia = request.getParameter("target_usia");
            if (targetUsia == null || targetUsia.isBlank()) targetUsia = "Semua Usia";
            String expStr = request.getParameter("tanggal_kadaluarsa_makanan");
            java.sql.Date tglExp = (expStr != null && !expStr.isBlank())
                    ? java.sql.Date.valueOf(expStr.trim())
                    : java.sql.Date.valueOf(LocalDate.now().plusYears(1));

            String sql = "INSERT INTO produk_makanan (id_produk, berat_gram, rasa, target_usia, tanggal_kadaluarsa) "
                    + "VALUES (?, ?, ?, ?, ?) "
                    + "ON DUPLICATE KEY UPDATE berat_gram = VALUES(berat_gram), rasa = VALUES(rasa), "
                    + "target_usia = VALUES(target_usia), tanggal_kadaluarsa = VALUES(tanggal_kadaluarsa)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idProduk);
                ps.setInt(2, beratGram);
                ps.setString(3, rasa != null ? rasa.trim() : "");
                ps.setString(4, targetUsia.trim());
                ps.setDate(5, tglExp);
                ps.executeUpdate();
            }
        } else if ("Aksesoris".equals(kategori)) {
            String ukuran = request.getParameter("ukuran");
            String warna = request.getParameter("warna");
            String bahan = request.getParameter("bahan");

            String sql = "INSERT INTO aksesoris (id_produk, ukuran, warna, bahan) VALUES (?, ?, ?, ?) "
                    + "ON DUPLICATE KEY UPDATE ukuran = VALUES(ukuran), warna = VALUES(warna), bahan = VALUES(bahan)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idProduk);
                ps.setString(2, ukuran != null ? ukuran.trim() : "");
                ps.setString(3, warna != null ? warna.trim() : "");
                ps.setString(4, bahan != null ? bahan.trim() : "");
                ps.executeUpdate();
            }
        } else if ("ObatVitamin".equals(kategori)) {
            String dosis = request.getParameter("dosis");
            if (dosis == null || dosis.isBlank()) {
                throw new IllegalArgumentException("Dosis wajib diisi untuk produk Obat & Vitamin.");
            }
            String komposisi = request.getParameter("komposisi");
            String expStr = request.getParameter("tanggal_kadaluarsa_obat");
            java.sql.Date tglExp = (expStr != null && !expStr.isBlank())
                    ? java.sql.Date.valueOf(expStr.trim())
                    : java.sql.Date.valueOf(LocalDate.now().plusYears(1));
            boolean butuhResep = "1".equals(request.getParameter("butuh_resep"))
                    || "on".equalsIgnoreCase(request.getParameter("butuh_resep"));

            String sql = "INSERT INTO obat_vitamin (id_produk, dosis, komposisi, tanggal_kadaluarsa, butuh_resep) "
                    + "VALUES (?, ?, ?, ?, ?) "
                    + "ON DUPLICATE KEY UPDATE dosis = VALUES(dosis), komposisi = VALUES(komposisi), "
                    + "tanggal_kadaluarsa = VALUES(tanggal_kadaluarsa), butuh_resep = VALUES(butuh_resep)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idProduk);
                ps.setString(2, dosis.trim());
                ps.setString(3, komposisi != null ? komposisi.trim() : "");
                ps.setDate(4, tglExp);
                ps.setBoolean(5, butuhResep);
                ps.executeUpdate();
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
            String sqlProduk = "SELECT p.*, "
                    + "pm.berat_gram, pm.rasa, pm.target_usia, pm.tanggal_kadaluarsa AS exp_makanan, "
                    + "a.ukuran, a.warna, a.bahan, "
                    + "o.dosis, o.komposisi, o.tanggal_kadaluarsa AS exp_obat, o.butuh_resep "
                    + "FROM produk p "
                    + "LEFT JOIN produk_makanan pm ON p.id_produk = pm.id_produk "
                    + "LEFT JOIN aksesoris a ON p.id_produk = a.id_produk "
                    + "LEFT JOIN obat_vitamin o ON p.id_produk = o.id_produk "
                    + "ORDER BY p.id_produk ASC";
            try (PreparedStatement ps = conn.prepareStatement(sqlProduk);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> row = new HashMap<>();
                    String kat = rs.getString("kategori_produk");
                    row.put("id_produk", rs.getString("id_produk"));
                    row.put("nama_produk", rs.getString("nama_produk"));
                    row.put("kategori_produk", kat);
                    row.put("harga", rs.getBigDecimal("harga").toPlainString());
                    row.put("stok", String.valueOf(rs.getInt("stok")));

                    String beratGram = rs.getObject("berat_gram") != null ? String.valueOf(rs.getInt("berat_gram")) : "";
                    String rasa = rs.getString("rasa") != null ? rs.getString("rasa") : "";
                    String targetUsia = rs.getString("target_usia") != null ? rs.getString("target_usia") : "Semua Usia";
                    String expMakanan = rs.getDate("exp_makanan") != null ? rs.getDate("exp_makanan").toString() : "";

                    String ukuran = rs.getString("ukuran") != null ? rs.getString("ukuran") : "";
                    String warna = rs.getString("warna") != null ? rs.getString("warna") : "";
                    String bahan = rs.getString("bahan") != null ? rs.getString("bahan") : "";

                    String dosis = rs.getString("dosis") != null ? rs.getString("dosis") : "";
                    String komposisi = rs.getString("komposisi") != null ? rs.getString("komposisi") : "";
                    String expObat = rs.getDate("exp_obat") != null ? rs.getDate("exp_obat").toString() : "";
                    boolean butuhResep = rs.getObject("butuh_resep") != null && rs.getBoolean("butuh_resep");

                    row.put("berat_gram", beratGram);
                    row.put("rasa", rasa);
                    row.put("target_usia", targetUsia);
                    row.put("exp_makanan", expMakanan);
                    row.put("ukuran", ukuran);
                    row.put("warna", warna);
                    row.put("bahan", bahan);
                    row.put("dosis", dosis);
                    row.put("komposisi", komposisi);
                    row.put("exp_obat", expObat);
                    row.put("butuh_resep", butuhResep ? "1" : "0");

                    StringBuilder info = new StringBuilder();
                    if ("ProdukMakanan".equals(kat) && !beratGram.isEmpty()) {
                        info.append(beratGram).append("g");
                        if (!rasa.isEmpty()) info.append(" · ").append(rasa);
                        if (!targetUsia.isEmpty()) info.append(" · ").append(targetUsia);
                        if (!expMakanan.isEmpty()) info.append(" · Exp: ").append(expMakanan);
                    } else if ("Aksesoris".equals(kat) && (!ukuran.isEmpty() || !bahan.isEmpty() || !warna.isEmpty())) {
                        if (!ukuran.isEmpty()) info.append("Ukuran ").append(ukuran);
                        if (!warna.isEmpty()) info.append(info.length() > 0 ? " · " : "").append(warna);
                        if (!bahan.isEmpty()) info.append(info.length() > 0 ? " · " : "").append(bahan);
                    } else if ("ObatVitamin".equals(kat) && !dosis.isEmpty()) {
                        info.append("Dosis: ").append(dosis).append(butuhResep ? " · Perlu Resep" : " · Bebas");
                        if (!expObat.isEmpty()) info.append(" · Exp: ").append(expObat);
                    }
                    row.put("info_spesifik", info.toString());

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
