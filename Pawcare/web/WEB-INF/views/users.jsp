<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.pawcare.auth.User"%>
<%@page import="com.pawcare.config.SecurityUtil"%>
<%
    String ctx = request.getContextPath();
    List<User> daftarUser = (List<User>) request.getAttribute("daftarUser");
    String pesanSukses = (String) request.getAttribute("pesanSukses");
    String pesanError = (String) request.getAttribute("pesanError");
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Manajemen Pengguna — PawCare</title>
    <link rel="stylesheet" href="<%= ctx %>/css/pawcare.css?v=20261209c">
</head>
<body>
<div class="app-shell">
    <jsp:include page="/navbar.jsp">
        <jsp:param name="menu" value="users" />
    </jsp:include>

    <div class="main-area">
        <header class="page-header">
            <div>
                <div class="breadcrumb">Admin / Manajemen Pengguna</div>
                <h1 class="page-title">Pengguna &amp; Hak Akses (RBAC)</h1>
                <p class="page-subtitle">Kelola akun Admin, Kasir, Groomer, dan Dokter Hewan. Akun yang dinonaktifkan dapat dihapus permanen.</p>
            </div>
        </header>

        <main class="page-body">
            <% if (pesanSukses != null) { %>
                <div class="alert alert-success"><%= SecurityUtil.escapeHtml(pesanSukses) %></div>
            <% } %>
            <% if (pesanError != null) { %>
                <div class="alert alert-error"><%= SecurityUtil.escapeHtml(pesanError) %></div>
            <% } %>

            <div class="grid-sidebar-form">
                <section class="panel">
                    <div class="panel-header">
                        <h2 class="panel-title">Tambah Akun Staf</h2>
                    </div>
                    <form method="post" action="<%= ctx %>/users" class="panel-pad">
                        <input type="hidden" name="aksi" value="tambah_user">
                        <div class="form-group">
                            <label class="form-label" for="nama">Nama Lengkap</label>
                            <input class="form-control" type="text" id="nama" name="nama" required placeholder="Contoh: Salwa Nabilah">
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="email">Email</label>
                            <input class="form-control" type="email" id="email" name="email" required placeholder="staf@pawcare.id">
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="role">Role Akses</label>
                            <select class="form-control" id="role" name="role" required onchange="toggleStaffFields()">
                                <option value="KASIR">Kasir (Etalase, Booking &amp; Pembayaran)</option>
                                <option value="GROOMER">Groomer (Antrean Grooming)</option>
                                <option value="DOKTER">Dokter Hewan (Klinik &amp; Rekam Medis)</option>
                                <option value="ADMIN">Admin (Akses Penuh)</option>
                            </select>
                        </div>
                        <div id="staff-extra-fields" style="display:none;padding:12px;border:1px solid var(--border);border-radius:var(--radius-sm);background:var(--bg-ivory);margin-bottom:13px;">
                            <div style="font-size:11px;font-weight:600;text-transform:uppercase;letter-spacing:0.04em;color:var(--sage-forest);margin-bottom:8px;">Detail Petugas (Otomatis Masuk Form Booking)</div>
                            <div class="form-group">
                                <label class="form-label" id="lbl-info-1" for="info_utama">Level Sertifikasi</label>
                                <input class="form-control" type="text" id="info_utama" name="info_utama" placeholder="Contoh: Senior / Junior">
                            </div>
                            <div class="form-row">
                                <div class="form-group" style="margin-bottom:0;">
                                    <label class="form-label" id="lbl-info-2" for="info_sekunder">Shift</label>
                                    <input class="form-control" type="text" id="info_sekunder" name="info_sekunder" placeholder="Pagi / Siang">
                                </div>
                                <div class="form-group" style="margin-bottom:0;">
                                    <label class="form-label" for="no_telepon">No. Telepon</label>
                                    <input class="form-control" type="text" id="no_telepon" name="no_telepon" placeholder="0812xxxx">
                                </div>
                            </div>
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="password">Password Awal</label>
                            <input class="form-control" type="password" id="password" name="password" minlength="6" required placeholder="Minimal 6 karakter">
                        </div>
                        <button type="submit" class="btn btn-primary btn-block">Simpan Akun</button>
                    </form>
                </section>

                <section class="panel">
                    <div class="panel-header">
                        <h2 class="panel-title">Daftar Akun Terdaftar</h2>
                        <span class="panel-meta"><%= daftarUser != null ? daftarUser.size() : 0 %> akun</span>
                    </div>
                    <div class="table-wrap">
                        <table class="data-table">
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Nama &amp; Email</th>
                                    <th>Role</th>
                                    <th>Status</th>
                                    <th>Aksi</th>
                                </tr>
                            </thead>
                            <tbody>
                                <% if (daftarUser == null || daftarUser.isEmpty()) { %>
                                    <tr><td colspan="5" class="empty-state">Belum ada data pengguna.</td></tr>
                                <% } else {
                                    for (User u : daftarUser) { %>
                                    <tr>
                                        <td><span class="code-chip"><%= SecurityUtil.escapeHtml(u.getIdUser()) %></span></td>
                                        <td>
                                            <strong><%= SecurityUtil.escapeHtml(u.getNama()) %></strong>
                                            <div style="font-size:12px;color:var(--text-secondary);"><%= SecurityUtil.escapeHtml(u.getEmail()) %></div>
                                        </td>
                                        <td><span class="badge badge-neutral"><%= u.getRole().getLabel() %></span></td>
                                        <td><span class="badge <%= u.isAktif() ? "badge-success" : "badge-error" %>"><%= u.isAktif() ? "Aktif" : "Nonaktif" %></span></td>
                                        <td style="white-space:nowrap;">
                                            <form method="post" action="<%= ctx %>/users" style="display:inline;">
                                                <input type="hidden" name="aksi" value="toggle_aktif">
                                                <input type="hidden" name="id_user" value="<%= SecurityUtil.escapeHtml(u.getIdUser()) %>">
                                                <input type="hidden" name="aktif_baru" value="<%= u.isAktif() ? "0" : "1" %>">
                                                <button type="submit" class="btn btn-sm">
                                                    <%= u.isAktif() ? "Nonaktifkan" : "Aktifkan" %>
                                                </button>
                                            </form>
                                            <% if (!u.isAktif()) { %>
                                                <form method="post" action="<%= ctx %>/users" style="display:inline;">
                                                    <input type="hidden" name="aksi" value="hapus_user">
                                                    <input type="hidden" name="id_user" value="<%= SecurityUtil.escapeHtml(u.getIdUser()) %>">
                                                    <button type="submit" class="btn btn-sm btn-danger" onclick="return confirm('Hapus permanen akun nonaktif ini?')">Hapus Akun</button>
                                                </form>
                                            <% } %>
                                        </td>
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
    function toggleStaffFields() {
        var r = document.getElementById('role').value;
        var box = document.getElementById('staff-extra-fields');
        var l1 = document.getElementById('lbl-info-1');
        var l2 = document.getElementById('lbl-info-2');
        var i1 = document.getElementById('info_utama');
        var i2 = document.getElementById('info_sekunder');
        if (r === 'GROOMER') {
            box.style.display = 'block';
            l1.textContent = 'Level Sertifikasi';
            i1.placeholder = 'Contoh: Senior / Junior';
            l2.textContent = 'Shift Kerja';
            i2.placeholder = 'Pagi / Siang';
        } else if (r === 'DOKTER') {
            box.style.display = 'block';
            l1.textContent = 'Spesialisasi Dokter';
            i1.placeholder = 'Contoh: Hewan Kecil / Bedah';
            l2.textContent = 'No. STR';
            i2.placeholder = 'Contoh: STR-002';
        } else {
            box.style.display = 'none';
        }
    }
</script>
</body>
</html>
