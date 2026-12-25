<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="com.pawcare.auth.AuthServlet"%>
<%@page import="com.pawcare.auth.Role"%>
<%@page import="com.pawcare.auth.User"%>
<%@page import="com.pawcare.config.SecurityUtil"%>
<%
    String ctx = request.getContextPath();
    User currentUser = (session != null && session.getAttribute(AuthServlet.SESSION_USER) instanceof User)
            ? (User) session.getAttribute(AuthServlet.SESSION_USER) : null;
    boolean isDokterRole = currentUser != null && currentUser.getRole() == Role.DOKTER;
    String backUrl = isDokterRole ? (ctx + "/dashboard") : (ctx + "/dokter");
    String selectedHewan = request.getParameter("id_hewan") != null ? request.getParameter("id_hewan") : "";
    List<Map<String, String>> daftarRekam = (List<Map<String, String>>) request.getAttribute("daftarRekam");
    List<Map<String, String>> daftarHewan = (List<Map<String, String>>) request.getAttribute("daftarHewan");
    String pesanSukses = (String) request.getAttribute("pesanSukses");
    String pesanError = (String) request.getAttribute("pesanError");
    String dbWarning = (String) request.getAttribute("dbWarning");
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Rekam Kesehatan Hewan — PawCare</title>
    <link rel="stylesheet" href="<%= ctx %>/css/pawcare.css?v=20261209d">
</head>
<body>
<div class="app-shell">
    <jsp:include page="/navbar.jsp">
        <jsp:param name="menu" value="rekam" />
    </jsp:include>

    <div class="main-area">
        <header class="page-header">
            <div>
                <div class="breadcrumb"><%= isDokterRole ? "Dokter Hewan / Rekam Kesehatan" : "Admin / Rekam Kesehatan" %></div>
                <h1 class="page-title">Rekam Kesehatan Hewan</h1>
                <p class="page-subtitle">Catat hasil pemeriksaan dokter dan tinjau riwayat medis pasien secara terstruktur.</p>
            </div>
            <a href="<%= backUrl %>" class="btn">Kembali ke Antrean</a>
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

            <div class="grid-sidebar-form">
                <!-- Left: Clinical Record Form -->
                <section class="panel">
                    <div class="panel-header">
                        <h2 class="panel-title">Catat Pemeriksaan Baru</h2>
                    </div>
                    <form method="post" action="<%= ctx %>/rekam" class="panel-pad">
                        <input type="hidden" name="aksi" value="tambah_rekam">
                        <div class="form-group">
                            <label class="form-label" for="id_hewan">Pasien (Kucing / Anjing)</label>
                            <select class="form-control" id="id_hewan" name="id_hewan" required>
                                <% if (daftarHewan != null) {
                                    for (Map<String, String> h : daftarHewan) {
                                        String hid = h.get("id_hewan"); %>
                                    <option value="<%= SecurityUtil.escapeHtml(hid) %>" <%= selectedHewan.equals(hid) ? "selected" : "" %>>
                                        <%= SecurityUtil.escapeHtml(hid) %> &mdash; <%= SecurityUtil.escapeHtml(h.get("nama_hewan")) %> (<%= SecurityUtil.escapeHtml(h.get("jenis_hewan")) %> / <%= SecurityUtil.escapeHtml(h.get("nama_pemilik")) %>)
                                    </option>
                                <%  }
                                } %>
                            </select>
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="keluhan">Keluhan Utama</label>
                            <textarea class="form-control" id="keluhan" name="keluhan" rows="2" required placeholder="Contoh: Nafsu makan berkurang sejak 2 hari"></textarea>
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="diagnosa">Diagnosa</label>
                            <input class="form-control" type="text" id="diagnosa" name="diagnosa" required placeholder="Contoh: Radang ringan saluran napas">
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="tindakan">Tindakan Medis</label>
                            <input class="form-control" type="text" id="tindakan" name="tindakan" placeholder="Contoh: Injeksi vitamin &amp; observasi">
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="resep_obat">Resep / Obat</label>
                            <input class="form-control" type="text" id="resep_obat" name="resep_obat" placeholder="Contoh: Obat sirup 2x1 hari selama 5 hari">
                        </div>
                        <button type="submit" class="btn btn-primary btn-block">Simpan Rekam Medis</button>
                    </form>
                </section>

                <!-- Right: Structured Clinical Chart History -->
                <section class="panel">
                    <div class="panel-header">
                        <div>
                            <h2 class="panel-title">Riwayat Rekam Kesehatan</h2>
                            <span class="panel-meta"><%= daftarRekam != null ? daftarRekam.size() : 0 %> catatan medis</span>
                        </div>
                        <input type="search" id="filterRekamInput" class="form-control" placeholder="Cari pasien, pemilik, diagnosa..." style="max-width:250px;" oninput="filterRekamCards(this.value)">
                    </div>

                    <% if (daftarRekam == null || daftarRekam.isEmpty()) { %>
                        <div class="empty-state">
                            <div class="empty-state-title">Belum ada rekam medis</div>
                            <p>Gunakan formulir di sebelah kiri untuk mencatat pemeriksaan pasien pertama.</p>
                        </div>
                    <% } else { %>
                        <div class="clinical-feed">
                            <% for (Map<String, String> r : daftarRekam) {
                                String rawTs = r.get("tanggal_periksa");
                                if (rawTs != null && rawTs.endsWith(".0")) {
                                    rawTs = rawTs.substring(0, rawTs.length() - 2);
                                }
                                String tindakanVal = r.get("tindakan");
                                if (tindakanVal == null || tindakanVal.isBlank()) tindakanVal = "-";
                                String resepVal = r.get("resep_obat");
                                if (resepVal == null || resepVal.isBlank()) resepVal = "-";
                            %>
                            <article class="clinical-card">
                                <div class="clinical-head">
                                    <div class="clinical-pet-group">
                                        <span class="clinical-pet-name"><%= SecurityUtil.escapeHtml(r.get("nama_hewan")) %></span>
                                        <span class="clinical-owner"><%= SecurityUtil.escapeHtml(r.get("jenis_hewan")) %> &middot; Pemilik: <%= SecurityUtil.escapeHtml(r.get("nama_pemilik")) %></span>
                                    </div>
                                    <div class="clinical-meta-right">
                                        <span class="clinical-date"><%= SecurityUtil.escapeHtml(rawTs) %></span>
                                        <span class="code-chip"><%= SecurityUtil.escapeHtml(r.get("id_rekam")) %></span>
                                    </div>
                                </div>

                                <div class="clinical-diag-box">
                                    <div class="clinical-field-label">Diagnosa Dokter</div>
                                    <div class="clinical-diag-val"><%= SecurityUtil.escapeHtml(r.get("diagnosa")) %></div>
                                </div>

                                <div class="clinical-grid">
                                    <div>
                                        <div class="clinical-field-label">Keluhan Awal</div>
                                        <div class="clinical-cell-val"><%= SecurityUtil.escapeHtml(r.get("keluhan")) %></div>
                                    </div>
                                    <div>
                                        <div class="clinical-field-label">Tindakan</div>
                                        <div class="clinical-cell-val"><%= SecurityUtil.escapeHtml(tindakanVal) %></div>
                                    </div>
                                    <div>
                                        <div class="clinical-field-label">Resep / Obat</div>
                                        <div class="clinical-cell-val"><%= SecurityUtil.escapeHtml(resepVal) %></div>
                                    </div>
                                </div>
                            </article>
                            <% } %>
                        </div>
                    <% } %>
                </section>
            </div>
        </main>
    </div>
</div>
<script>
    function filterRekamCards(q) {
        var term = (q || '').trim().toLowerCase();
        var cards = document.querySelectorAll('.clinical-feed .clinical-card');
        for (var i = 0; i < cards.length; i++) {
            var text = cards[i].textContent.toLowerCase();
            cards[i].style.display = (!term || text.indexOf(term) !== -1) ? '' : 'none';
        }
    }
</script>
</body>
</html>
