<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="java.math.BigDecimal"%>
<%@page import="com.pawcare.auth.AuthServlet"%>
<%@page import="com.pawcare.auth.Role"%>
<%@page import="com.pawcare.auth.User"%>
<%@page import="com.pawcare.config.SecurityUtil"%>
<%
    String ctx = request.getContextPath();
    User currentUser = (session != null && session.getAttribute(AuthServlet.SESSION_USER) instanceof User)
            ? (User) session.getAttribute(AuthServlet.SESSION_USER) : null;
    boolean isAdmin = currentUser != null && currentUser.getRole() == Role.ADMIN;

    List<Map<String, String>> daftarProduk = (List<Map<String, String>>) request.getAttribute("daftarProduk");
    List<Map<String, String>> daftarPemilik = (List<Map<String, String>>) request.getAttribute("daftarPemilik");
    List<Map<String, String>> cartItems = (List<Map<String, String>>) request.getAttribute("cartItems");
    BigDecimal cartTotal = request.getAttribute("cartTotal") != null ? (BigDecimal) request.getAttribute("cartTotal") : BigDecimal.ZERO;
    String filterKat = request.getAttribute("filterKat") != null ? (String) request.getAttribute("filterKat") : "SEMUA";
    String q = request.getAttribute("q") != null ? (String) request.getAttribute("q") : "";
    String pesanSukses = (String) request.getAttribute("pesanSukses");
    String pesanError = (String) request.getAttribute("pesanError");

    int totalQtyInCart = 0;
    if (cartItems != null) {
        for (Map<String, String> it : cartItems) {
            totalQtyInCart += Integer.parseInt(it.get("qty"));
        }
    }
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Etalase &amp; Kasir Produk — PawCare</title>
    <link rel="stylesheet" href="<%= ctx %>/css/pawcare.css?v=20261209c">
</head>
<body>
<div class="app-shell">
    <jsp:include page="/navbar.jsp">
        <jsp:param name="menu" value="etalase" />
    </jsp:include>

    <div class="main-area">
        <header class="page-header">
            <div>
                <div class="breadcrumb"><%= isAdmin ? "Admin" : "Kasir" %> / Etalase &amp; Kasir Produk</div>
                <h1 class="page-title">Etalase &amp; Kasir Pet Shop</h1>
                <p class="page-subtitle">Pilih produk ke nota transaksi di sebelah kanan. Checkout otomatis memotong stok dan menerbitkan invoice pembayaran.</p>
            </div>
            <div style="display:flex;gap:8px;flex-wrap:wrap;">
                <button type="button" class="btn" onclick="openAddProductModal()">+ Produk Baru</button>
                <a href="<%= ctx %>/pembayaran" class="btn btn-secondary">Transaksi &amp; Pembayaran</a>
            </div>
        </header>

        <main class="page-body">
            <% if (pesanSukses != null) { %>
                <div class="alert alert-success"><%= SecurityUtil.escapeHtml(pesanSukses) %></div>
            <% } %>
            <% if (pesanError != null) { %>
                <div class="alert alert-error"><%= SecurityUtil.escapeHtml(pesanError) %></div>
            <% } %>

            <!-- Unified POS Utility Bar: Instant Search + 1-Click Category Pill Tabs -->
            <section class="utility-bar">
                <form method="get" action="<%= ctx %>/etalase" style="display:flex;gap:8px;flex:1;min-width:240px;max-width:380px;margin:0;">
                    <input type="hidden" name="kategori" value="<%= SecurityUtil.escapeHtml(filterKat) %>">
                    <div class="search-box" style="max-width:none;">
                        <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/>
                        </svg>
                        <input type="text" name="q" value="<%= SecurityUtil.escapeHtml(q) %>" placeholder="Cari nama produk atau kode SKU...">
                    </div>
                    <button type="submit" class="btn btn-sm">Cari</button>
                </form>

                <nav class="pill-tabs" aria-label="Filter Kategori Produk">
                    <a href="<%= ctx %>/etalase?kategori=SEMUA" class="pill-tab <%= "SEMUA".equals(filterKat) ? "active" : "" %>">Semua</a>
                    <a href="<%= ctx %>/etalase?kategori=ProdukMakanan" class="pill-tab <%= "ProdukMakanan".equals(filterKat) ? "active" : "" %>">Makanan Hewan</a>
                    <a href="<%= ctx %>/etalase?kategori=ObatVitamin" class="pill-tab <%= "ObatVitamin".equals(filterKat) ? "active" : "" %>">Vitamin &amp; Obat</a>
                    <a href="<%= ctx %>/etalase?kategori=Aksesoris" class="pill-tab <%= "Aksesoris".equals(filterKat) ? "active" : "" %>">Aksesoris</a>
                </nav>
            </section>

            <!-- Split-Screen POS Workspace: Left Product Tile Shelf + Right Sticky Receipt Ticket -->
            <div class="pos-layout">
                <!-- Left: Visual Product Tile Grid -->
                <section>
                    <% if (daftarProduk == null || daftarProduk.isEmpty()) { %>
                        <div class="panel empty-state">
                            <div class="empty-state-title">Produk tidak ditemukan</div>
                            <p>Ubah filter kategori atau kata kunci pencarian, atau tambahkan produk baru ke etalase.</p>
                        </div>
                    <% } else { %>
                        <div class="pos-grid">
                            <% for (Map<String, String> p : daftarProduk) {
                                int stok = Integer.parseInt(p.get("stok"));
                                String katRaw = p.get("kategori_produk");
                                String katLabel = "ProdukMakanan".equals(katRaw) ? "Makanan Hewan"
                                        : ("ObatVitamin".equals(katRaw) ? "Vitamin & Obat" : "Aksesoris");
                                double hargaNum = Double.parseDouble(p.get("harga"));
                            %>
                            <article class="pos-tile <%= stok <= 0 ? "out-of-stock" : "" %>">
                                <div>
                                    <div class="pos-tile-top">
                                        <span class="code-chip"><%= SecurityUtil.escapeHtml(p.get("id_produk")) %></span>
                                        <span class="badge <%= stok <= 0 ? "badge-error" : (stok <= 4 ? "badge-warning" : "badge-success") %> tnum">
                                            <%= stok <= 0 ? "Stok Habis" : (stok <= 4 ? "Sisa " + stok : stok + " stok") %>
                                        </span>
                                    </div>
                                    <div class="pos-tile-cat" style="margin-top:10px;"><%= katLabel %></div>
                                    <h3 class="pos-tile-name"><%= SecurityUtil.escapeHtml(p.get("nama_produk")) %></h3>
                                </div>

                                <div class="pos-tile-foot">
                                    <div>
                                        <div class="pos-tile-price">Rp <%= String.format("%,.0f", hargaNum) %></div>
                                        <button type="button"
                                                onclick="openRestockModal('<%= SecurityUtil.escapeHtml(p.get("id_produk")) %>','<%= SecurityUtil.escapeHtml(p.get("nama_produk")) %>')"
                                                style="background:none;border:none;color:var(--text-secondary);font-size:11.5px;cursor:pointer;padding:0;margin-top:2px;text-decoration:underline;">
                                            + Restock
                                        </button>
                                    </div>

                                    <form method="post" action="<%= ctx %>/etalase" style="margin:0;">
                                        <input type="hidden" name="aksi" value="tambah_keranjang">
                                        <input type="hidden" name="id_produk" value="<%= SecurityUtil.escapeHtml(p.get("id_produk")) %>">
                                        <button type="submit" class="btn btn-sm btn-primary" <%= stok <= 0 ? "disabled" : "" %>>
                                            + Tambah
                                        </button>
                                    </form>
                                </div>
                            </article>
                            <% } %>
                        </div>
                    <% } %>
                </section>

                <!-- Right: Sticky Cashier Receipt / Nota Transaksi -->
                <aside class="pos-receipt">
                    <div class="pos-receipt-head">
                        <div>
                            <div style="font-size:10.5px;text-transform:uppercase;letter-spacing:0.06em;opacity:0.75;">Nota Transaksi</div>
                            <div style="font-family:var(--font-display);font-size:15px;font-weight:700;">Keranjang Kasir</div>
                        </div>
                        <span class="badge" style="background:rgba(255,255,255,0.16);color:#FFFFFF;"><%= totalQtyInCart %> pcs</span>
                    </div>

                    <div class="pos-receipt-body">
                        <% if (cartItems == null || cartItems.isEmpty()) { %>
                            <div class="empty-state" style="padding:28px 10px;">
                                <div class="empty-state-title">Belum ada produk dipilih</div>
                                <p style="font-size:12.5px;">Klik tombol <strong>+ Tambah</strong> pada produk di etalase kiri untuk mulai menyusun nota pelanggan.</p>
                            </div>
                        <% } else { %>
                            <div>
                                <% for (Map<String, String> item : cartItems) {
                                    double hSatuan = Double.parseDouble(item.get("harga"));
                                    double subTot = Double.parseDouble(item.get("subtotal"));
                                %>
                                <div class="receipt-line">
                                    <div style="min-width:0;flex:1;">
                                        <div style="font-weight:600;font-size:13px;color:var(--text-primary);"><%= SecurityUtil.escapeHtml(item.get("nama_produk")) %></div>
                                        <div class="tnum" style="font-size:11.5px;color:var(--text-secondary);">
                                            @ Rp <%= String.format("%,.0f", hSatuan) %> &middot; <strong>Rp <%= String.format("%,.0f", subTot) %></strong>
                                        </div>
                                    </div>

                                    <div class="qty-stepper">
                                        <form method="post" action="<%= ctx %>/etalase" style="margin:0;">
                                            <input type="hidden" name="aksi" value="kurangi_keranjang">
                                            <input type="hidden" name="id_produk" value="<%= SecurityUtil.escapeHtml(item.get("id_produk")) %>">
                                            <button type="submit" title="Kurangi">&minus;</button>
                                        </form>
                                        <span><%= SecurityUtil.escapeHtml(item.get("qty")) %></span>
                                        <form method="post" action="<%= ctx %>/etalase" style="margin:0;">
                                            <input type="hidden" name="aksi" value="tambah_keranjang">
                                            <input type="hidden" name="id_produk" value="<%= SecurityUtil.escapeHtml(item.get("id_produk")) %>">
                                            <button type="submit" title="Tambah">+</button>
                                        </form>
                                    </div>
                                </div>
                                <% } %>
                            </div>

                            <div class="receipt-total-box">
                                <span style="font-size:13px;font-weight:600;color:var(--text-secondary);">Total Tagihan</span>
                                <span class="tnum" style="font-family:var(--font-display);font-size:21px;font-weight:700;color:var(--text-primary);">
                                    Rp <%= String.format("%,.0f", cartTotal) %>
                                </span>
                            </div>

                            <form method="post" action="<%= ctx %>/etalase">
                                <input type="hidden" name="aksi" value="checkout">
                                <div class="form-group">
                                    <div style="display:flex;justify-content:space-between;align-items:baseline;margin-bottom:5px;">
                                        <label class="form-label" style="margin:0;">Pelanggan</label>
                                        <a href="<%= ctx %>/panelHewan.jsp" style="font-size:11.5px;font-weight:600;">+ Pelanggan Baru</a>
                                    </div>
                                    <select class="form-control" name="id_pemilik" required>
                                        <% if (daftarPemilik != null) {
                                            for (Map<String, String> p : daftarPemilik) { %>
                                            <option value="<%= SecurityUtil.escapeHtml(p.get("id_pemilik")) %>">
                                                <%= SecurityUtil.escapeHtml(p.get("id_pemilik")) %> &mdash; <%= SecurityUtil.escapeHtml(p.get("nama_pemilik")) %>
                                            </option>
                                        <%  }
                                        } %>
                                    </select>
                                </div>
                                <button type="submit" class="btn btn-primary btn-block" style="padding:10px 16px;">
                                    Checkout &amp; Terbitkan Invoice
                                </button>
                            </form>
                        <% } %>
                    </div>
                </aside>
            </div>
        </main>
    </div>
</div>

<!-- Modal Tambah Produk Baru -->
<div class="modal-backdrop" id="addProductModal" onclick="if(event.target===this) closeEtalaseModals()">
    <div class="modal-box">
        <h3 style="font-size:16px;margin-bottom:4px;">Tambah Produk ke Etalase</h3>
        <p style="font-size:12.5px;color:var(--text-secondary);margin-bottom:16px;">Produk baru langsung tampil di rak kasir pet shop.</p>
        <form method="post" action="<%= ctx %>/etalase">
            <input type="hidden" name="aksi" value="tambah_produk">
            <div class="form-group">
                <label class="form-label">Nama Produk</label>
                <input class="form-control" type="text" name="nama_produk" required placeholder="Contoh: Whiskas Adult Tuna 1.2kg">
            </div>
            <div class="form-group">
                <label class="form-label">Kategori</label>
                <select class="form-control" name="kategori_produk" required>
                    <option value="ProdukMakanan">Makanan Hewan (ProdukMakanan)</option>
                    <option value="ObatVitamin">Vitamin &amp; Obat (ObatVitamin)</option>
                    <option value="Aksesoris">Aksesoris</option>
                </select>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label class="form-label">Harga Jual (Rp)</label>
                    <input class="form-control tnum" type="number" name="harga" min="1000" step="500" required placeholder="75000">
                </div>
                <div class="form-group">
                    <label class="form-label">Stok Awal (pcs)</label>
                    <input class="form-control tnum" type="number" name="stok" min="1" value="12" required>
                </div>
            </div>
            <div style="display:flex;gap:8px;justify-content:flex-end;margin-top:6px;">
                <button type="button" class="btn" onclick="closeEtalaseModals()">Batal</button>
                <button type="submit" class="btn btn-primary">Simpan Produk</button>
            </div>
        </form>
    </div>
</div>

<!-- Modal Restock Grosir (½ Lusin / 1 Lusin / 1 Dus) -->
<div class="modal-backdrop" id="restockModal" onclick="if(event.target===this) closeEtalaseModals()">
    <div class="modal-box">
        <h3 style="font-size:16px;margin-bottom:4px;">Restock Persediaan</h3>
        <p id="rs-label" style="font-size:12.5px;color:var(--text-secondary);margin-bottom:14px;"></p>
        <form method="post" action="<%= ctx %>/etalase">
            <input type="hidden" name="aksi" value="restock">
            <input type="hidden" name="id_produk" id="rs-id">
            <div style="display:grid;grid-template-columns:repeat(3,1fr);gap:8px;margin-bottom:14px;">
                <button type="button" class="btn btn-sm" onclick="setRestockQty(6)">+6 (½ Lusin)</button>
                <button type="button" class="btn btn-sm" onclick="setRestockQty(12)">+12 (1 Lusin)</button>
                <button type="button" class="btn btn-sm" onclick="setRestockQty(24)">+24 (1 Dus)</button>
            </div>
            <div class="form-group">
                <label class="form-label" for="rs-qty">Jumlah Tambahan (pcs)</label>
                <input class="form-control tnum" type="number" id="rs-qty" name="jumlah_restock" min="1" value="12" required>
            </div>
            <div style="display:flex;gap:8px;justify-content:flex-end;">
                <button type="button" class="btn" onclick="closeEtalaseModals()">Batal</button>
                <button type="submit" class="btn btn-primary">Simpan Restock</button>
            </div>
        </form>
    </div>
</div>

<script>
    function openAddProductModal() {
        document.getElementById('addProductModal').classList.add('open');
    }
    function openRestockModal(id, nama) {
        document.getElementById('rs-id').value = id;
        document.getElementById('rs-label').textContent = id + ' — ' + nama;
        document.getElementById('rs-qty').value = 12;
        document.getElementById('restockModal').classList.add('open');
    }
    function setRestockQty(n) { document.getElementById('rs-qty').value = n; }
    function closeEtalaseModals() {
        document.getElementById('addProductModal').classList.remove('open');
        document.getElementById('restockModal').classList.remove('open');
    }
</script>
</body>
</html>
