<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="java.math.BigDecimal"%>
<%@page import="com.pawcare.config.SecurityUtil"%>
<%
    if (request.getAttribute("daftarLaporan") == null && request.getAttribute("pesanError") == null) {
        response.sendRedirect(request.getContextPath() + "/LaporanServlet");
        return;
    }
    String ctx = request.getContextPath();
    List<Map<String, String>> daftarLaporan = (List<Map<String, String>>) request.getAttribute("daftarLaporan");
    BigDecimal totalPendapatanLunas = request.getAttribute("totalPendapatanLunas") != null ? (BigDecimal) request.getAttribute("totalPendapatanLunas") : BigDecimal.ZERO;
    BigDecimal totalBelumLunas = request.getAttribute("totalBelumLunas") != null ? (BigDecimal) request.getAttribute("totalBelumLunas") : BigDecimal.ZERO;
    int jumlahLunas = request.getAttribute("jumlahLunas") != null ? (Integer) request.getAttribute("jumlahLunas") : 0;
    int jumlahBelumLunas = request.getAttribute("jumlahBelumLunas") != null ? (Integer) request.getAttribute("jumlahBelumLunas") : 0;
    String filterDari = request.getAttribute("filterDari") != null ? (String) request.getAttribute("filterDari") : "";
    String filterSampai = request.getAttribute("filterSampai") != null ? (String) request.getAttribute("filterSampai") : "";
    String filterStatus = request.getAttribute("filterStatus") != null ? (String) request.getAttribute("filterStatus") : "SEMUA";
    String pesanError = (String) request.getAttribute("pesanError");
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Laporan Bisnis — PawCare</title>
    <link rel="stylesheet" href="<%= ctx %>/css/pawcare.css?v=20261209c">
</head>
<body>
<div class="app-shell">
    <jsp:include page="navbar.jsp">
        <jsp:param name="menu" value="laporan" />
    </jsp:include>

    <div class="main-area">
        <header class="page-header">
            <div>
                <div class="breadcrumb">Admin / Keuangan &amp; Laporan</div>
                <h1 class="page-title">Laporan Transaksi &amp; Pendapatan</h1>
                <p class="page-subtitle">Rekap penerimaan kasir dari penjualan produk etalase dan layanan booking yang tercatat di sistem.</p>
            </div>
            <div class="shortcut-bar no-print">
                <a href="<%= ctx %>/pembayaran" class="shortcut-pill"><span class="shortcut-dot"></span>Buka Pembayaran</a>
                <button type="button" class="btn" onclick="window.print()">Cetak Laporan</button>
            </div>
        </header>

        <main class="page-body">
            <% if (pesanError != null) { %>
                <div class="alert alert-error"><%= SecurityUtil.escapeHtml(pesanError) %></div>
            <% } %>

            <!-- Financial Ledger Metric Strip -->
            <section class="kpi-row" style="grid-template-columns:repeat(3,1fr);">
                <div class="kpi-item">
                    <div class="kpi-label">Pendapatan Lunas</div>
                    <div class="kpi-value tnum" style="color:var(--success);">Rp <%= String.format("%,.0f", totalPendapatanLunas) %></div>
                    <div class="kpi-helper"><%= jumlahLunas %> invoice telah dibayar</div>
                </div>
                <div class="kpi-item">
                    <div class="kpi-label">Tagihan Belum Lunas</div>
                    <div class="kpi-value tnum" style="color:var(--warning);">Rp <%= String.format("%,.0f", totalBelumLunas) %></div>
                    <div class="kpi-helper"><%= jumlahBelumLunas %> invoice menunggu pelunasan</div>
                </div>
                <div class="kpi-item">
                    <div class="kpi-label">Volume Transaksi</div>
                    <div class="kpi-value tnum"><%= daftarLaporan != null ? daftarLaporan.size() : 0 %> transaksi</div>
                    <div class="kpi-helper">Sesuai periode &amp; status terpilih</div>
                </div>
            </section>

            <!-- Unified Filter Utility Bar -->
            <section class="utility-bar no-print">
                <nav class="pill-tabs" aria-label="Filter Status Pembayaran">
                    <a href="<%= ctx %>/LaporanServlet?dari=<%= SecurityUtil.escapeHtml(filterDari) %>&sampai=<%= SecurityUtil.escapeHtml(filterSampai) %>&status=SEMUA"
                       class="pill-tab <%= "SEMUA".equals(filterStatus) ? "active" : "" %>">Semua</a>
                    <a href="<%= ctx %>/LaporanServlet?dari=<%= SecurityUtil.escapeHtml(filterDari) %>&sampai=<%= SecurityUtil.escapeHtml(filterSampai) %>&status=Lunas"
                       class="pill-tab <%= "Lunas".equals(filterStatus) ? "active" : "" %>">Lunas</a>
                    <a href="<%= ctx %>/LaporanServlet?dari=<%= SecurityUtil.escapeHtml(filterDari) %>&sampai=<%= SecurityUtil.escapeHtml(filterSampai) %>&status=Belum+Lunas"
                       class="pill-tab <%= "Belum Lunas".equals(filterStatus) ? "active" : "" %>">Belum Lunas</a>
                </nav>

                <form method="get" action="<%= ctx %>/LaporanServlet" style="display:flex;gap:8px;align-items:center;flex-wrap:wrap;margin:0;">
                    <input type="hidden" name="status" value="<%= SecurityUtil.escapeHtml(filterStatus) %>">
                    <span style="font-size:12px;color:var(--text-secondary);">Periode:</span>
                    <input class="form-control" type="date" name="dari" style="width:auto;" value="<%= SecurityUtil.escapeHtml(filterDari) %>">
                    <span style="color:var(--text-secondary);">&ndash;</span>
                    <input class="form-control" type="date" name="sampai" style="width:auto;" value="<%= SecurityUtil.escapeHtml(filterSampai) %>">
                    <button type="submit" class="btn btn-sm btn-primary">Terapkan</button>
                    <a href="<%= ctx %>/LaporanServlet" class="btn btn-sm">Reset</a>
                </form>
            </section>

            <!-- Transactions Ledger Table -->
            <section class="panel">
                <div class="panel-header">
                    <h2 class="panel-title">Buku Besar Transaksi</h2>
                    <span class="panel-meta"><%= daftarLaporan != null ? daftarLaporan.size() : 0 %> baris</span>
                </div>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Kode Invoice</th>
                                <th>Nomor Referensi</th>
                                <th>Tanggal</th>
                                <th>Pelanggan</th>
                                <th>Metode Bayar</th>
                                <th>Nominal</th>
                                <th>Status</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (daftarLaporan == null || daftarLaporan.isEmpty()) { %>
                                <tr><td colspan="7" class="empty-state">Belum ada data transaksi pada periode ini.</td></tr>
                            <% } else {
                                for (Map<String, String> row : daftarLaporan) {
                                    String st = row.get("status_pembayaran");
                                    String bCls = "Lunas".equalsIgnoreCase(st) ? "badge-success" : ("Dibatalkan".equalsIgnoreCase(st) ? "badge-error" : "badge-warning");
                                    double nom = Double.parseDouble(row.get("total_tagihan"));
                            %>
                                <tr>
                                    <td><span class="code-chip"><%= SecurityUtil.escapeHtml(row.get("id_invoice")) %></span></td>
                                    <td class="tnum" style="font-size:12.5px;color:var(--text-secondary);"><%= SecurityUtil.escapeHtml(row.get("nomor_invoice")) %></td>
                                    <td class="tnum"><%= SecurityUtil.escapeHtml(row.get("tanggal_invoice")) %></td>
                                    <td><strong><%= SecurityUtil.escapeHtml(row.get("nama_pemilik")) %></strong></td>
                                    <td><%= SecurityUtil.escapeHtml(row.get("metode_pembayaran")) %></td>
                                    <td class="tnum"><strong>Rp <%= String.format("%,.0f", nom) %></strong></td>
                                    <td><span class="badge <%= bCls %>"><%= SecurityUtil.escapeHtml(st) %></span></td>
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
