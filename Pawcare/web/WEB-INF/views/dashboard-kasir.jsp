<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="java.math.BigDecimal"%>
<%@page import="com.pawcare.config.SecurityUtil"%>
<%
    String ctx = request.getContextPath();
    int belumLunas = request.getAttribute("belumLunas") != null ? (Integer) request.getAttribute("belumLunas") : 0;
    int lunasHariIni = request.getAttribute("lunasHariIni") != null ? (Integer) request.getAttribute("lunasHariIni") : 0;
    BigDecimal omzetHariIni = request.getAttribute("omzetHariIni") != null ? (BigDecimal) request.getAttribute("omzetHariIni") : BigDecimal.ZERO;
    List<Map<String, String>> invoiceTerbaru = (List<Map<String, String>>) request.getAttribute("invoiceTerbaru");
    List<Map<String, String>> daftarBooking = (List<Map<String, String>>) request.getAttribute("daftarBooking");
    String dbWarning = (String) request.getAttribute("dbWarning");
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard Kasir — PawCare</title>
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
                <div class="breadcrumb">Kasir / Meja Resepsionis &amp; Transaksi</div>
                <h1 class="page-title">Meja Kasir</h1>
                <p class="page-subtitle">Cari pelanggan, catat belanja produk pet shop, jadwalkan layanan, dan selesaikan pembayaran.</p>
            </div>
            <a href="<%= ctx %>/panelHewan.jsp" class="btn">+ Pelanggan Baru</a>
        </header>

        <main class="page-body">
            <% if (dbWarning != null) { %>
                <div class="alert alert-warning"><%= SecurityUtil.escapeHtml(dbWarning) %></div>
            <% } %>

            <!-- Zone 1: Integrated Customer Quick-Lookup + Inline Register Pulse -->
            <section class="reception-topbar">
                <form method="get" action="<%= ctx %>/panelHewan.jsp" class="customer-lookup-form">
                    <div class="lookup-input-wrap">
                        <svg class="lookup-icon" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/>
                        </svg>
                        <input class="lookup-input" type="text" name="q" placeholder="Cari cepat nama pelanggan, hewan, atau No. HP...">
                    </div>
                    <button type="submit" class="btn btn-sm">Cari</button>
                </form>

                <div class="register-pulse">
                    <div class="pulse-item">
                        <span class="pulse-label">Belum Lunas:</span>
                        <span class="pulse-val" style="color:var(--warning);"><%= belumLunas %></span>
                    </div>
                    <span class="pulse-sep"></span>
                    <div class="pulse-item">
                        <span class="pulse-label">Lunas:</span>
                        <span class="pulse-val" style="color:var(--success);"><%= lunasHariIni %></span>
                    </div>
                    <span class="pulse-sep"></span>
                    <div class="pulse-item">
                        <span class="pulse-label">Penerimaan:</span>
                        <span class="pulse-val">Rp <%= String.format("%,.0f", omzetHariIni) %></span>
                    </div>
                </div>
            </section>

            <!-- Zone 2: Asymmetric Cashier Operational Dock -->
            <section class="cashier-dock">
                <div class="pos-terminal-panel">
                    <div>
                        <div class="pos-terminal-kicker">Kasir Pet Shop</div>
                        <div class="pos-terminal-title">Etalase &amp; Penjualan Produk</div>
                        <p class="pos-terminal-desc">Pilih kategori untuk langsung memasukkan pakan, aksesoris, atau vitamin ke keranjang belanja pelanggan.</p>
                        <div class="pos-cat-shortcuts">
                            <a href="<%= ctx %>/etalase?kategori=ProdukMakanan" class="pos-cat-chip">Makanan Hewan</a>
                            <a href="<%= ctx %>/etalase?kategori=ObatVitamin" class="pos-cat-chip">Vitamin &amp; Obat</a>
                            <a href="<%= ctx %>/etalase?kategori=Aksesoris" class="pos-cat-chip">Aksesoris</a>
                        </div>
                    </div>

                    <div class="pos-launch-row">
                        <span style="font-size:12px;color:rgba(248,245,243,0.78);">Checkout otomatis membuat tagihan invoice</span>
                        <a href="<%= ctx %>/etalase" class="btn btn-primary">Buka Kasir Etalase &rarr;</a>
                    </div>
                </div>

                <div class="desk-side-stack">
                    <a href="<%= ctx %>/pembayaran" class="desk-action-row <%= belumLunas > 0 ? "urgent" : "" %>">
                        <div class="desk-action-left">
                            <div class="desk-icon-box">
                                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9">
                                    <rect x="2" y="5" width="20" height="14" rx="2"/><line x1="2" y1="10" x2="22" y2="10"/>
                                </svg>
                            </div>
                            <div>
                                <div class="desk-action-title">Penyelesaian Pembayaran</div>
                                <div class="desk-action-sub">
                                    <%= belumLunas > 0 ? (belumLunas + " invoice menunggu pembayaran (QRIS / Transfer)") : "Semua invoice saat ini sudah lunas" %>
                                </div>
                            </div>
                        </div>
                        <span class="desk-cta-pill">Proses Bayar</span>
                    </a>

                    <a href="<%= ctx %>/booking" class="desk-action-row">
                        <div class="desk-action-left">
                            <div class="desk-icon-box">
                                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9">
                                    <rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/>
                                </svg>
                            </div>
                            <div>
                                <div class="desk-action-title">Jadwalkan Layanan &amp; Booking</div>
                                <div class="desk-action-sub">Daftarkan antrean Grooming, Klinik Dokter, atau Penitipan</div>
                            </div>
                        </div>
                        <span class="desk-cta-pill">+ Booking</span>
                    </a>
                </div>
            </section>

            <!-- Priority Payment Queue -->
            <section class="panel">
                <div class="panel-header">
                    <h2 class="panel-title">Daftar Tagihan &amp; Status Pembayaran</h2>
                    <a href="<%= ctx %>/pembayaran" style="font-size:12.5px;font-weight:600;">Lihat Semua Tagihan</a>
                </div>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Kode</th>
                                <th>Nomor Referensi</th>
                                <th>Pelanggan</th>
                                <th>Tanggal</th>
                                <th>Total</th>
                                <th>Status</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (invoiceTerbaru == null || invoiceTerbaru.isEmpty()) { %>
                                <tr><td colspan="6" class="empty-state">Belum ada tagihan tercatat.</td></tr>
                            <% } else {
                                for (Map<String, String> inv : invoiceTerbaru) {
                                    boolean lunas = "Lunas".equalsIgnoreCase(inv.get("status_pembayaran"));
                                    double tot = Double.parseDouble(inv.get("total_tagihan"));
                            %>
                                <tr>
                                    <td><span class="code-chip"><%= SecurityUtil.escapeHtml(inv.get("id_invoice")) %></span></td>
                                    <td class="tnum" style="font-size:12.5px;color:var(--text-secondary);"><%= SecurityUtil.escapeHtml(inv.get("nomor_invoice")) %></td>
                                    <td><strong><%= SecurityUtil.escapeHtml(inv.get("nama_pemilik")) %></strong></td>
                                    <td class="tnum"><%= SecurityUtil.escapeHtml(inv.get("tanggal_invoice")) %></td>
                                    <td class="tnum"><strong>Rp <%= String.format("%,.0f", tot) %></strong></td>
                                    <td><span class="badge <%= lunas ? "badge-success" : "badge-warning" %>"><%= SecurityUtil.escapeHtml(inv.get("status_pembayaran")) %></span></td>
                                </tr>
                            <%  }
                            } %>
                        </tbody>
                    </table>
                </div>
            </section>

            <!-- Active Bookings Linked to Cashier Workflow -->
            <section class="panel">
                <div class="panel-header">
                    <h2 class="panel-title">Status Layanan Berjalan</h2>
                    <a href="<%= ctx %>/booking" style="font-size:12.5px;font-weight:600;">Buka Jadwal</a>
                </div>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Kode</th>
                                <th>Hewan / Pelanggan</th>
                                <th>Layanan</th>
                                <th>Jadwal</th>
                                <th>Status</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (daftarBooking == null || daftarBooking.isEmpty()) { %>
                                <tr><td colspan="5" class="empty-state">Belum ada pesanan layanan hari ini.</td></tr>
                            <% } else {
                                int c = 0;
                                for (Map<String, String> b : daftarBooking) {
                                    if (c++ >= 5) break;
                                    String st = b.get("status_oop");
                                    String stLbl = "DIJADWALKAN".equals(st) ? "Menunggu" : ("BERLANGSUNG".equals(st) ? "Sedang Dikerjakan" : ("SELESAI".equals(st) ? "Selesai" : "Dibatalkan"));
                                    String bCls = "SELESAI".equals(st) ? "badge-success" : ("BERLANGSUNG".equals(st) ? "badge-warning" : "badge-info");
                            %>
                                <tr>
                                    <td><span class="code-chip"><%= SecurityUtil.escapeHtml(b.get("id_booking")) %></span></td>
                                    <td><strong><%= SecurityUtil.escapeHtml(b.get("nama_hewan")) %></strong> &mdash; <%= SecurityUtil.escapeHtml(b.get("nama_pemilik")) %></td>
                                    <td><%= SecurityUtil.escapeHtml(b.get("nama_layanan")) %></td>
                                    <td class="tnum"><%= SecurityUtil.escapeHtml(b.get("tanggal_booking")) %> <%= SecurityUtil.escapeHtml(b.get("jam_booking")) %></td>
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
