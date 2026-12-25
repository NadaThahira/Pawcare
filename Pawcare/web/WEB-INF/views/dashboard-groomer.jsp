<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="java.time.LocalDate"%>
<%@page import="com.pawcare.auth.AuthServlet"%>
<%@page import="com.pawcare.auth.Role"%>
<%@page import="com.pawcare.auth.User"%>
<%@page import="com.pawcare.config.SecurityUtil"%>
<%
    String ctx = request.getContextPath();
    User currentUser = (session != null && session.getAttribute(AuthServlet.SESSION_USER) instanceof User)
            ? (User) session.getAttribute(AuthServlet.SESSION_USER) : null;
    boolean isGroomerRole = currentUser != null && currentUser.getRole() == Role.GROOMER;
    String menuParam = isGroomerRole && "/dashboard".equals(request.getServletPath()) ? "dashboard" : "grooming";
    String selfUrl = "dashboard".equals(menuParam) ? (ctx + "/dashboard") : (ctx + "/grooming");
    String filterStatus = request.getParameter("status") != null ? request.getParameter("status") : "SEMUA";
    String filterTanggal = request.getAttribute("filterTanggal") != null ? (String) request.getAttribute("filterTanggal") : "";

    int bookingMenunggu = request.getAttribute("bookingMenunggu") != null ? (Integer) request.getAttribute("bookingMenunggu") : 0;
    int bookingProses = request.getAttribute("bookingProses") != null ? (Integer) request.getAttribute("bookingProses") : 0;
    int bookingSelesai = request.getAttribute("bookingSelesai") != null ? (Integer) request.getAttribute("bookingSelesai") : 0;
    List<Map<String, String>> daftarBooking = (List<Map<String, String>>) request.getAttribute("daftarBooking");
    String pesanSukses = (String) request.getAttribute("pesanSukses");
    String pesanError = (String) request.getAttribute("pesanError");
    String dbWarning = (String) request.getAttribute("dbWarning");

    Map<String, String> nextJob = null;
    if (daftarBooking != null) {
        for (Map<String, String> b : daftarBooking) {
            if ("BERLANGSUNG".equals(b.get("status_oop"))) { nextJob = b; break; }
        }
        if (nextJob == null) {
            for (Map<String, String> b : daftarBooking) {
                if ("DIJADWALKAN".equals(b.get("status_oop"))) { nextJob = b; break; }
            }
        }
    }
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Meja Groomer — PawCare</title>
    <link rel="stylesheet" href="<%= ctx %>/css/pawcare.css?v=20261209d">
</head>
<body>
<div class="app-shell">
    <jsp:include page="/navbar.jsp">
        <jsp:param name="menu" value="<%= menuParam %>" />
    </jsp:include>

    <div class="main-area">
        <header class="page-header">
            <div>
                <div class="breadcrumb"><%= isGroomerRole ? "Groomer / Meja Kerja Grooming" : "Admin / Pantauan Antrean Groomer" %></div>
                <h1 class="page-title"><%= isGroomerRole ? "Meja Groomer" : "Antrean Groomer" %></h1>
                <p class="page-subtitle">Antrean dan jadwal layanan Grooming (Kucing &amp; Anjing) dalam satu halaman tanpa bercampur dengan klinik maupun penitipan.</p>
            </div>
        </header>

        <main class="page-body">
            <% if (pesanSukses != null) { %>
                <div class="alert alert-success"><%= SecurityUtil.escapeHtml(pesanSukses) %></div>
            <% } %>
            <% if (pesanError != null) { %>
                <div class="alert alert-error"><%= SecurityUtil.escapeHtml(pesanError) %></div>
            <% } %>
            <% if (dbWarning != null) { %>
                <div class="alert alert-warning"><%= SecurityUtil.escapeHtml(dbWarning) %></div>
            <% } %>

            <!-- Zone 1: Quick Date Filter + Inline Grooming Pulse -->
            <section class="reception-topbar">
                <form method="get" action="<%= selfUrl %>" class="customer-lookup-form">
                    <input class="form-control" type="date" name="tanggal" value="<%= SecurityUtil.escapeHtml(filterTanggal) %>" style="max-width:210px;">
                    <button type="submit" class="btn btn-sm">Filter Tanggal</button>
                    <% if (!filterTanggal.isEmpty()) { %>
                        <a href="<%= selfUrl %>" class="btn btn-sm">Reset</a>
                    <% } %>
                </form>

                <div class="register-pulse">
                    <div class="pulse-item">
                        <span class="pulse-label">Menunggu:</span>
                        <span class="pulse-val" style="color:var(--info);"><%= bookingMenunggu %></span>
                    </div>
                    <span class="pulse-sep"></span>
                    <div class="pulse-item">
                        <span class="pulse-label">Dikerjakan:</span>
                        <span class="pulse-val" style="color:var(--warning);"><%= bookingProses %></span>
                    </div>
                    <span class="pulse-sep"></span>
                    <div class="pulse-item">
                        <span class="pulse-label">Selesai:</span>
                        <span class="pulse-val" style="color:var(--success);"><%= bookingSelesai %></span>
                    </div>
                </div>
            </section>

            <!-- Zone 2: Asymmetric Groomer Workbench Dock (Synchronized with Kasir Dock) -->
            <section class="cashier-dock">
                <div class="pos-terminal-panel">
                    <div>
                        <div class="pos-terminal-kicker">Meja Grooming Aktif</div>
                        <% if (nextJob != null) { %>
                            <div class="pos-terminal-title">
                                <%= SecurityUtil.escapeHtml(nextJob.get("nama_hewan")) %> (<%= SecurityUtil.escapeHtml(nextJob.get("jenis_hewan")) %>)
                                &mdash; <%= SecurityUtil.escapeHtml(nextJob.get("nama_layanan")) %>
                            </div>
                            <p class="pos-terminal-desc">
                                Kode <%= SecurityUtil.escapeHtml(nextJob.get("id_booking")) %> &middot; Pemilik: <%= SecurityUtil.escapeHtml(nextJob.get("nama_pemilik")) %> &middot;
                                Jadwal <%= SecurityUtil.escapeHtml(nextJob.get("tanggal_booking")) %> pukul <%= SecurityUtil.escapeHtml(nextJob.get("jam_booking")) %>
                            </p>
                        <% } else { %>
                            <div class="pos-terminal-title">Seluruh Antrean Grooming Selesai</div>
                            <p class="pos-terminal-desc">Belum ada hewan yang menunggu atau sedang berada di meja grooming saat ini.</p>
                        <% } %>

                        <div class="pos-cat-shortcuts">
                            <a href="<%= selfUrl %>?tanggal=<%= LocalDate.now() %>" class="pos-cat-chip">Jadwal Hari Ini</a>
                            <a href="<%= selfUrl %>" class="pos-cat-chip">Semua Jadwal Grooming</a>
                        </div>
                    </div>

                    <div class="pos-launch-row">
                        <span style="font-size:12px;color:rgba(248,245,243,0.78);">
                            <%= nextJob != null ? ("Status saat ini: " + ("BERLANGSUNG".equals(nextJob.get("status_oop")) ? "Sedang Dikerjakan" : "Menunggu Giliran")) : "Siap menerima pesanan baru dari Kasir" %>
                        </span>
                        <a href="<%= selfUrl %>?tanggal=<%= LocalDate.now() %>" class="btn btn-primary">Cek Jadwal Hari Ini &rarr;</a>
                    </div>
                </div>

                <div class="desk-side-stack">
                    <div class="desk-action-row" style="cursor:default;">
                        <div class="desk-action-left">
                            <div class="desk-icon-box">
                                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9">
                                    <circle cx="12" cy="12" r="9"/><polyline points="12 7 12 12 15 15"/>
                                </svg>
                            </div>
                            <div>
                                <div style="font-size:11px;font-weight:600;text-transform:uppercase;letter-spacing:0.05em;color:var(--text-secondary);margin-bottom:2px;">Antrean Grooming</div>
                                <div class="desk-action-title" style="font-size:17px;line-height:1.25;">
                                    <%= bookingMenunggu > 0 ? (bookingMenunggu + " Hewan Menunggu Giliran") : "Tidak Ada Hewan Menunggu" %>
                                </div>
                                <div class="desk-action-sub" style="margin-top:4px;">
                                    <%= bookingProses %> sedang dikerjakan di meja &middot; <%= bookingSelesai %> selesai
                                </div>
                            </div>
                        </div>
                    </div>

                    <a href="<%= selfUrl %>?tanggal=<%= LocalDate.now() %>#tabel-grooming" class="desk-action-row">
                        <div class="desk-action-left">
                            <div class="desk-icon-box">
                                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9">
                                    <rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/>
                                </svg>
                            </div>
                            <div>
                                <div class="desk-action-title">Jadwal Grooming Hari Ini</div>
                                <div class="desk-action-sub">Tampilkan antrean grooming khusus tanggal hari ini</div>
                            </div>
                        </div>
                        <span class="desk-cta-pill">Hari Ini</span>
                    </a>
                </div>
            </section>

            <!-- Zone 3: Scannable Grooming Table -->
            <section class="panel" id="tabel-grooming">
                <div class="panel-header">
                    <div>
                        <h2 class="panel-title">Daftar Pekerjaan Grooming</h2>
                        <span class="panel-meta">Khusus Kucing &amp; Anjing</span>
                    </div>
                    <nav class="pill-tabs" aria-label="Filter Status Grooming">
                        <% String tq = !filterTanggal.isEmpty() ? ("&tanggal=" + SecurityUtil.escapeHtml(filterTanggal)) : ""; %>
                        <a href="<%= selfUrl %>?status=SEMUA<%= tq %>#tabel-grooming" class="pill-tab <%= "SEMUA".equals(filterStatus) ? "active" : "" %>">Semua</a>
                        <a href="<%= selfUrl %>?status=DIJADWALKAN<%= tq %>#tabel-grooming" class="pill-tab <%= "DIJADWALKAN".equals(filterStatus) ? "active" : "" %>">Menunggu (<%= bookingMenunggu %>)</a>
                        <a href="<%= selfUrl %>?status=BERLANGSUNG<%= tq %>#tabel-grooming" class="pill-tab <%= "BERLANGSUNG".equals(filterStatus) ? "active" : "" %>">Dikerjakan (<%= bookingProses %>)</a>
                        <a href="<%= selfUrl %>?status=SELESAI<%= tq %>#tabel-grooming" class="pill-tab <%= "SELESAI".equals(filterStatus) ? "active" : "" %>">Selesai (<%= bookingSelesai %>)</a>
                    </nav>
                </div>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Kode</th>
                                <th>Jadwal</th>
                                <th>Hewan &amp; Pemilik</th>
                                <th>Paket Grooming</th>
                                <th>Catatan Khusus</th>
                                <th>Status</th>
                                <th>Tindakan</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (daftarBooking == null || daftarBooking.isEmpty()) { %>
                                <tr><td colspan="7" class="empty-state">Belum ada antrean grooming saat ini.</td></tr>
                            <% } else {
                                int shownRows = 0;
                                for (Map<String, String> b : daftarBooking) {
                                    String st = b.get("status_oop");
                                    if (!"SEMUA".equals(filterStatus) && !filterStatus.equals(st)) continue;
                                    shownRows++;
                                    String stLabel = "DIJADWALKAN".equals(st) ? "Menunggu" : ("BERLANGSUNG".equals(st) ? "Sedang Dikerjakan" : ("SELESAI".equals(st) ? "Selesai" : "Dibatalkan"));
                                    String bCls = "SELESAI".equals(st) ? "badge-success" : ("BERLANGSUNG".equals(st) ? "badge-warning" : ("DIBATALKAN".equals(st) ? "badge-error" : "badge-info"));
                                    String jam = b.get("jam_booking") != null && b.get("jam_booking").length() >= 5 ? b.get("jam_booking").substring(0, 5) : b.get("jam_booking");
                            %>
                                <tr>
                                    <td><span class="code-chip"><%= SecurityUtil.escapeHtml(b.get("id_booking")) %></span></td>
                                    <td class="tnum" style="white-space:nowrap;">
                                        <strong><%= SecurityUtil.escapeHtml(b.get("tanggal_booking")) %></strong>
                                        <div style="font-size:12px;color:var(--text-secondary);">Pukul <%= SecurityUtil.escapeHtml(jam) %> WIB</div>
                                    </td>
                                    <td>
                                        <strong><%= SecurityUtil.escapeHtml(b.get("nama_hewan")) %></strong>
                                        <span style="color:var(--text-secondary);">(<%= SecurityUtil.escapeHtml(b.get("jenis_hewan")) %>)</span>
                                        <div style="font-size:12px;color:var(--text-secondary);"><%= SecurityUtil.escapeHtml(b.get("nama_pemilik")) %></div>
                                    </td>
                                    <td><strong><%= SecurityUtil.escapeHtml(b.get("nama_layanan")) %></strong></td>
                                    <td style="max-width:250px;font-size:12px;color:var(--text-secondary);"><%= SecurityUtil.escapeHtml(b.get("catatan")) %></td>
                                    <td><span class="badge <%= bCls %>"><%= stLabel %></span></td>
                                    <td style="white-space:nowrap;">
                                        <% if (isGroomerRole) { %>
                                            <% if ("DIJADWALKAN".equals(st)) { %>
                                                <form method="post" action="<%= selfUrl %>" style="margin:0;">
                                                    <input type="hidden" name="aksi" value="ubahStatus">
                                                    <input type="hidden" name="id_booking" value="<%= SecurityUtil.escapeHtml(b.get("id_booking")) %>">
                                                    <input type="hidden" name="status_baru" value="BERLANGSUNG">
                                                    <button type="submit" class="btn btn-sm btn-primary">Mulai Kerjakan</button>
                                                </form>
                                            <% } else if ("BERLANGSUNG".equals(st)) { %>
                                                <form method="post" action="<%= selfUrl %>" style="margin:0;">
                                                    <input type="hidden" name="aksi" value="ubahStatus">
                                                    <input type="hidden" name="id_booking" value="<%= SecurityUtil.escapeHtml(b.get("id_booking")) %>">
                                                    <input type="hidden" name="status_baru" value="SELESAI">
                                                    <button type="submit" class="btn btn-sm btn-secondary">Tandai Selesai</button>
                                                </form>
                                            <% } else { %>
                                                <span style="font-size:12px;color:var(--text-secondary);">Selesai</span>
                                            <% } %>
                                        <% } else { %>
                                            <span style="font-size:12px;color:var(--text-secondary);">Dikelola Groomer</span>
                                        <% } %>
                                    </td>
                                </tr>
                            <%  }
                                if (shownRows == 0) { %>
                                    <tr><td colspan="7" class="empty-state">Tidak ada pesanan dengan status ini. <a href="<%= selfUrl %>?status=SEMUA#tabel-grooming">Tampilkan semua</a></td></tr>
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
