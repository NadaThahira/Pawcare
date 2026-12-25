<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="java.math.BigDecimal"%>
<%@page import="com.pawcare.config.SecurityUtil"%>
<%
    String ctx = request.getContextPath();
    int totalPelanggan = request.getAttribute("totalPelanggan") != null ? (Integer) request.getAttribute("totalPelanggan") : 0;
    int totalHewan = request.getAttribute("totalHewan") != null ? (Integer) request.getAttribute("totalHewan") : 0;
    int totalTransaksi = request.getAttribute("totalTransaksi") != null ? (Integer) request.getAttribute("totalTransaksi") : 0;
    int bookingMenunggu = request.getAttribute("bookingMenunggu") != null ? (Integer) request.getAttribute("bookingMenunggu") : 0;
    int bookingProses = request.getAttribute("bookingProses") != null ? (Integer) request.getAttribute("bookingProses") : 0;
    int bookingSelesai = request.getAttribute("bookingSelesai") != null ? (Integer) request.getAttribute("bookingSelesai") : 0;
    int jumlahUser = request.getAttribute("jumlahUser") != null ? (Integer) request.getAttribute("jumlahUser") : 0;
    BigDecimal totalPendapatan = request.getAttribute("totalPendapatan") != null ? (BigDecimal) request.getAttribute("totalPendapatan") : BigDecimal.ZERO;
    List<Map<String, String>> aktivitasTerbaru = (List<Map<String, String>>) request.getAttribute("aktivitasTerbaru");
    List<Map<String, String>> daftarBooking = (List<Map<String, String>>) request.getAttribute("daftarBooking");
    String dbWarning = (String) request.getAttribute("dbWarning");

    int totalAktif = bookingMenunggu + bookingProses;
    int totalJobs = Math.max(1, totalAktif + bookingSelesai);
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard Admin — PawCare</title>
    <link rel="stylesheet" href="<%= ctx %>/css/pawcare.css?v=20261209d">
</head>
<body>
<div class="app-shell">
    <jsp:include page="/navbar.jsp">
        <jsp:param name="menu" value="dashboard" />
    </jsp:include>

    <div class="main-area">
        <header class="page-header">
            <div>
                <div class="breadcrumb">Admin / Meja Kendali Operasional</div>
                <h1 class="page-title">Dashboard Admin</h1>
                <p class="page-subtitle">Pantau arus pendapatan, operasional layanan pet shop, penitipan hewan, serta akun seluruh staf.</p>
            </div>
            <a href="<%= ctx %>/users" class="btn">+ Akun Staf</a>
        </header>

        <main class="page-body">
            <% if (dbWarning != null) { %>
                <div class="alert alert-warning"><%= SecurityUtil.escapeHtml(dbWarning) %></div>
            <% } %>

            <!-- Zone 1: Integrated Quick Search + Executive Operational Pulse -->
            <section class="reception-topbar">
                <form method="get" action="<%= ctx %>/panelHewan.jsp" class="customer-lookup-form">
                    <div class="lookup-input-wrap">
                        <svg class="lookup-icon" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/>
                        </svg>
                        <input class="lookup-input" type="text" name="q" placeholder="Cari cepat data pelanggan, hewan, atau No. HP...">
                    </div>
                    <button type="submit" class="btn btn-sm">Cari</button>
                </form>

                <div class="register-pulse">
                    <div class="pulse-item">
                        <span class="pulse-label">Pendapatan Lunas:</span>
                        <span class="pulse-val" style="color:var(--success);">Rp <%= String.format("%,.0f", totalPendapatan) %></span>
                    </div>
                    <span class="pulse-sep"></span>
                    <div class="pulse-item">
                        <span class="pulse-label">Pelanggan / Hewan:</span>
                        <span class="pulse-val"><%= totalPelanggan %> / <%= totalHewan %></span>
                    </div>
                    <span class="pulse-sep"></span>
                    <div class="pulse-item">
                        <span class="pulse-label">Staf Aktif:</span>
                        <span class="pulse-val"><%= jumlahUser %> akun</span>
                    </div>
                </div>
            </section>

            <!-- Zone 2: Asymmetric Admin Control Dock (Synchronized with Kasir Dock) -->
            <section class="cashier-dock">
                <!-- Dominant Burgundy Executive Panel -->
                <div class="pos-terminal-panel">
                    <div>
                        <div class="pos-terminal-kicker">Pusat Operasional &amp; Keuangan</div>
                        <div class="pos-terminal-title">Kontrol Layanan, Etalase &amp; Laporan</div>
                        <p class="pos-terminal-desc">Akses langsung ke etalase produk, pemantauan antrean petugas lapangan, rekam kesehatan, hingga rekap buku besar transaksi.</p>

                        <div class="pos-cat-shortcuts">
                            <a href="<%= ctx %>/etalase" class="pos-cat-chip">Etalase &amp; Stok</a>
                            <a href="<%= ctx %>/grooming" class="pos-cat-chip">Antrean Groomer</a>
                            <a href="<%= ctx %>/dokter" class="pos-cat-chip">Antrean Dokter</a>
                            <a href="<%= ctx %>/rekam" class="pos-cat-chip">Rekam Kesehatan</a>
                        </div>
                    </div>

                    <div class="pos-launch-row">
                        <span style="font-size:12px;color:rgba(248,245,243,0.78);"><%= totalTransaksi %> total invoice tercatat dalam sistem</span>
                        <a href="<%= ctx %>/LaporanServlet" class="btn btn-primary">Buka Laporan Bisnis &rarr;</a>
                    </div>
                </div>

                <!-- Right Contextual Operational Stack -->
                <div class="desk-side-stack">
                    <a href="<%= ctx %>/booking" class="desk-action-row <%= totalAktif > 0 ? "urgent" : "" %>">
                        <div class="desk-action-left">
                            <div class="desk-icon-box">
                                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9">
                                    <rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/>
                                </svg>
                            </div>
                            <div>
                                <div class="desk-action-title">Jadwal Layanan &amp; Penitipan</div>
                                <div class="desk-action-sub">
                                    <%= totalAktif %> layanan sedang aktif (<%= bookingMenunggu %> menunggu &middot; <%= bookingProses %> berjalan) &mdash; kelola Penitipan di sini
                                </div>
                            </div>
                        </div>
                        <span class="desk-cta-pill">Kelola Jadwal</span>
                    </a>

                    <a href="<%= ctx %>/pembayaran" class="desk-action-row">
                        <div class="desk-action-left">
                            <div class="desk-icon-box">
                                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9">
                                    <rect x="2" y="5" width="20" height="14" rx="2"/><line x1="2" y1="10" x2="22" y2="10"/>
                                </svg>
                            </div>
                            <div>
                                <div class="desk-action-title">Transaksi &amp; Pembayaran Kasir</div>
                                <div class="desk-action-sub">Pantau tagihan pelanggan dan konfirmasi pelunasan QRIS / Transfer</div>
                            </div>
                        </div>
                        <span class="desk-cta-pill">Cek Tagihan</span>
                    </a>
                </div>
            </section>

            <!-- Zone 3: Analytical Workload + Recent Transactions -->
            <div class="grid-2">
                <section class="panel">
                    <div class="panel-header">
                        <h2 class="panel-title">Distribusi Status Layanan</h2>
                        <span class="panel-meta"><%= bookingMenunggu + bookingProses + bookingSelesai %> total pesanan</span>
                    </div>
                    <div class="panel-pad">
                        <div class="bar-row">
                            <span class="bar-label">Menunggu</span>
                            <div class="bar-track"><div class="bar-fill" style="width:<%= (bookingMenunggu * 100) / totalJobs %>%;background:var(--info);"></div></div>
                            <span class="bar-val"><%= bookingMenunggu %></span>
                        </div>
                        <div class="bar-row">
                            <span class="bar-label">Dikerjakan</span>
                            <div class="bar-track"><div class="bar-fill" style="width:<%= (bookingProses * 100) / totalJobs %>%;background:var(--warning);"></div></div>
                            <span class="bar-val"><%= bookingProses %></span>
                        </div>
                        <div class="bar-row" style="margin-bottom:0;">
                            <span class="bar-label">Selesai</span>
                            <div class="bar-track"><div class="bar-fill" style="width:<%= (bookingSelesai * 100) / totalJobs %>%;background:var(--success);"></div></div>
                            <span class="bar-val"><%= bookingSelesai %></span>
                        </div>
                    </div>
                </section>

                <section class="panel">
                    <div class="panel-header">
                        <h2 class="panel-title">Aktivitas Transaksi Terbaru</h2>
                        <a href="<%= ctx %>/pembayaran" style="font-size:12.5px;font-weight:600;">Semua Invoice</a>
                    </div>
                    <div class="table-wrap">
                        <table class="data-table">
                            <thead>
                                <tr>
                                    <th>Kode</th>
                                    <th>Pelanggan</th>
                                    <th>Nominal</th>
                                    <th>Status</th>
                                </tr>
                            </thead>
                            <tbody>
                                <% if (aktivitasTerbaru == null || aktivitasTerbaru.isEmpty()) { %>
                                    <tr><td colspan="4" class="empty-state">Belum ada transaksi tercatat.</td></tr>
                                <% } else {
                                    for (Map<String, String> row : aktivitasTerbaru) {
                                        boolean lunas = "Lunas".equalsIgnoreCase(row.get("status_pembayaran"));
                                        double nom = Double.parseDouble(row.get("total_tagihan"));
                                %>
                                    <tr>
                                        <td><span class="code-chip"><%= SecurityUtil.escapeHtml(row.get("id_invoice")) %></span></td>
                                        <td><strong><%= SecurityUtil.escapeHtml(row.get("nama_pemilik")) %></strong></td>
                                        <td class="tnum">Rp <%= String.format("%,.0f", nom) %></td>
                                        <td><span class="badge <%= lunas ? "badge-success" : "badge-warning" %>"><%= SecurityUtil.escapeHtml(row.get("status_pembayaran")) %></span></td>
                                    </tr>
                                <%  }
                                } %>
                            </tbody>
                        </table>
                    </div>
                </section>
            </div>

            <!-- Live Schedule Ledger -->
            <section class="panel">
                <div class="panel-header">
                    <h2 class="panel-title">Ringkasan Jadwal Layanan Terbaru</h2>
                    <a href="<%= ctx %>/booking" style="font-size:12.5px;font-weight:600;">Buka Semua Jadwal</a>
                </div>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Kode</th>
                                <th>Jadwal</th>
                                <th>Hewan &amp; Pemilik</th>
                                <th>Layanan</th>
                                <th>Status</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (daftarBooking == null || daftarBooking.isEmpty()) { %>
                                <tr><td colspan="5" class="empty-state">Belum ada booking terdaftar.</td></tr>
                            <% } else {
                                int shown = 0;
                                for (Map<String, String> b : daftarBooking) {
                                    if (shown++ >= 6) break;
                                    String st = b.get("status_oop");
                                    String stLbl = "DIJADWALKAN".equals(st) ? "Menunggu" : ("BERLANGSUNG".equals(st) ? "Sedang Dikerjakan" : ("SELESAI".equals(st) ? "Selesai" : "Dibatalkan"));
                                    String bCls = "SELESAI".equals(st) ? "badge-success" : ("BERLANGSUNG".equals(st) ? "badge-warning" : ("DIBATALKAN".equals(st) ? "badge-error" : "badge-info"));
                            %>
                                <tr>
                                    <td><span class="code-chip"><%= SecurityUtil.escapeHtml(b.get("id_booking")) %></span></td>
                                    <td class="tnum"><%= SecurityUtil.escapeHtml(b.get("tanggal_booking")) %> &middot; <%= SecurityUtil.escapeHtml(b.get("jam_booking")) %></td>
                                    <td><strong><%= SecurityUtil.escapeHtml(b.get("nama_hewan")) %></strong> <span style="color:var(--text-secondary);">(<%= SecurityUtil.escapeHtml(b.get("nama_pemilik")) %>)</span></td>
                                    <td><%= SecurityUtil.escapeHtml(b.get("nama_layanan")) %></td>
                                    <td><span class="badge <%= bCls %>"><%= stLbl %></span></td>
                                </tr>
                            <%  }
                            } %>
                        </tbody>
                    </table>
                </div>
            </section>
        </main>
    </div>
</div>
</body>
</html>
