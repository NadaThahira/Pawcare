<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="java.math.BigDecimal"%>
<%@page import="com.pawcare.config.SecurityUtil"%>
<%@page import="com.pawcare.keuangan.PaymentGatewayConfig"%>
<%@page import="com.pawcare.keuangan.PaymentGatewayService"%>
<%
    if (request.getAttribute("daftarInvoice") == null && request.getAttribute("pesanError") == null) {
        response.sendRedirect(request.getContextPath() + "/pembayaran");
        return;
    }
    String ctx = request.getContextPath();
    boolean liveSandbox = Boolean.TRUE.equals(request.getAttribute("liveSandbox"));
    List<Map<String, String>> daftarInvoice = (List<Map<String, String>>) request.getAttribute("daftarInvoice");
    List<Map<String, String>> daftarPemilik = (List<Map<String, String>>) request.getAttribute("daftarPemilik");
    PaymentGatewayService.PaymentResult hasilGateway =
            (PaymentGatewayService.PaymentResult) request.getAttribute("hasilGateway");
    String gatewayInvoiceId = (String) request.getAttribute("gatewayInvoiceId");
    String gatewayMetode = (String) request.getAttribute("gatewayMetode");
    BigDecimal gatewayNominal = (BigDecimal) request.getAttribute("gatewayNominal");
    String pesanSukses = (String) request.getAttribute("pesanSukses");
    String pesanError = (String) request.getAttribute("pesanError");

    int countUnpaid = 0;
    int countPaid = 0;
    if (daftarInvoice != null) {
        for (Map<String, String> inv : daftarInvoice) {
            if ("Lunas".equalsIgnoreCase(inv.get("status_pembayaran"))) countPaid++;
            else if ("Belum Lunas".equalsIgnoreCase(inv.get("status_pembayaran"))) countUnpaid++;
        }
    }
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Transaksi &amp; Pembayaran — PawCare</title>
    <link rel="stylesheet" href="<%= ctx %>/css/pawcare.css?v=20261209c">
</head>
<body>
<div class="app-shell">
    <jsp:include page="navbar.jsp">
        <jsp:param name="menu" value="pembayaran" />
    </jsp:include>

    <div class="main-area">
        <header class="page-header">
            <div>
                <div class="breadcrumb">Kasir &amp; Keuangan / Penyelesaian Pembayaran</div>
                <h1 class="page-title">Transaksi &amp; Pembayaran</h1>
                <p class="page-subtitle">Seluruh invoice otomatis terbit dari Etalase Produk dan Booking Layanan. Pilih tagihan untuk memproses pembayaran.</p>
            </div>
            <div class="shortcut-bar">
                <a href="<%= ctx %>/etalase" class="shortcut-pill"><span class="shortcut-dot"></span>+ Belanja Etalase</a>
                <a href="<%= ctx %>/booking" class="shortcut-pill"><span class="shortcut-dot"></span>+ Booking Layanan</a>
            </div>
        </header>

        <main class="page-body">
            <% if (pesanSukses != null) { %>
                <div class="alert alert-success"><%= SecurityUtil.escapeHtml(pesanSukses) %></div>
            <% } %>
            <% if (pesanError != null) { %>
                <div class="alert alert-error"><%= SecurityUtil.escapeHtml(pesanError) %></div>
            <% } %>

            <!-- Unified Utility Pulse Bar -->
            <section class="utility-bar">
                <div class="pulse-strip">
                    <div class="pulse-item">
                        <span class="pulse-label">Menunggu Pembayaran:</span>
                        <span class="pulse-val" style="color:var(--warning);"><%= countUnpaid %> invoice</span>
                    </div>
                    <span class="pulse-sep"></span>
                    <div class="pulse-item">
                        <span class="pulse-label">Selesai Lunas:</span>
                        <span class="pulse-val" style="color:var(--success);"><%= countPaid %> invoice</span>
                    </div>
                </div>
                <span class="badge <%= liveSandbox ? "badge-success" : "badge-neutral" %>">
                    <%= liveSandbox ? "Gateway: Midtrans Sandbox LIVE" : "Gateway: Simulasi Lokal" %>
                </span>
            </section>

            <% if (hasilGateway != null && hasilGateway.isSukses()) { %>
                <section class="panel panel-pad" style="border-color:var(--sage-forest);background:var(--sage-tint);">
                    <div style="display:flex;flex-wrap:wrap;justify-content:space-between;align-items:center;gap:14px;">
                        <div>
                            <div style="font-size:11px;font-weight:600;text-transform:uppercase;letter-spacing:0.05em;color:var(--sage-forest);">Sesi Pembayaran Siap</div>
                            <h3 style="font-size:16px;margin-top:2px;">Invoice <%= SecurityUtil.escapeHtml(gatewayInvoiceId) %> &mdash; Rp <%= String.format("%,.0f", gatewayNominal) %></h3>
                            <div style="font-size:12.5px;color:var(--text-secondary);margin-top:4px;">
                                Metode: <strong><%= SecurityUtil.escapeHtml(gatewayMetode) %></strong> &middot;
                                Order ID: <code><%= SecurityUtil.escapeHtml(hasilGateway.getOrderId()) %></code> &middot;
                                Token: <code><%= SecurityUtil.escapeHtml(SecurityUtil.maskToken(hasilGateway.getToken())) %></code>
                            </div>
                        </div>

                        <div style="display:flex;gap:8px;flex-wrap:wrap;">
                            <% if (!hasilGateway.isModeSimulasi() && hasilGateway.getToken() != null && !hasilGateway.getToken().isBlank()) { %>
                                <button type="button" class="btn btn-secondary" onclick="bukaSnapPopup()">Bayar via Midtrans (Popup)</button>
                            <% } %>
                            <form method="post" action="<%= ctx %>/pembayaran" id="form-konfirmasi-lunas" style="margin:0;">
                                <input type="hidden" name="aksi" value="konfirmasi_lunas">
                                <input type="hidden" name="id_invoice" value="<%= SecurityUtil.escapeHtml(gatewayInvoiceId) %>">
                                <input type="hidden" name="metode" value="<%= SecurityUtil.escapeHtml(gatewayMetode) %>">
                                <input type="hidden" name="referensi" value="SNAP-<%= SecurityUtil.escapeHtml(hasilGateway.getToken()) %>">
                                <button type="submit" class="btn btn-primary">Konfirmasi Pembayaran Lunas</button>
                            </form>
                        </div>
                    </div>
                </section>
            <% } %>

            <div class="grid-sidebar-form">
                <!-- Left: Payment Terminal -->
                <section class="panel">
                    <div class="panel-header">
                        <h2 class="panel-title">Terminal Pembayaran</h2>
                    </div>
                    <form method="post" action="<%= ctx %>/pembayaran" class="panel-pad">
                        <input type="hidden" name="aksi" value="gabung_tagihan">
                        <div class="form-group">
                            <label class="form-label" for="gab_id_pemilik">Gabung Tagihan Pemilik</label>
                            <select class="form-control" id="gab_id_pemilik" name="id_pemilik" required>
                                <option value="">-- Pilih Pemilik --</option>
                                <% if (daftarPemilik != null) {
                                    for (Map<String, String> pm : daftarPemilik) { %>
                                        <option value="<%= SecurityUtil.escapeHtml(pm.get("id_pemilik")) %>">
                                            <%= SecurityUtil.escapeHtml(pm.get("nama_pemilik")) %>
                                        </option>
                                <%  }
                                } %>
                            </select>
                        </div>
                        <button type="submit" class="btn btn-secondary">Gabungkan Tagihan</button>
                    </form>

                    <form method="post" action="<%= ctx %>/pembayaran" class="panel-pad">
                        <input type="hidden" name="aksi" value="bayar_gateway">

                        <div class="form-group">
                            <label class="form-label" for="id_invoice">Pilih Invoice Belum Lunas</label>
                            <select class="form-control" id="id_invoice" name="id_invoice" required onchange="syncCustomerName(this)">
                                <option value="">-- Pilih Tagihan --</option>
                                <% if (daftarInvoice != null) {
                                    for (Map<String, String> inv : daftarInvoice) {
                                        if ("Belum Lunas".equalsIgnoreCase(inv.get("status_pembayaran"))) {
                                            double tot = Double.parseDouble(inv.get("total_tagihan"));
                                %>
                                            <option value="<%= SecurityUtil.escapeHtml(inv.get("id_invoice")) %>"
                                                    data-owner="<%= SecurityUtil.escapeHtml(inv.get("nama_pemilik")) %>">
                                                <%= SecurityUtil.escapeHtml(inv.get("id_invoice")) %> &mdash; <%= SecurityUtil.escapeHtml(inv.get("nama_pemilik")) %> (Rp <%= String.format("%,.0f", tot) %>)
                                            </option>
                                <%      }
                                    }
                                } %>
                            </select>
                        </div>

                        <div class="form-group">
                            <label class="form-label" for="nama_pelanggan">Nama Pembayar</label>
                            <input class="form-control" type="text" id="nama_pelanggan" name="nama_pelanggan" placeholder="Terisi otomatis saat memilih invoice" required>
                        </div>

                        <div class="form-group">
                            <label class="form-label" for="metode">Metode Pembayaran</label>
                            <select class="form-control" id="metode" name="metode" required>
                                <option value="QRIS">QRIS / E-Wallet</option>
                                <option value="Transfer Bank">Transfer Bank (Virtual Account)</option>
                            </select>
                        </div>

                        <button type="submit" class="btn btn-primary btn-block">Buat Sesi Pembayaran</button>
                    </form>

                    <form method="post" action="<%= ctx %>/pembayaran" class="panel-pad" style="border-top:1px solid #e5e7eb;">
                        <input type="hidden" name="aksi" value="konfirmasi_lunas">
                        <input type="hidden" name="metode" value="Tunai">
                        <input type="hidden" name="referensi" value="-">

                        <div class="form-group">
                            <label class="form-label" for="tunai_id_invoice">Pembayaran Tunai</label>
                            <select class="form-control" id="tunai_id_invoice" name="id_invoice" required>
                                <option value="">-- Pilih Tagihan --</option>
                                <% if (daftarInvoice != null) {
                                    for (Map<String, String> inv : daftarInvoice) {
                                        if ("Belum Lunas".equalsIgnoreCase(inv.get("status_pembayaran"))) { %>
                                            <option value="<%= SecurityUtil.escapeHtml(inv.get("id_invoice")) %>">
                                                <%= SecurityUtil.escapeHtml(inv.get("id_invoice")) %> &mdash; <%= SecurityUtil.escapeHtml(inv.get("nama_pemilik")) %> (Rp <%= SecurityUtil.escapeHtml(inv.get("total_tagihan")) %>)
                                            </option>
                                <%      }
                                    }
                                } %>
                            </select>
                        </div>

                        <div class="form-group">
                            <label class="form-label" for="uang_diterima">Uang Diterima (Rp)</label>
                            <input class="form-control" type="number" id="uang_diterima" name="uang_diterima" min="0" step="1" required>
                            <small style="color:var(--text-secondary);">Isi dengan jumlah uang yang diterima dari pelanggan. Kembalian dihitung otomatis.</small>
                        </div>

                        <button type="submit" class="btn btn-secondary btn-block">Konfirmasi Tunai Lunas</button>
                    </form>
                </section>

                <!-- Right: Invoices Ledger -->
                <section class="panel">
                    <div class="panel-header">
                        <h2 class="panel-title">Daftar Invoice &amp; Status</h2>
                        <span class="panel-meta"><%= daftarInvoice != null ? daftarInvoice.size() : 0 %> invoice tercatat</span>
                    </div>
                    <div class="table-wrap">
                        <table class="data-table">
                            <thead>
                                <tr>
                                    <th>Kode</th>
                                    <th>Nomor Referensi</th>
                                    <th>Pelanggan</th>
                                    <th>Tanggal</th>
                                    <th>Nominal</th>
                                    <th>Status</th>
                                </tr>
                            </thead>
                            <tbody>
                                <% if (daftarInvoice == null || daftarInvoice.isEmpty()) { %>
                                    <tr><td colspan="6" class="empty-state">Belum ada invoice tercatat. Buat transaksi melalui Etalase atau Booking Layanan.</td></tr>
                                <% } else {
                                    for (Map<String, String> inv : daftarInvoice) {
                                        String st = inv.get("status_pembayaran");
                                        String bCls = "Lunas".equalsIgnoreCase(st) ? "badge-success" : ("Dibatalkan".equalsIgnoreCase(st) ? "badge-error" : "badge-warning");
                                        double tot = Double.parseDouble(inv.get("total_tagihan"));
                                %>
                                    <tr>
                                        <td><span class="code-chip"><%= SecurityUtil.escapeHtml(inv.get("id_invoice")) %></span></td>
                                        <td class="tnum" style="font-size:12.5px;color:var(--text-secondary);"><%= SecurityUtil.escapeHtml(inv.get("nomor_invoice")) %></td>
                                        <td><strong><%= SecurityUtil.escapeHtml(inv.get("nama_pemilik")) %></strong></td>
                                        <td class="tnum"><%= SecurityUtil.escapeHtml(inv.get("tanggal_invoice")) %></td>
                                        <td class="tnum"><strong>Rp <%= String.format("%,.0f", tot) %></strong></td>
                                        <td><span class="badge <%= bCls %>"><%= SecurityUtil.escapeHtml(st) %></span></td>
                                    </tr>
                                <%  }
                                } %>
                            </tbody>
                        </table>
                    </div>
                </section>
            </div>
        </main>
    </div>
</div>
<script>
    function syncCustomerName(sel) {
        var opt = sel.options[sel.selectedIndex];
        var owner = opt ? opt.getAttribute('data-owner') : '';
        if (owner && owner !== '-') {
            document.getElementById('nama_pelanggan').value = owner;
        }
    }
</script>
<% if (hasilGateway != null && hasilGateway.isSukses() && !hasilGateway.isModeSimulasi()
        && hasilGateway.getToken() != null && !hasilGateway.getToken().isBlank()) { %>
<script type="text/javascript"
        src="https://app.sandbox.midtrans.com/snap/snap.js"
        data-client-key="<%= SecurityUtil.escapeHtml(PaymentGatewayConfig.getClientKey()) %>"></script>
<script>
    function bukaSnapPopup() {
        if (typeof window.snap === 'undefined') {
            alert('Midtrans Snap.js belum termuat. Periksa koneksi internet atau Client Key.');
            return;
        }
        window.snap.pay('<%= SecurityUtil.escapeHtml(hasilGateway.getToken()) %>', {
            onSuccess: function () {
                var f = document.getElementById('form-konfirmasi-lunas');
                if (f) f.submit();
            },
            onPending: function () {
                // Tetap di halaman PawCare; kasir bisa konfirmasi setelah dibayar
            },
            onError: function () {
                alert('Terjadi kendala saat memproses pembayaran di Midtrans.');
            }
        });
    }
    window.addEventListener('DOMContentLoaded', function () {
        bukaSnapPopup();
    });
</script>
<% } %>
</body>
</html>
