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
    boolean isDokterRole = currentUser != null && currentUser.getRole() == Role.DOKTER;
    String menuParam = request.getAttribute("activeMenuOverride") != null
            ? (String) request.getAttribute("activeMenuOverride") : "dashboard";
    String selfUrl = "antrean_dokter".equals(menuParam) ? (ctx + "/dokter") : (ctx + "/dashboard");
    String filterStatus = request.getParameter("status") != null ? request.getParameter("status") : "SEMUA";
    String filterTanggal = request.getAttribute("filterTanggal") != null ? (String) request.getAttribute("filterTanggal") : "";

    int bookingMenunggu = request.getAttribute("bookingMenunggu") != null ? (Integer) request.getAttribute("bookingMenunggu") : 0;
    int bookingProses = request.getAttribute("bookingProses") != null ? (Integer) request.getAttribute("bookingProses") : 0;
    int bookingSelesai = request.getAttribute("bookingSelesai") != null ? (Integer) request.getAttribute("bookingSelesai") : 0;
    List<Map<String, String>> daftarBooking = (List<Map<String, String>>) request.getAttribute("daftarBooking");
    List<Map<String, String>> daftarRekam = (List<Map<String, String>>) request.getAttribute("daftarRekam");
    String pesanSukses = (String) request.getAttribute("pesanSukses");
    String pesanError = (String) request.getAttribute("pesanError");
    String dbWarning = (String) request.getAttribute("dbWarning");

    Map<String, String> nextPatient = null;
    if (daftarBooking != null) {
        for (Map<String, String> b : daftarBooking) {
            if ("BERLANGSUNG".equals(b.get("status_oop"))) { nextPatient = b; break; }
        }
        if (nextPatient == null) {
            for (Map<String, String> b : daftarBooking) {
                if ("DIJADWALKAN".equals(b.get("status_oop"))) { nextPatient = b; break; }
            }
        }
    }
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Meja Klinik Dokter — PawCare</title>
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
                <div class="breadcrumb"><%= isDokterRole ? "Dokter Hewan / Meja Klinik" : "Admin / Pantauan Antrean Dokter" %></div>
                <h1 class="page-title"><%= isDokterRole ? "Meja Klinik Dokter" : "Antrean Dokter Hewan" %></h1>
                <p class="page-subtitle">Antrean dan jadwal pasien Konsultasi &amp; Vaksinasi dalam satu halaman (tidak termasuk Penitipan maupun Grooming).</p>
            </div>
            <a href="<%= ctx %>/rekam" class="btn btn-primary"><%= isDokterRole ? "+ Catat Rekam Medis" : "Lihat Rekam Kesehatan" %></a>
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

            <!-- Zone 1: Quick Date Filter + Inline Clinical Pulse -->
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
                        <span class="pulse-label">Diperiksa:</span>
                        <span class="pulse-val" style="color:var(--warning);"><%= bookingProses %></span>
                    </div>
                    <span class="pulse-sep"></span>
                    <div class="pulse-item">
                        <span class="pulse-label">Rekam Medis:</span>
                        <span class="pulse-val" style="color:var(--success);"><%= daftarRekam != null ? daftarRekam.size() : 0 %></span>
                    </div>
                </div>
            </section>

            <!-- Zone 2: Asymmetric Clinic Dock (Synchronized with Kasir Dock) -->
            <section class="cashier-dock">
                <div class="pos-terminal-panel">
                    <div>
                        <div class="pos-terminal-kicker">Ruang Pemeriksaan Klinik</div>
                        <% if (nextPatient != null) { %>
                            <div class="pos-terminal-title">
                                <%= SecurityUtil.escapeHtml(nextPatient.get("nama_hewan")) %> (<%= SecurityUtil.escapeHtml(nextPatient.get("jenis_hewan")) %>)
                                &mdash; <%= SecurityUtil.escapeHtml(nextPatient.get("nama_layanan")) %>
                            </div>
                            <p class="pos-terminal-desc">
                                Kode <%= SecurityUtil.escapeHtml(nextPatient.get("id_booking")) %> &middot; Pemilik: <%= SecurityUtil.escapeHtml(nextPatient.get("nama_pemilik")) %> &middot;
                                Jadwal <%= SecurityUtil.escapeHtml(nextPatient.get("tanggal_booking")) %> pukul <%= SecurityUtil.escapeHtml(nextPatient.get("jam_booking")) %>
                            </p>
                        <% } else { %>
                            <div class="pos-terminal-title">Tidak Ada Antrean Pemeriksaan Aktif</div>
                            <p class="pos-terminal-desc">Seluruh pasien konsultasi dan vaksinasi saat ini telah selesai ditangani. Anda dapat meninjau atau mencatat rekam kesehatan.</p>
                        <% } %>

                        <div class="pos-cat-shortcuts">
                            <a href="<%= ctx %>/rekam" class="pos-cat-chip">Rekam Kesehatan</a>
                            <a href="<%= selfUrl %>?tanggal=<%= LocalDate.now() %>" class="pos-cat-chip">Pasien Hari Ini</a>
                        </div>
                    </div>

                    <div class="pos-launch-row">
                        <span style="font-size:12px;color:rgba(248,245,243,0.78);">
                            <%= nextPatient != null ? ("Status saat ini: " + ("BERLANGSUNG".equals(nextPatient.get("status_oop")) ? "Sedang Diperiksa" : "Menunggu Pemeriksaan")) : "Siap menerima pasien konsultasi &amp; vaksinasi" %>
                        </span>
                        <a href="<%= selfUrl %>?tanggal=<%= LocalDate.now() %>" class="btn btn-primary">Cek Pasien Hari Ini &rarr;</a>
                    </div>
                </div>

                <div class="desk-side-stack">
                    <div class="desk-action-row" style="cursor:default;">
                        <div class="desk-action-left">
                            <div class="desk-icon-box">
                                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9">
                                    <path d="M22 12h-4l-3 9L9 3l-3 9H2"/>
                                </svg>
                            </div>
                            <div>
                                <div style="font-size:11px;font-weight:600;text-transform:uppercase;letter-spacing:0.05em;color:var(--text-secondary);margin-bottom:2px;">Antrean Klinik</div>
                                <div class="desk-action-title" style="font-size:17px;line-height:1.25;">
                                    <%= bookingMenunggu > 0 ? (bookingMenunggu + " Pasien Menunggu Diperiksa") : "Tidak Ada Pasien Menunggu" %>
                                </div>
                                <div class="desk-action-sub" style="margin-top:4px;">
                                    <%= bookingProses %> sedang diperiksa &middot; <%= bookingSelesai %> selesai
                                </div>
                            </div>
                        </div>
                    </div>

                    <a href="<%= ctx %>/rekam" class="desk-action-row <%= bookingProses > 0 ? "urgent" : "" %>">
                        <div class="desk-action-left">
                            <div class="desk-icon-box">
                                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9">
                                    <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/>
                                </svg>
                            </div>
                            <div>
                                <div class="desk-action-title">Catat Rekam Kesehatan</div>
                                <div class="desk-action-sub">
                                    <%= bookingProses > 0 ? (bookingProses + " pasien sedang diperiksa &mdash; catat diagnosa &amp; resep") : "Tulis keluhan, diagnosa, tindakan, dan resep obat pasien" %>
                                </div>
                            </div>
                        </div>
                        <span class="desk-cta-pill">Tulis Rekam</span>
                    </a>
                </div>
            </section>

            <!-- Zone 3: Scannable Clinic Queue -->
            <section class="panel" id="tabel-klinik">
                <div class="panel-header">
                    <div>
                        <h2 class="panel-title">Daftar Pasien Konsultasi &amp; Vaksinasi</h2>
                        <span class="panel-meta">Khusus Kucing &amp; Anjing</span>
                    </div>
                    <nav class="pill-tabs" aria-label="Filter Status Pasien">
                        <% String tq = !filterTanggal.isEmpty() ? ("&tanggal=" + SecurityUtil.escapeHtml(filterTanggal)) : ""; %>
                        <a href="<%= selfUrl %>?status=SEMUA<%= tq %>#tabel-klinik" class="pill-tab <%= "SEMUA".equals(filterStatus) ? "active" : "" %>">Semua</a>
                        <a href="<%= selfUrl %>?status=DIJADWALKAN<%= tq %>#tabel-klinik" class="pill-tab <%= "DIJADWALKAN".equals(filterStatus) ? "active" : "" %>">Menunggu (<%= bookingMenunggu %>)</a>
                        <a href="<%= selfUrl %>?status=BERLANGSUNG<%= tq %>#tabel-klinik" class="pill-tab <%= "BERLANGSUNG".equals(filterStatus) ? "active" : "" %>">Diperiksa (<%= bookingProses %>)</a>
                        <a href="<%= selfUrl %>?status=SELESAI<%= tq %>#tabel-klinik" class="pill-tab <%= "SELESAI".equals(filterStatus) ? "active" : "" %>">Selesai (<%= bookingSelesai %>)</a>
                    </nav>
                </div>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Kode</th>
                                <th>Jadwal</th>
                                <th>Pasien &amp; Pemilik</th>
                                <th>Layanan Klinik</th>
                                <th>Catatan</th>
                                <th>Status</th>
                                <th>Tindakan</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (daftarBooking == null || daftarBooking.isEmpty()) { %>
                                <tr><td colspan="7" class="empty-state">Tidak ada pasien Konsultasi atau Vaksinasi dalam antrean saat ini.</td></tr>
                            <% } else {
                                int shownRows = 0;
                                for (Map<String, String> b : daftarBooking) {
                                    String st = b.get("status_oop");
                                    if (!"SEMUA".equals(filterStatus) && !filterStatus.equals(st)) continue;
                                    shownRows++;
                                    String stLabel = "DIJADWALKAN".equals(st) ? "Menunggu" : ("BERLANGSUNG".equals(st) ? "Sedang Diperiksa" : ("SELESAI".equals(st) ? "Selesai" : "Dibatalkan"));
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
                                    <td>
                                        <strong><%= SecurityUtil.escapeHtml(b.get("nama_layanan")) %></strong>
                                        <div style="margin-top:2px;"><span class="badge badge-neutral"><%= SecurityUtil.escapeHtml(b.get("kategori_layanan")) %></span></div>
                                    </td>
                                    <td style="max-width:240px;font-size:12px;color:var(--text-secondary);"><%= SecurityUtil.escapeHtml(b.get("catatan")) %></td>
                                    <td><span class="badge <%= bCls %>"><%= stLabel %></span></td>
                                    <td style="white-space:nowrap;">
                                        <% if (isDokterRole) { %>
                                            <% if ("DIJADWALKAN".equals(st)) { %>
                                                <form method="post" action="<%= ctx %>/dashboard" style="display:inline;">
                                                    <input type="hidden" name="aksi" value="ubahStatus">
                                                    <input type="hidden" name="id_booking" value="<%= SecurityUtil.escapeHtml(b.get("id_booking")) %>">
                                                    <input type="hidden" name="status_baru" value="BERLANGSUNG">
                                                    <button type="submit" class="btn btn-sm btn-primary">Mulai Periksa</button>
                                                </form>
                                            <% } else if ("BERLANGSUNG".equals(st)) { %>
                                                <form method="post" action="<%= ctx %>/dashboard" style="display:inline;">
                                                    <input type="hidden" name="aksi" value="ubahStatus">
                                                    <input type="hidden" name="id_booking" value="<%= SecurityUtil.escapeHtml(b.get("id_booking")) %>">
                                                    <input type="hidden" name="status_baru" value="SELESAI">
                                                    <button type="submit" class="btn btn-sm btn-secondary">Tandai Selesai</button>
                                                </form>
                                            <% } else { %>
                                                <a href="<%= ctx %>/rekam?id_hewan=<%= SecurityUtil.escapeHtml(b.get("id_hewan")) %>" class="btn btn-sm">Isi Rekam</a>
                                            <% } %>
                                        <% } else { %>
                                            <span style="font-size:12px;color:var(--text-secondary);">Dikelola Dokter</span>
                                        <% } %>
                                    </td>
                                </tr>
                            <%  }
                                if (shownRows == 0) { %>
                                    <tr><td colspan="7" class="empty-state">Tidak ada pasien dengan status ini. <a href="<%= selfUrl %>?status=SEMUA#tabel-klinik">Tampilkan semua</a></td></tr>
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
