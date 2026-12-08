<%@page import="java.util.List"%>
<%@page import="com.pawcare.hewan.*"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    request.setCharacterEncoding("UTF-8");
    HewanService service = new HewanService();
    String pesan = null;
    String tipePesan = "success";

    String action = request.getParameter("action");
    if (action != null) {
        try {
            if ("tambahPemilik".equals(action)) {
                String id = service.buatIdPemilik();
                Pemilik p = new Pemilik(
                    id,
                    request.getParameter("nama"),
                    request.getParameter("noHp"),
                    request.getParameter("alamat")
                );
                service.daftarkanPemilik(p);
                pesan = "Pemilik berhasil didaftarkan dengan ID " + id;

            } else if ("ubahPemilik".equals(action)) {
                service.ubahDataPemilik(
                    request.getParameter("idPemilik"),
                    request.getParameter("nama"),
                    request.getParameter("noHp"),
                    request.getParameter("alamat")
                );
                pesan = "Data pemilik berhasil diperbarui.";

            } else if ("hapusPemilik".equals(action)) {
                service.hapusPemilik(request.getParameter("idPemilik"));
                pesan = "Data pemilik berhasil dihapus.";

            } else if ("tambahHewan".equals(action)) {
                String idHewan = service.buatIdHewan();
                String idPemilik = request.getParameter("idPemilik");
                String namaHewan = request.getParameter("namaHewan");
                String jenis = request.getParameter("jenis");
                int umur = Integer.parseInt(request.getParameter("umurBulan"));
                double berat = Double.parseDouble(request.getParameter("beratKg"));

                Hewan h;
                if ("Anjing".equalsIgnoreCase(jenis)) {
                    h = new Anjing(
                        idHewan, namaHewan, umur, berat, null,
                        request.getParameter("ukuran"),
                        request.getParameter("ras")
                    );
                } else {
                    boolean bulu = "on".equals(request.getParameter("berbuluPanjang"));
                    boolean steril = "on".equals(request.getParameter("sudahSteril"));
                    h = new Kucing(idHewan, namaHewan, umur, berat, null, bulu, steril);
                }
                service.tambahHewan(idPemilik, h);
                pesan = "Hewan berhasil ditambahkan dengan ID " + idHewan;

            } else if ("ubahHewan".equals(action)) {
                service.ubahDataHewan(
                    request.getParameter("idHewan"),
                    request.getParameter("namaHewan"),
                    Double.parseDouble(request.getParameter("beratKg"))
                );
                pesan = "Data hewan berhasil diperbarui.";

            } else if ("hapusHewan".equals(action)) {
                service.hapusHewan(request.getParameter("idHewan"));
                pesan = "Data hewan berhasil dihapus.";
            }
        } catch (Exception e) {
            pesan = "Error: " + e.getMessage();
            tipePesan = "error";
        }
    }

    String keyword = request.getParameter("q") != null ? request.getParameter("q") : "";
    List<Pemilik> daftarPemilik = service.cariPemilik(keyword);
    List<Hewan> daftarHewan = service.cariHewan(keyword);
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>PawCare - Modul A (Data Pemilik & Hewan)</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 24px; background: #fdf2f8; color: #1e293b; }
        h1, h2 { color: #9d174d; }
        .alert { padding: 12px; border-radius: 6px; margin-bottom: 16px; font-weight: bold; }
        .success { background: #dcfce7; color: #166534; border: 1px solid #86efac; }
        .error { background: #fee2e2; color: #991b1b; border: 1px solid #fca5a5; }
        .grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-bottom: 24px; }
        .card { background: #fff; padding: 18px; border-radius: 8px; box-shadow: 0 1px 4px rgba(0,0,0,0.08); }
        input, select, button { padding: 8px; margin: 4px 0 10px 0; width: 100%; box-sizing: border-box; border: 1px solid #cbd5e1; border-radius: 4px; }
        button { background: #ec4899; color: #fff; border: none; cursor: pointer; font-weight: bold; }
        button:hover { background: #db2777; }
        button.edit { background: #2563eb; width: auto; padding: 5px 10px; }
        button.danger { background: #dc2626; width: auto; padding: 5px 10px; }
        table { width: 100%; border-collapse: collapse; background: #fff; margin-bottom: 24px; }
        th, td { border: 1px solid #cbd5e1; padding: 8px 10px; text-align: left; }
        th { background: #fce7f3; color: #831843; }
    </style>
</head>
<body>
    <jsp:include page="navbar.jsp">
        <jsp:param name="menu" value="hewan" />
    </jsp:include>
    <h1>PawCare — Modul A: Data Pemilik & Hewan</h1>

    <% if (pesan != null) { %>
        <div class="alert <%= tipePesan %>"><%= pesan %></div>
    <% } %>

    <!-- Pencarian -->
    <form method="get" style="margin-bottom: 20px; display: flex; gap: 8px;">
        <input type="text" name="q" value="<%= keyword %>" placeholder="Cari nama pemilik, ID (P001/H001), no HP, atau nama hewan..." style="margin:0;">
        <button type="submit" style="width: 140px; margin:0;">Cari</button>
    </form>

    <!-- Form Tambah Pemilik & Tambah Hewan -->
    <div class="grid">
        <div class="card">
            <h2>Daftar Pemilik Baru</h2>
            <form method="post">
                <input type="hidden" name="action" value="tambahPemilik">
                <label>Nama Pemilik</label>
                <input type="text" name="nama" required>
                <label>No. HP (10–13 digit angka)</label>
                <input type="text" name="noHp" required>
                <label>Alamat</label>
                <input type="text" name="alamat">
                <button type="submit">Simpan Pemilik</button>
            </form>
        </div>

        <div class="card">
            <h2>Registrasi Hewan Baru</h2>
            <form method="post">
                <input type="hidden" name="action" value="tambahHewan">
                <label>Pemilik</label>
                <select name="idPemilik" required>
                    <% for (Pemilik p : daftarPemilik) { if (!"P000".equals(p.getId())) { %>
                        <option value="<%= p.getId() %>"><%= p.getId() %> - <%= p.getNama() %></option>
                    <% } } %>
                </select>
                <label>Nama Hewan</label>
                <input type="text" name="namaHewan" required>
                <label>Jenis Hewan</label>
                <select name="jenis">
                    <option value="Kucing">Kucing</option>
                    <option value="Anjing">Anjing</option>
                </select>
                <label>Umur (Bulan)</label>
                <input type="number" name="umurBulan" min="0" value="6" required>
                <label>Berat (Kg)</label>
                <input type="number" step="0.1" name="beratKg" min="0.1" value="3.5" required>
                <label>
                    Khusus Kucing:
                    <input type="checkbox" name="berbuluPanjang" style="width:auto;"> Berbulu Panjang |
                    <input type="checkbox" name="sudahSteril" style="width:auto;"> Sudah Steril
                </label><br>
                <label>Khusus Anjing — Ukuran & Ras</label>
                <select name="ukuran">
                    <option value="Kecil">Kecil</option>
                    <option value="Sedang">Sedang</option>
                    <option value="Besar">Besar</option>
                </select>
                <input type="text" name="ras" placeholder="Ras anjing (opsional)">
                <button type="submit">Simpan Hewan</button>
            </form>
        </div>
    </div>

    <!-- Tabel Pemilik -->
    <h2>Daftar Pemilik</h2>
    <table>
        <tr><th>ID</th><th>Nama</th><th>No. HP</th><th>Alamat</th><th>Aksi</th></tr>
        <% for (Pemilik p : daftarPemilik) { %>
        <tr>
            <td><%= p.getId() %></td>
            <% if (!"P000".equals(p.getId())) { %>
            <form method="post">
                <input type="hidden" name="idPemilik" value="<%= p.getId() %>">
                <td><input type="text" name="nama" value="<%= p.getNama() %>" style="margin:0;"></td>
                <td><input type="text" name="noHp" value="<%= p.getNoHp() %>" style="margin:0;"></td>
                <td><input type="text" name="alamat" value="<%= p.getAlamat() %>" style="margin:0;"></td>
                <td style="white-space:nowrap;">
                    <button type="submit" name="action" value="ubahPemilik" class="edit">Ubah</button>
                    <button type="submit" name="action" value="hapusPemilik" class="danger" onclick="return confirm('Hapus pemilik ini beserta hewannya?')">Hapus</button>
                </td>
            </form>
            <% } else { %>
            <td><%= p.getNama() %></td>
            <td><%= p.getNoHp() %></td>
            <td><%= p.getAlamat() %></td>
            <td><em>Default Sistem (Tidak dapat diubah/hapus)</em></td>
            <% } %>
        </tr>
        <% } %>
    </table>

    <!-- Tabel Hewan -->
    <h2>Daftar Hewan</h2>
    <table>
        <tr><th>ID</th><th>Nama Hewan</th><th>Jenis</th><th>Pemilik</th><th>Umur (Bln)</th><th>Berat (Kg)</th><th>Biaya Grooming Dasar</th><th>Catatan</th><th>Aksi</th></tr>
        <% for (Hewan h : daftarHewan) { %>
        <tr>
            <td><%= h.getId() %></td>
            <form method="post">
                <input type="hidden" name="idHewan" value="<%= h.getId() %>">
                <td><input type="text" name="namaHewan" value="<%= h.getNama() %>" style="margin:0;"></td>
                <td><%= h.getJenis() %></td>
                <td><%= h.getPemilik() != null ? h.getPemilik().getNama() : "-" %></td>
                <td><%= h.getUmurBulan() %></td>
                <td><input type="number" step="0.1" name="beratKg" value="<%= h.getBeratKg() %>" style="margin:0; width:80px;"></td>
                <td>Rp <%= String.format("%,.0f", h.hitungBiayaGroomingDasar()) %></td>
                <td><%= h.getCatatanKhusus() %></td>
                <td style="white-space:nowrap;">
                    <button type="submit" name="action" value="ubahHewan" class="edit">Ubah</button>
                    <button type="submit" name="action" value="hapusHewan" class="danger" onclick="return confirm('Hapus hewan ini?')">Hapus</button>
                </td>
            </form>
        </tr>
        <% } %>
    </table>
</body>
</html>