<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="java.util.LinkedHashMap"%>
<%@page import="java.time.LocalDate"%>
<%@page import="com.pawcare.auth.AuthServlet"%>
<%@page import="com.pawcare.auth.Role"%>
<%@page import="com.pawcare.auth.User"%>
<%@page import="com.pawcare.config.SecurityUtil"%>
<%
    if (request.getAttribute("daftarBooking") == null && request.getAttribute("pesanError") == null) {
        response.sendRedirect(request.getContextPath() + "/booking");
        return;
    }
    String ctx = request.getContextPath();
    User currentUser = (session != null && session.getAttribute(AuthServlet.SESSION_USER) instanceof User)
            ? (User) session.getAttribute(AuthServlet.SESSION_USER) : null;
    Role role = currentUser != null ? currentUser.getRole() : null;
    boolean isAdmin = role == Role.ADMIN;
    boolean isGroomer = role == Role.GROOMER;
    boolean isDokter = role == Role.DOKTER;
    boolean readOnlyBookingForm = isGroomer || isDokter;

    List<Map<String, String>> daftarHewan = (List<Map<String, String>>) request.getAttribute("daftarHewan");
    List<Map<String, String>> daftarLayanan = (List<Map<String, String>>) request.getAttribute("daftarLayanan");
    List<Map<String, String>> daftarPetugas = (List<Map<String, String>>) request.getAttribute("daftarPetugas");
    List<Map<String, String>> daftarBooking = (List<Map<String, String>>) request.getAttribute("daftarBooking");
    String filterTanggal = (String) request.getAttribute("filterTanggal");
    String pesanSukses = (String) request.getAttribute("pesanSukses");
    String pesanError = (String) request.getAttribute("pesanError");
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Layanan &amp; Booking — PawCare</title>
    <link rel="stylesheet" href="<%= ctx %>/css/pawcare.css?v=20261209c">
</head>
<body>
<div class="app-shell">
    <jsp:include page="navbar.jsp">
        <jsp:param name="menu" value="booking" />
    </jsp:include>

    <div class="main-area">
        <header class="page-header">
            <div>
                <div class="breadcrumb">Operasional / <%= isGroomer ? "Jadwal Grooming" : (isDokter ? "Jadwal Klinik" : "Layanan & Booking") %></div>
                <h1 class="page-title"><%= isGroomer ? "Jadwal Grooming" : (isDokter ? "Jadwal Klinik Dokter" : "Layanan & Jadwal Booking") %></h1>
                <p class="page-subtitle">
                    <%= isGroomer ? "Menampilkan khusus jadwal layanan Grooming." : (isDokter ? "Menampilkan khusus jadwal layanan Konsultasi dan Vaksinasi." : "Status Grooming & Klinik dikelola langsung oleh petugas terkait. Admin hanya dapat mengedit layanan Penitipan.") %>
                </p>
            </div>
            <% if (!readOnlyBookingForm) { %>
                <div class="shortcut-bar">
                    <a href="<%= ctx %>/etalase" class="shortcut-pill"><span class="shortcut-dot"></span>Etalase Produk</a>
                    <a href="<%= ctx %>/pembayaran" class="shortcut-pill"><span class="shortcut-dot"></span>Transaksi &amp; Pembayaran</a>
                </div>
            <% } %>
        </header>

        <main class="page-body">
            <% if (pesanSukses != null) { %>
                <div class="alert alert-success"><%= SecurityUtil.escapeHtml(pesanSukses) %></div>
            <% } %>
            <% if (pesanError != null) { %>
                <div class="alert alert-error"><%= SecurityUtil.escapeHtml(pesanError) %></div>
            <% } %>

            <div class="<%= readOnlyBookingForm ? "" : "grid-sidebar-form" %>">
                <% if (!readOnlyBookingForm) { %>
                <section class="panel">
                    <div class="panel-header">
                        <h2 class="panel-title">Buat Booking Baru</h2>
                    </div>
                    <form method="post" action="<%= ctx %>/booking" class="panel-pad">
                        <input type="hidden" name="aksi" value="tambah">

                        <%
                            Map<String, String> daftarPemilikUnik = new LinkedHashMap<>();
                            if (daftarHewan != null) {
                                for (Map<String, String> h : daftarHewan) {
                                    String idP = h.get("id_pemilik");
                                    String nmP = h.get("nama_pemilik");
                                    if (idP != null && !daftarPemilikUnik.containsKey(idP)) {
                                        daftarPemilikUnik.put(idP, nmP != null ? nmP : idP);
                                    }
                                }
                            }
                        %>
                        <div class="form-group">
                            <label class="form-label" for="id_pemilik">Pemilik</label>
                            <select class="form-control" id="id_pemilik" required>
                                <% for (Map.Entry<String, String> pm : daftarPemilikUnik.entrySet()) { %>
                                    <option value="<%= SecurityUtil.escapeHtml(pm.getKey()) %>">
                                        <%= SecurityUtil.escapeHtml(pm.getKey()) %> &mdash; <%= SecurityUtil.escapeHtml(pm.getValue()) %>
                                    </option>
                                <% } %>
                            </select>
                        </div>

                        <div class="form-group">
                            <label class="form-label" for="id_hewan">Hewan</label>
                            <select class="form-control" id="id_hewan" name="id_hewan" required>
                                <% if (daftarHewan != null) {
                                    for (Map<String, String> h : daftarHewan) { %>
                                    <option value="<%= SecurityUtil.escapeHtml(h.get("id_hewan")) %>" data-pemilik="<%= SecurityUtil.escapeHtml(h.get("id_pemilik")) %>">
                                        <%= SecurityUtil.escapeHtml(h.get("id_hewan")) %> &mdash; <%= SecurityUtil.escapeHtml(h.get("nama_hewan")) %> (<%= SecurityUtil.escapeHtml(h.get("jenis_hewan")) %>)
                                    </option>
                                <%  }
                                } %>
                            </select>
                        </div>

                        <div class="form-group">
                            <label class="form-label" for="id_layanan">Layanan</label>
                            <select class="form-control" id="id_layanan" name="id_layanan" required>
                                <% if (daftarLayanan != null) {
                                    for (Map<String, String> l : daftarLayanan) { %>
                                    <option value="<%= SecurityUtil.escapeHtml(l.get("id_layanan")) %>" data-kategori="<%= SecurityUtil.escapeHtml(l.get("kategori_layanan")) %>">
                                        <%= SecurityUtil.escapeHtml(l.get("id_layanan")) %> &mdash; <%= SecurityUtil.escapeHtml(l.get("nama_layanan")) %> [<%= SecurityUtil.escapeHtml(l.get("kategori_layanan")) %>]
                                    </option>
                                <%  }
                                } %>
                            </select>
                        </div>

                        <div class="form-row">
                            <div class="form-group">
                                <label class="form-label" for="tanggal_booking">Tanggal</label>
                                <input class="form-control" type="date" id="tanggal_booking" name="tanggal_booking" value="<%= LocalDate.now() %>" required>
                            </div>
                            <div class="form-group">
                                <label class="form-label" for="jam_booking">Jam</label>
                                <input class="form-control" type="time" id="jam_booking" name="jam_booking" value="09:00" required>
                            </div>
                        </div>

                        <div class="form-row">
                            <div class="form-group">
                                <label class="form-label" for="jumlah">Jumlah Sesi / Hari</label>
                                <input class="form-control" type="number" id="jumlah" name="jumlah" min="1" value="1" required>
                            </div>
                            <div class="form-group">
                                <label class="form-label" for="petugas">Petugas</label>
                                <select class="form-control" id="petugas" name="petugas" required>
                                    <% if (daftarPetugas != null && !daftarPetugas.isEmpty()) {
                                        for (Map<String, String> pt : daftarPetugas) { %>
                                        <option value="<%= SecurityUtil.escapeHtml(pt.get("value")) %>" data-peran="<%= SecurityUtil.escapeHtml(pt.get("peran")) %>">
                                            <%= SecurityUtil.escapeHtml(pt.get("nama")) %> (<%= SecurityUtil.escapeHtml(pt.get("peran")) %> &middot; <%= SecurityUtil.escapeHtml(pt.get("info")) %>)
                                        </option>
                                    <%  }
                                    } else { %>
                                        <option value="Rani (Groomer)" data-peran="Groomer">Rani (Groomer)</option>
                                        <option value="drh. Budi Santoso (Dokter Hewan)" data-peran="Dokter Hewan">drh. Budi Santoso (Dokter Hewan)</option>
                                        <option value="Staf Penitipan (Admin)" data-peran="Admin">Staf Penitipan (Admin)</option>
                                    <% } %>
                                </select>
                            </div>
                        </div>

                        <div class="form-group">
                            <label class="form-label" for="catatan">Catatan Khusus (Opsional)</label>
                            <textarea class="form-control" id="catatan" name="catatan" rows="2" placeholder="Misal: bulu sensitif / bawa pakan sendiri"></textarea>
                        </div>

                        <button type="submit" class="btn btn-primary btn-block">Simpan Booking</button>
                    </form>
                </section>
                <% } %>

                <section class="panel">
                    <div class="panel-header">
                        <h2 class="panel-title">Daftar Jadwal Booking</h2>
                        <form method="get" action="<%= ctx %>/booking" style="display:flex;gap:8px;align-items:center;margin:0;flex-wrap:wrap;">
                            <input class="form-control" type="date" name="tanggal" style="width:auto;" value="<%= filterTanggal != null ? SecurityUtil.escapeHtml(filterTanggal) : "" %>">
                            <button type="submit" class="btn btn-sm">Filter</button>
                            <a href="<%= ctx %>/booking" style="font-size:12px;">Reset</a>
                        </form>
                    </div>
                    <div class="table-wrap">
                        <table class="data-table">
                            <thead>
                                <tr>
                                    <th>ID Booking</th>
                                    <th>Jadwal</th>
                                    <th>Hewan &amp; Pemilik</th>
                                    <th>Layanan &amp; Catatan</th>
                                    <th>Status</th>
                                    <th>Aksi</th>
                                </tr>
                            </thead>
                            <tbody>
                            <% if (daftarBooking == null || daftarBooking.isEmpty()) { %>
                                <tr><td colspan="6" class="empty-state">Belum ada data booking pada filter ini.</td></tr>
                            <% } else {
                                for (Map<String, String> b : daftarBooking) {
                                    String st = b.get("status_oop");
                                    String kategori = b.get("kategori_layanan") != null ? b.get("kategori_layanan") : "";
                                    boolean isPenitipan = "Penitipan".equalsIgnoreCase(kategori);
                                    boolean isGroomingSvc = "Grooming".equalsIgnoreCase(kategori);
                                    String stLabel = "DIJADWALKAN".equals(st) ? "Menunggu" : ("BERLANGSUNG".equals(st) ? "Sedang Dikerjakan" : ("SELESAI".equals(st) ? "Selesai" : "Dibatalkan"));
                                    String bCls = "SELESAI".equals(st) ? "badge-success" : ("BERLANGSUNG".equals(st) ? "badge-warning" : ("DIBATALKAN".equals(st) ? "badge-error" : "badge-info"));
                                    String jam = b.get("jam_booking") != null && b.get("jam_booking").length() >= 5 ? b.get("jam_booking").substring(0, 5) : b.get("jam_booking");
                                    String rawCat = b.get("catatan") != null ? b.get("catatan") : "-";
                                    String[] catParts = rawCat.split("\\|");

                                    int estDays = 1;
                                    for (String p : catParts) {
                                        String trimmed = p.trim();
                                        if (trimmed.startsWith("Jumlah:")) {
                                            String d = trimmed.replaceAll("[^0-9]", "");
                                            if (!d.isEmpty()) estDays = Integer.parseInt(d);
                                        }
                                    }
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
                                        <div style="font-size:12px;color:var(--text-secondary);">Pemilik: <%= SecurityUtil.escapeHtml(b.get("nama_pemilik")) %></div>
                                    </td>
                                    <td>
                                        <div style="font-weight:600;"><%= SecurityUtil.escapeHtml(b.get("nama_layanan")) %> <span class="badge badge-neutral" style="margin-left:4px;"><%= SecurityUtil.escapeHtml(kategori) %></span></div>
                                        <div style="font-size:12px;color:var(--text-secondary);margin-top:4px;line-height:1.45;">
                                            <% for (String part : catParts) { if (!part.trim().isEmpty()) { %>
                                                <div>&bull; <%= SecurityUtil.escapeHtml(part.trim()) %></div>
                                            <% } } %>
                                        </div>
                                    </td>
                                    <td><span class="badge <%= bCls %>"><%= stLabel %></span></td>
                                    <td style="white-space:nowrap;">
                                        <% if (readOnlyBookingForm) { %>
                                            <%-- Groomer & Dokter mengelola status pekerjaan lapangan mereka --%>
                                            <% if ("DIJADWALKAN".equals(st)) { %>
                                                <form method="post" action="<%= ctx %>/booking" style="display:inline;">
                                                    <input type="hidden" name="aksi" value="ubahStatus">
                                                    <input type="hidden" name="id_booking" value="<%= SecurityUtil.escapeHtml(b.get("id_booking")) %>">
                                                    <input type="hidden" name="status_baru" value="BERLANGSUNG">
                                                    <button type="submit" class="btn btn-sm btn-primary">Mulai Kerjakan</button>
                                                </form>
                                            <% } else if ("BERLANGSUNG".equals(st)) { %>
                                                <form method="post" action="<%= ctx %>/booking" style="display:inline;">
                                                    <input type="hidden" name="aksi" value="ubahStatus">
                                                    <input type="hidden" name="id_booking" value="<%= SecurityUtil.escapeHtml(b.get("id_booking")) %>">
                                                    <input type="hidden" name="status_baru" value="SELESAI">
                                                    <button type="submit" class="btn btn-sm btn-secondary">Tandai Selesai</button>
                                                </form>
                                            <% } else { %>
                                                <span style="font-size:12px;color:var(--text-secondary);"><%= stLabel %></span>
                                            <% } %>
                                        <% } else if (isAdmin && isPenitipan) { %>
                                            <%-- Syarat khusus: Admin HANYA boleh edit jika layanannya Penitipan --%>
                                            <button type="button" class="btn btn-sm"
                                                    onclick="openPenitipanModal('<%= SecurityUtil.escapeHtml(b.get("id_booking")) %>','<%= SecurityUtil.escapeHtml(b.get("nama_hewan")) %>','<%= SecurityUtil.escapeHtml(b.get("tanggal_booking")) %>','<%= SecurityUtil.escapeHtml(jam) %>',<%= estDays %>,'<%= SecurityUtil.escapeHtml(st) %>')">
                                                Edit Penitipan
                                            </button>
                                        <% } else { %>
                                            <span style="font-size:12px;color:var(--text-secondary);">
                                                <%= isGroomingSvc ? "Dikelola Groomer" : (isPenitipan ? "Dikelola Admin" : "Dikelola Dokter") %>
                                            </span>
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

<% if (isAdmin) { %>
<!-- Modal Edit Penitipan (Khusus Admin untuk kategori Penitipan) -->
<div class="modal-backdrop" id="penitipanModal" onclick="if(event.target===this) closePenitipanModal()">
    <div class="modal-box">
        <h3 style="font-size:16px;margin-bottom:4px;">Edit Layanan Penitipan</h3>
        <p id="pm-subtitle" style="font-size:12.5px;color:var(--text-secondary);margin-bottom:16px;"></p>
        <form method="post" action="<%= ctx %>/booking">
            <input type="hidden" name="aksi" value="editPenitipan">
            <input type="hidden" name="id_booking" id="pm-id">

            <div class="form-row">
                <div class="form-group">
                    <label class="form-label" for="pm-tgl">Tanggal Check-In</label>
                    <input class="form-control" type="date" name="tanggal_booking" id="pm-tgl" required>
                </div>
                <div class="form-group">
                    <label class="form-label" for="pm-jam">Jam</label>
                    <input class="form-control" type="time" name="jam_booking" id="pm-jam" required>
                </div>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label class="form-label" for="pm-hari">Durasi (Hari)</label>
                    <input class="form-control tnum" type="number" min="1" name="jumlah_hari" id="pm-hari" required>
                </div>
                <div class="form-group">
                    <label class="form-label" for="pm-status">Status Penitipan</label>
                    <select class="form-control" name="status_baru" id="pm-status" required>
                        <option value="DIJADWALKAN">Menunggu Check-In</option>
                        <option value="BERLANGSUNG">Sedang Dititipkan</option>
                        <option value="SELESAI">Selesai (Check-Out)</option>
                        <option value="DIBATALKAN">Dibatalkan</option>
                    </select>
                </div>
            </div>

            <div class="form-group">
                <label class="form-label" for="pm-catatan">Catatan Penitipan</label>
                <input class="form-control" type="text" name="catatan_penitipan" id="pm-catatan" placeholder="Misal: kandang VIP / pakan khusus">
            </div>

            <div style="display:flex;gap:8px;justify-content:flex-end;margin-top:6px;">
                <button type="button" class="btn" onclick="closePenitipanModal()">Batal</button>
                <button type="submit" class="btn btn-primary">Simpan Perubahan</button>
            </div>
        </form>
    </div>
</div>
<script>
    function openPenitipanModal(id, namaHewan, tgl, jam, hari, st) {
        document.getElementById('pm-id').value = id;
        document.getElementById('pm-subtitle').textContent = id + ' — Hewan: ' + namaHewan;
        document.getElementById('pm-tgl').value = tgl;
        document.getElementById('pm-jam').value = jam;
        document.getElementById('pm-hari').value = hari;
        document.getElementById('pm-status').value = st;
        document.getElementById('pm-catatan').value = '';
        document.getElementById('penitipanModal').classList.add('open');
    }
    function closePenitipanModal() {
        document.getElementById('penitipanModal').classList.remove('open');
    }
</script>
<% } %>

<script>
    function filterHewanByPemilik() {
        var pemilikSel = document.getElementById('id_pemilik');
        var hewanSel = document.getElementById('id_hewan');
        if (!pemilikSel || !hewanSel) return;
        var selectedPemilik = pemilikSel.value;
        var firstVisible = -1;
        for (var i = 0; i < hewanSel.options.length; i++) {
            var opt = hewanSel.options[i];
            var cocok = (opt.getAttribute('data-pemilik') === selectedPemilik);
            opt.hidden = !cocok;
            opt.disabled = !cocok;
            if (cocok && firstVisible === -1) firstVisible = i;
        }
        if (firstVisible !== -1) hewanSel.selectedIndex = firstVisible;
    }

    function filterPetugasByLayanan() {
        var layananSel = document.getElementById('id_layanan');
        var petugasSel = document.getElementById('petugas');
        if (!layananSel || !petugasSel) return;
        var optLayanan = layananSel.options[layananSel.selectedIndex];
        var kategori = optLayanan ? (optLayanan.getAttribute('data-kategori') || '').toLowerCase() : '';
        var firstVisible = -1;
        var preferredIdx = -1;
        for (var i = 0; i < petugasSel.options.length; i++) {
            var opt = petugasSel.options[i];
            var peran = (opt.getAttribute('data-peran') || opt.textContent || '').toLowerCase();
            var cocok = false;
            if (kategori === 'grooming') {
                cocok = peran.indexOf('groomer') !== -1;
            } else if (kategori === 'konsultasi' || kategori === 'vaksinasi') {
                cocok = peran.indexOf('dokter') !== -1;
            } else if (kategori === 'penitipan') {
                cocok = (peran.indexOf('admin') !== -1 || peran.indexOf('dokter') !== -1);
                if (peran.indexOf('admin') !== -1 && preferredIdx === -1) preferredIdx = i;
            } else {
                cocok = true;
            }
            opt.hidden = !cocok;
            opt.disabled = !cocok;
            if (cocok && firstVisible === -1) firstVisible = i;
        }
        if (preferredIdx !== -1) {
            petugasSel.selectedIndex = preferredIdx;
        } else if (firstVisible !== -1) {
            petugasSel.selectedIndex = firstVisible;
        }
    }

    var elPemilik = document.getElementById('id_pemilik');
    if (elPemilik) {
        elPemilik.addEventListener('change', filterHewanByPemilik);
        filterHewanByPemilik();
    }
    var elLayanan = document.getElementById('id_layanan');
    if (elLayanan) {
        elLayanan.addEventListener('change', filterPetugasByLayanan);
        filterPetugasByLayanan();
    }
</script>
</body>
</html>