<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="java.time.LocalDate"%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>PawCare - Modul B: Layanan &amp; Booking</title>
    <style>
        * { box-sizing: border-box; font-family: 'Segoe UI', Tahoma, sans-serif; }
        body { margin: 0; background: #f4f7f6; color: #1f2937; padding: 24px; }
        .container { max-width: 1120px; margin: 0 auto; }
        header { background: #1e6f5c; color: #fff; padding: 20px 24px; border-radius: 12px; margin-bottom: 20px; }
        header h1 { margin: 0 0 6px; font-size: 22px; }
        header p { margin: 0; opacity: 0.9; font-size: 14px; }
        .grid { display: grid; grid-template-columns: 340px 1fr; gap: 20px; align-items: start; }
        @media (max-width: 860px) { .grid { grid-template-columns: 1fr; } }
        .card { background: #fff; border-radius: 12px; padding: 20px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
        .card h2 { margin: 0 0 14px; font-size: 17px; color: #1e6f5c; border-bottom: 1px solid #e5e7eb; padding-bottom: 8px; }
        label { display: block; font-size: 13px; font-weight: 600; margin: 10px 0 4px; color: #374151; }
        input, select, textarea { width: 100%; padding: 8px 10px; border: 1px solid #d1d5db; border-radius: 8px; font-size: 14px; }
        button { cursor: pointer; border: none; border-radius: 8px; padding: 10px 14px; font-weight: 600; font-size: 13px; }
        .btn-primary { background: #1e6f5c; color: #fff; width: 100%; margin-top: 14px; }
        .btn-primary:hover { background: #155747; }
        .btn-sm { padding: 5px 9px; font-size: 12px; margin: 2px; color: #fff; }
        .btn-start { background: #2563eb; }
        .btn-done { background: #16a34a; }
        .btn-cancel { background: #dc2626; }
        .btn-filter { background: #374151; color: #fff; width: auto; }
        .alert { padding: 12px 14px; border-radius: 8px; margin-bottom: 16px; font-size: 14px; }
        .alert-ok { background: #dcfce7; color: #166534; border: 1px solid #86efac; }
        .alert-err { background: #fee2e2; color: #991b1b; border: 1px solid #fca5a5; }
        table { width: 100%; border-collapse: collapse; font-size: 13px; }
        th, td { text-align: left; padding: 10px 8px; border-bottom: 1px solid #e5e7eb; vertical-align: top; }
        th { background: #f9fafb; color: #4b5563; font-weight: 600; }
        .badge { display: inline-block; padding: 3px 8px; border-radius: 999px; font-size: 11px; font-weight: 700; }
        .b-DIJADWALKAN { background: #dbeafe; color: #1d4ed8; }
        .b-BERLANGSUNG { background: #fef3c7; color: #b45309; }
        .b-SELESAI { background: #dcfce7; color: #15803d; }
        .b-DIBATALKAN { background: #fee2e2; color: #b91c1c; }
        .filter-bar { display: flex; gap: 8px; align-items: center; margin-bottom: 14px; flex-wrap: wrap; }
        .filter-bar input { width: auto; }
    </style>
</head>
<body>
<%
    if (request.getAttribute("daftarBooking") == null && request.getAttribute("pesanError") == null) {
        response.sendRedirect(request.getContextPath() + "/booking");
        return;
    }
    List<Map<String, String>> daftarHewan = (List<Map<String, String>>) request.getAttribute("daftarHewan");
    List<Map<String, String>> daftarLayanan = (List<Map<String, String>>) request.getAttribute("daftarLayanan");
    List<Map<String, String>> daftarBooking = (List<Map<String, String>>) request.getAttribute("daftarBooking");
    String filterTanggal = (String) request.getAttribute("filterTanggal");
    String pesanSukses = (String) request.getAttribute("pesanSukses");
    String pesanError = (String) request.getAttribute("pesanError");
%>
<div class="container">
    <jsp:include page="navbar.jsp">
        <jsp:param name="menu" value="booking" />
    </jsp:include>
    <header>
        <h1>PawCare &mdash; Modul B: Layanan &amp; Booking</h1>
        <p>Pengelolaan Booking Grooming &amp; Penitipan Hewan (Terhubung ke MySQL <code>pawcare_db</code>)</p>
    </header>

    <% if (pesanSukses != null) { %>
        <div class="alert alert-ok"><%= pesanSukses %></div>
    <% } %>
    <% if (pesanError != null) { %>
        <div class="alert alert-err"><%= pesanError %></div>
    <% } %>

    <div class="grid">
        <div class="card">
            <h2>Buat Booking Baru</h2>
            <form method="post" action="<%= request.getContextPath() %>/booking">
                <input type="hidden" name="aksi" value="tambah">

                <label for="id_hewan">Hewan &amp; Pemilik</label>
                <select id="id_hewan" name="id_hewan" required>
                    <% if (daftarHewan != null) {
                        for (Map<String, String> h : daftarHewan) { %>
                        <option value="<%= h.get("id_hewan") %>">
                            <%= h.get("id_hewan") %> - <%= h.get("nama_hewan") %> (<%= h.get("jenis_hewan") %> / <%= h.get("nama_pemilik") %>)
                        </option>
                    <%  }
                    } %>
                </select>

                <label for="id_layanan">Layanan</label>
                <select id="id_layanan" name="id_layanan" required>
                    <% if (daftarLayanan != null) {
                        for (Map<String, String> l : daftarLayanan) { %>
                        <option value="<%= l.get("id_layanan") %>">
                            <%= l.get("id_layanan") %> - <%= l.get("nama_layanan") %> [<%= l.get("kategori_layanan") %>]
                        </option>
                    <%  }
                    } %>
                </select>

                <label for="tanggal_booking">Tanggal Booking</label>
                <input type="date" id="tanggal_booking" name="tanggal_booking" value="<%= LocalDate.now() %>" required>

                <label for="jam_booking">Jam Booking</label>
                <input type="time" id="jam_booking" name="jam_booking" value="09:00" required>

                <label for="jumlah">Jumlah (Sesi Grooming / Hari Penitipan)</label>
                <input type="number" id="jumlah" name="jumlah" min="1" value="1" required>

                <label for="petugas">Petugas (Groomer / Dokter Hewan)</label>
                <select id="petugas" name="petugas">
                    <option value="Rani (Groomer)">Rani (Groomer - Khusus Grooming)</option>
                    <option value="drh. Budi Santoso (Dokter Hewan)">drh. Budi Santoso (Dokter Hewan - Khusus Penitipan)</option>
                </select>

                <label for="catatan">Catatan Tambahan (Opsional)</label>
                <textarea id="catatan" name="catatan" rows="2" placeholder="Misal: bulu sensitif / bawa pakan sendiri"></textarea>

                <button type="submit" class="btn-primary">Simpan Booking ke Database</button>
            </form>
        </div>

        <div class="card">
            <h2>Daftar Jadwal Booking</h2>
            <form method="get" action="<%= request.getContextPath() %>/booking" class="filter-bar">
                <input type="date" name="tanggal" value="<%= filterTanggal != null ? filterTanggal : "" %>">
                <button type="submit" class="btn-filter">Filter Tanggal</button>
                <a href="<%= request.getContextPath() %>/booking" style="font-size:13px; color:#1e6f5c; text-decoration:none;">Tampilkan Semua</a>
            </form>

            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Jadwal</th>
                        <th>Hewan / Pemilik</th>
                        <th>Layanan &amp; Detail</th>
                        <th>Status</th>
                        <th>Aksi</th>
                    </tr>
                </thead>
                <tbody>
                <% if (daftarBooking == null || daftarBooking.isEmpty()) { %>
                    <tr><td colspan="6" style="text-align:center; color:#6b7280; padding:24px;">Belum ada data booking. Silakan buat booking baru di formulir sebelah kiri.</td></tr>
                <% } else {
                    for (Map<String, String> b : daftarBooking) {
                        String st = b.get("status_oop");
                %>
                    <tr>
                        <td><strong><%= b.get("id_booking") %></strong></td>
                        <td><%= b.get("tanggal_booking") %><br><small><%= b.get("jam_booking") %></small></td>
                        <td><strong><%= b.get("nama_hewan") %></strong> (<%= b.get("jenis_hewan") %>)<br><small><%= b.get("nama_pemilik") %></small></td>
                        <td><strong><%= b.get("nama_layanan") %></strong><br><small style="color:#4b5563;"><%= b.get("catatan") %></small></td>
                        <td><span class="badge b-<%= st %>"><%= st %></span></td>
                        <td>
                            <% if ("DIJADWALKAN".equals(st)) { %>
                                <form method="post" action="<%= request.getContextPath() %>/booking" style="display:inline;">
                                    <input type="hidden" name="aksi" value="ubahStatus">
                                    <input type="hidden" name="id_booking" value="<%= b.get("id_booking") %>">
                                    <input type="hidden" name="status_baru" value="BERLANGSUNG">
                                    <button type="submit" class="btn-sm btn-start">Mulai</button>
                                </form>
                                <form method="post" action="<%= request.getContextPath() %>/booking" style="display:inline;">
                                    <input type="hidden" name="aksi" value="ubahStatus">
                                    <input type="hidden" name="id_booking" value="<%= b.get("id_booking") %>">
                                    <input type="hidden" name="status_baru" value="DIBATALKAN">
                                    <button type="submit" class="btn-sm btn-cancel">Batal</button>
                                </form>
                            <% } else if ("BERLANGSUNG".equals(st)) { %>
                                <form method="post" action="<%= request.getContextPath() %>/booking" style="display:inline;">
                                    <input type="hidden" name="aksi" value="ubahStatus">
                                    <input type="hidden" name="id_booking" value="<%= b.get("id_booking") %>">
                                    <input type="hidden" name="status_baru" value="SELESAI">
                                    <button type="submit" class="btn-sm btn-done">Selesai</button>
                                </form>
                            <% } else { %>
                                <small style="color:#6b7280;">Selesai diproses</small>
                            <% } %>
                        </td>
                    </tr>
                <%  }
                } %>
                </tbody>
            </table>
        </div>
    </div>
</div>
</body>
</html>
