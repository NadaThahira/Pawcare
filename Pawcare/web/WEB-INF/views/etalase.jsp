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
                                    <% String infoSpesifik = p.get("info_spesifik");
                                       if (infoSpesifik != null && !infoSpesifik.isBlank()) { %>
                                        <div style="font-size:11.5px;color:var(--text-secondary);margin-top:4px;line-height:1.35;">
                                            <%= SecurityUtil.escapeHtml(infoSpesifik) %>
                                        </div>
                                    <% } %>
                                </div>

                                <div class="pos-tile-foot">
                                    <div>
                                        <div class="pos-tile-price">Rp <%= String.format("%,.0f", hargaNum) %></div>
                                        <div style="display:flex;align-items:center;gap:5px;margin-top:6px;">
                                            <button type="button"
                                                    title="Restock persediaan"
                                                    aria-label="Restock persediaan"
                                                    data-id="<%= SecurityUtil.escapeHtml(p.get("id_produk")) %>"
                                                    data-nama="<%= SecurityUtil.escapeHtml(p.get("nama_produk")) %>"
                                                    onclick="openRestockModal(this.dataset.id, this.dataset.nama)"
                                                    style="width:26px;height:26px;display:inline-flex;align-items:center;justify-content:center;border:1px solid var(--border);border-radius:6px;background:var(--surface);color:var(--text-secondary);cursor:pointer;padding:0;"
                                                    onmouseover="this.style.borderColor='var(--sage-forest)';this.style.color='var(--sage-forest)';"
                                                    onmouseout="this.style.borderColor='var(--border)';this.style.color='var(--text-secondary)';">
                                                <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                                    <path d="M21 8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16Z"/>
                                                    <path d="m3.3 7 8.7 5 8.7-5"/>
                                                    <path d="M12 22V12"/>
                                                </svg>
                                            </button>
                                            <button type="button"
                                                    title="Ubah data produk"
                                                    aria-label="Ubah data produk"
                                                    data-id="<%= SecurityUtil.escapeHtml(p.get("id_produk")) %>"
                                                    data-nama="<%= SecurityUtil.escapeHtml(p.get("nama_produk")) %>"
                                                    data-kategori="<%= SecurityUtil.escapeHtml(p.get("kategori_produk")) %>"
                                                    data-harga="<%= SecurityUtil.escapeHtml(p.get("harga")) %>"
                                                    data-berat="<%= SecurityUtil.escapeHtml(p.get("berat_gram")) %>"
                                                    data-rasa="<%= SecurityUtil.escapeHtml(p.get("rasa")) %>"
                                                    data-usia="<%= SecurityUtil.escapeHtml(p.get("target_usia")) %>"
                                                    data-expmakanan="<%= SecurityUtil.escapeHtml(p.get("exp_makanan")) %>"
                                                    data-ukuran="<%= SecurityUtil.escapeHtml(p.get("ukuran")) %>"
                                                    data-warna="<%= SecurityUtil.escapeHtml(p.get("warna")) %>"
                                                    data-bahan="<%= SecurityUtil.escapeHtml(p.get("bahan")) %>"
                                                    data-dosis="<%= SecurityUtil.escapeHtml(p.get("dosis")) %>"
                                                    data-komposisi="<%= SecurityUtil.escapeHtml(p.get("komposisi")) %>"
                                                    data-expobat="<%= SecurityUtil.escapeHtml(p.get("exp_obat")) %>"
                                                    data-resep="<%= SecurityUtil.escapeHtml(p.get("butuh_resep")) %>"
                                                    onclick="openEditProductModal(this)"
                                                    style="width:26px;height:26px;display:inline-flex;align-items:center;justify-content:center;border:1px solid var(--border);border-radius:6px;background:var(--surface);color:var(--sage-forest);cursor:pointer;padding:0;"
                                                    onmouseover="this.style.borderColor='var(--sage-forest)';this.style.background='var(--sage-tint)';"
                                                    onmouseout="this.style.borderColor='var(--border)';this.style.background='var(--surface)';">
                                                <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                                    <path d="M17 3a2.85 2.83 0 1 1 4 4L7.5 20.5 2 22l1.5-5.5Z"/>
                                                    <path d="m15 5 4 4"/>
                                                </svg>
                                            </button>
                                            <form method="post" action="<%= ctx %>/etalase" style="margin:0;display:inline;" onsubmit="return confirm('Hapus produk ini dari katalog etalase?');">
                                                <input type="hidden" name="aksi" value="hapus_produk">
                                                <input type="hidden" name="id_produk" value="<%= SecurityUtil.escapeHtml(p.get("id_produk")) %>">
                                                <button type="submit"
                                                        title="Hapus produk"
                                                        aria-label="Hapus produk"
                                                        style="width:26px;height:26px;display:inline-flex;align-items:center;justify-content:center;border:1px solid var(--border);border-radius:6px;background:var(--surface);color:var(--error);cursor:pointer;padding:0;"
                                                        onmouseover="this.style.borderColor='var(--error)';this.style.background='var(--error-bg)';"
                                                        onmouseout="this.style.borderColor='var(--border)';this.style.background='var(--surface)';">
                                                    <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                                        <path d="M3 6h18"/>
                                                        <path d="M19 6v14c0 1-1 2-2 2H7c-1 0-2-1-2-2V6"/>
                                                        <path d="M8 6V4c0-1 1-2 2-2h4c1 0 2 1 2 2v2"/>
                                                        <line x1="10" x2="10" y1="11" y2="17"/>
                                                        <line x1="14" x2="14" y1="11" y2="17"/>
                                                    </svg>
                                                </button>
                                            </form>
                                        </div>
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
                <select class="form-control" name="kategori_produk" id="add-kategori" onchange="toggleSubFields('add', this.value)" required>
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

            <!-- Atribut Khusus ProdukMakanan -->
            <div id="add-makanan-fields" style="border-top:1px solid var(--border);padding-top:10px;margin-top:4px;">
                <div style="font-size:11.5px;font-weight:600;color:var(--text-secondary);margin-bottom:8px;">Detail Makanan Hewan</div>
                <div class="form-row">
                    <div class="form-group">
                        <label class="form-label">Berat (gram)</label>
                        <input class="form-control tnum" type="number" name="berat_gram" min="1" value="1000" placeholder="1000">
                    </div>
                    <div class="form-group">
                        <label class="form-label">Rasa</label>
                        <input class="form-control" type="text" name="rasa" placeholder="Contoh: Tuna / Ayam">
                    </div>
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label class="form-label">Target Usia</label>
                        <select class="form-control" name="target_usia">
                            <option value="Semua Usia">Semua Usia</option>
                            <option value="Puppy/Kitten">Puppy/Kitten</option>
                            <option value="Adult">Adult</option>
                            <option value="Senior">Senior</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Tgl. Kadaluarsa</label>
                        <input class="form-control" type="date" name="tanggal_kadaluarsa_makanan">
                    </div>
                </div>
            </div>

            <!-- Atribut Khusus Aksesoris -->
            <div id="add-aksesoris-fields" style="display:none;border-top:1px solid var(--border);padding-top:10px;margin-top:4px;">
                <div style="font-size:11.5px;font-weight:600;color:var(--text-secondary);margin-bottom:8px;">Detail Aksesoris</div>
                <div class="form-row">
                    <div class="form-group">
                        <label class="form-label">Ukuran</label>
                        <input class="form-control" type="text" name="ukuran" placeholder="Contoh: S / M / L">
                    </div>
                    <div class="form-group">
                        <label class="form-label">Warna</label>
                        <input class="form-control" type="text" name="warna" placeholder="Contoh: Cokelat">
                    </div>
                </div>
                <div class="form-group">
                    <label class="form-label">Bahan</label>
                    <input class="form-control" type="text" name="bahan" placeholder="Contoh: Nylon / Kulit">
                </div>
            </div>

            <!-- Atribut Khusus ObatVitamin -->
            <div id="add-obat-fields" style="display:none;border-top:1px solid var(--border);padding-top:10px;margin-top:4px;">
                <div style="font-size:11.5px;font-weight:600;color:var(--text-secondary);margin-bottom:8px;">Detail Obat &amp; Vitamin</div>
                <div class="form-group">
                    <label class="form-label">Dosis Pemakaian</label>
                    <input class="form-control" type="text" name="dosis" id="add-dosis" placeholder="Contoh: 2x sehari 1 sdt">
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label class="form-label">Tgl. Kadaluarsa</label>
                        <input class="form-control" type="date" name="tanggal_kadaluarsa_obat">
                    </div>
                    <div class="form-group" style="display:flex;align-items:center;padding-top:22px;">
                        <label style="display:flex;align-items:center;gap:6px;font-size:12.5px;cursor:pointer;">
                            <input type="checkbox" name="butuh_resep" value="1"> Perlu Resep Dokter
                        </label>
                    </div>
                </div>
                <div class="form-group">
                    <label class="form-label">Komposisi (Opsional)</label>
                    <input class="form-control" type="text" name="komposisi" placeholder="Contoh: Biotin, Zinc, Omega-3">
                </div>
            </div>
            <div style="display:flex;gap:8px;justify-content:flex-end;margin-top:6px;">
                <button type="button" class="btn" onclick="closeEtalaseModals()">Batal</button>
                <button type="submit" class="btn btn-primary">Simpan Produk</button>
            </div>
        </form>
    </div>
</div>

<!-- Modal Ubah Produk -->
<div class="modal-backdrop" id="editProductModal" onclick="if(event.target===this) closeEtalaseModals()">
    <div class="modal-box">
        <h3 style="font-size:16px;margin-bottom:4px;">Ubah Data Produk</h3>
        <p id="ep-label" style="font-size:12.5px;color:var(--text-secondary);margin-bottom:14px;"></p>
        <form method="post" action="<%= ctx %>/etalase">
            <input type="hidden" name="aksi" value="ubah_produk">
            <input type="hidden" name="id_produk" id="ep-id">
            <input type="hidden" name="kategori_produk" id="ep-kategori">
            <div class="form-group">
                <label class="form-label" for="ep-nama">Nama Produk</label>
                <input class="form-control" type="text" id="ep-nama" name="nama_produk" required>
            </div>
            <div class="form-group">
                <label class="form-label" for="ep-harga">Harga Jual (Rp)</label>
                <input class="form-control tnum" type="number" id="ep-harga" name="harga" min="0" step="500" required>
            </div>

            <!-- Edit ProdukMakanan -->
            <div id="ep-makanan-fields" style="display:none;border-top:1px solid var(--border);padding-top:10px;margin-top:4px;">
                <div style="font-size:11.5px;font-weight:600;color:var(--text-secondary);margin-bottom:8px;">Detail Makanan Hewan</div>
                <div class="form-row">
                    <div class="form-group">
                        <label class="form-label">Berat (gram)</label>
                        <input class="form-control tnum" type="number" id="ep-berat" name="berat_gram" min="1">
                    </div>
                    <div class="form-group">
                        <label class="form-label">Rasa</label>
                        <input class="form-control" type="text" id="ep-rasa" name="rasa">
                    </div>
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label class="form-label">Target Usia</label>
                        <select class="form-control" id="ep-usia" name="target_usia">
                            <option value="Semua Usia">Semua Usia</option>
                            <option value="Puppy/Kitten">Puppy/Kitten</option>
                            <option value="Adult">Adult</option>
                            <option value="Senior">Senior</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Tgl. Kadaluarsa</label>
                        <input class="form-control" type="date" id="ep-expmakanan" name="tanggal_kadaluarsa_makanan">
                    </div>
                </div>
            </div>

            <!-- Edit Aksesoris -->
            <div id="ep-aksesoris-fields" style="display:none;border-top:1px solid var(--border);padding-top:10px;margin-top:4px;">
                <div style="font-size:11.5px;font-weight:600;color:var(--text-secondary);margin-bottom:8px;">Detail Aksesoris</div>
                <div class="form-row">
                    <div class="form-group">
                        <label class="form-label">Ukuran</label>
                        <input class="form-control" type="text" id="ep-ukuran" name="ukuran">
                    </div>
                    <div class="form-group">
                        <label class="form-label">Warna</label>
                        <input class="form-control" type="text" id="ep-warna" name="warna">
                    </div>
                </div>
                <div class="form-group">
                    <label class="form-label">Bahan</label>
                    <input class="form-control" type="text" id="ep-bahan" name="bahan">
                </div>
            </div>

            <!-- Edit ObatVitamin -->
            <div id="ep-obat-fields" style="display:none;border-top:1px solid var(--border);padding-top:10px;margin-top:4px;">
                <div style="font-size:11.5px;font-weight:600;color:var(--text-secondary);margin-bottom:8px;">Detail Obat &amp; Vitamin</div>
                <div class="form-group">
                    <label class="form-label">Dosis Pemakaian</label>
                    <input class="form-control" type="text" id="ep-dosis" name="dosis">
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label class="form-label">Tgl. Kadaluarsa</label>
                        <input class="form-control" type="date" id="ep-expobat" name="tanggal_kadaluarsa_obat">
                    </div>
                    <div class="form-group" style="display:flex;align-items:center;padding-top:22px;">
                        <label style="display:flex;align-items:center;gap:6px;font-size:12.5px;cursor:pointer;">
                            <input type="checkbox" id="ep-resep" name="butuh_resep" value="1"> Perlu Resep Dokter
                        </label>
                    </div>
                </div>
                <div class="form-group">
                    <label class="form-label">Komposisi (Opsional)</label>
                    <input class="form-control" type="text" id="ep-komposisi" name="komposisi">
                </div>
            </div>

            <div style="display:flex;gap:8px;justify-content:flex-end;margin-top:6px;">
                <button type="button" class="btn" onclick="closeEtalaseModals()">Batal</button>
                <button type="submit" class="btn btn-primary">Simpan Perubahan</button>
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
    function toggleSubFields(prefix, kat) {
        var m = document.getElementById(prefix + '-makanan-fields');
        var a = document.getElementById(prefix + '-aksesoris-fields');
        var o = document.getElementById(prefix + '-obat-fields');
        if (m) m.style.display = (kat === 'ProdukMakanan') ? 'block' : 'none';
        if (a) a.style.display = (kat === 'Aksesoris') ? 'block' : 'none';
        if (o) o.style.display = (kat === 'ObatVitamin') ? 'block' : 'none';
        var dosisInput = document.getElementById(prefix === 'add' ? 'add-dosis' : 'ep-dosis');
        if (dosisInput) dosisInput.required = (kat === 'ObatVitamin');
    }
    function openAddProductModal() {
        var sel = document.getElementById('add-kategori');
        if (sel) toggleSubFields('add', sel.value);
        document.getElementById('addProductModal').classList.add('open');
    }
    function openRestockModal(id, nama) {
        document.getElementById('rs-id').value = id;
        document.getElementById('rs-label').textContent = id + ' — ' + nama;
        document.getElementById('rs-qty').value = 12;
        document.getElementById('restockModal').classList.add('open');
    }
    function openEditProductModal(btn) {
        var d = btn.dataset;
        document.getElementById('ep-id').value = d.id || '';
        document.getElementById('ep-kategori').value = d.kategori || '';
        document.getElementById('ep-label').textContent = (d.id || '') + ' (' + (d.kategori || '') + ') — Perbarui detail produk';
        document.getElementById('ep-nama').value = d.nama || '';
        document.getElementById('ep-harga').value = Math.round(parseFloat(d.harga) || 0);
        document.getElementById('ep-berat').value = d.berat || '500';
        document.getElementById('ep-rasa').value = d.rasa || '';
        document.getElementById('ep-usia').value = d.usia || 'Semua Usia';
        document.getElementById('ep-expmakanan').value = d.expmakanan || '';
        document.getElementById('ep-ukuran').value = d.ukuran || '';
        document.getElementById('ep-warna').value = d.warna || '';
        document.getElementById('ep-bahan').value = d.bahan || '';
        document.getElementById('ep-dosis').value = d.dosis || '';
        document.getElementById('ep-komposisi').value = d.komposisi || '';
        document.getElementById('ep-expobat').value = d.expobat || '';
        document.getElementById('ep-resep').checked = (d.resep === '1');
        toggleSubFields('ep', d.kategori || '');
        document.getElementById('editProductModal').classList.add('open');
    }
    function setRestockQty(n) { document.getElementById('rs-qty').value = n; }
    function closeEtalaseModals() {
        document.getElementById('addProductModal').classList.remove('open');
        document.getElementById('editProductModal').classList.remove('open');
        document.getElementById('restockModal').classList.remove('open');
    }
</script>
</body>
</html>
