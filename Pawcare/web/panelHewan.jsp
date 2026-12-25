<%@page import="java.util.List"%>
<%@page import="com.pawcare.hewan.*"%>
<%@page import="com.pawcare.config.SecurityUtil"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    request.setCharacterEncoding("UTF-8");
    String ctx = request.getContextPath();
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
                pesan = "Pemilik berhasil didaftarkan dengan ID " + id + " dan langsung tersedia di pilihan Registrasi Hewan.";

            } else if ("ubahPemilik".equals(action)) {
                String idUbah = request.getParameter("idPemilik");
                String noHpBaru = request.getParameter("noHp");
                String alamatBaru = request.getParameter("alamat");
                if ((noHpBaru == null || noHpBaru.isBlank()) || (alamatBaru == null || alamatBaru.isBlank())) {
                    for (Pemilik existing : service.cariPemilik("")) {
                        if (existing.getId().equals(idUbah)) {
                            if (noHpBaru == null || noHpBaru.isBlank()) noHpBaru = existing.getNoHp();
                            if (alamatBaru == null || alamatBaru.isBlank()) alamatBaru = existing.getAlamat();
                            break;
                        }
                    }
                }
                service.ubahDataPemilik(idUbah, request.getParameter("nama"), noHpBaru, alamatBaru);
                pesan = "Data pemilik " + idUbah + " berhasil diperbarui.";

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
                pesan = "Hewan berhasil ditambahkan dengan ID " + idHewan + ".";

            } else if ("ubahHewan".equals(action)) {
                service.ubahDataHewan(
                    request.getParameter("idHewan"),
                    request.getParameter("namaHewan"),
                    Double.parseDouble(request.getParameter("beratKg"))
                );
                pesan = "Data hewan berhasil diperbarui.";
            }
        } catch (Exception e) {
            pesan = e.getMessage();
            tipePesan = "error";
        }
    }

    String keyword = request.getParameter("q") != null ? request.getParameter("q") : "";
    List<Pemilik> semuaPemilik = new java.util.ArrayList<>();
    List<Pemilik> daftarPemilik = new java.util.ArrayList<>();
    List<Hewan> daftarHewan = new java.util.ArrayList<>();
    try {
        semuaPemilik = service.cariPemilik("");
        daftarPemilik = service.cariPemilik(keyword);
        daftarHewan = service.cariHewan(keyword);
    } catch (Exception e) {
        pesan = "Gagal terhubung ke database pawcare_db (pastikan MySQL di port 3306 sudah dijalankan): " + e.getMessage();
        tipePesan = "error";
    }
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Pelanggan &amp; Hewan — PawCare</title>
    <link rel="stylesheet" href="<%= ctx %>/css/pawcare.css?v=20261209c">
</head>
<body>
<div class="app-shell">
    <jsp:include page="navbar.jsp">
        <jsp:param name="menu" value="hewan" />
    </jsp:include>

    <div class="main-area">
        <header class="page-header">
            <div>
                <div class="breadcrumb">Operasional / Pelanggan &amp; Hewan</div>
                <h1 class="page-title">Pelanggan &amp; Hewan Peliharaan</h1>
                <p class="page-subtitle">Daftarkan pemilik beserta kucing atau anjing untuk dihubungkan ke booking layanan dan transaksi kasir.</p>
            </div>
            <div class="shortcut-bar">
                <a href="<%= ctx %>/etalase" class="shortcut-pill"><span class="shortcut-dot"></span>Etalase Produk</a>
                <a href="<%= ctx %>/booking" class="shortcut-pill"><span class="shortcut-dot"></span>Jadwalkan Booking</a>
            </div>
        </header>

        <main class="page-body">
            <% if (pesan != null) { %>
                <div class="alert <%= "error".equals(tipePesan) ? "alert-error" : "alert-success" %>">
                    <%= SecurityUtil.escapeHtml(pesan) %>
                </div>
            <% } %>

            <!-- Unified Search Utility Bar -->
            <section class="utility-bar">
                <form method="get" action="<%= ctx %>/panelHewan.jsp" style="display:flex;gap:8px;flex:1;min-width:240px;max-width:440px;margin:0;">
                    <div class="search-box" style="max-width:none;">
                        <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/>
                        </svg>
                        <input type="text" name="q" value="<%= SecurityUtil.escapeHtml(keyword) %>" placeholder="Cari nama pelanggan, hewan, kode, atau No. HP...">
                    </div>
                    <button type="submit" class="btn btn-sm">Cari</button>
                    <% if (!keyword.isEmpty()) { %>
                        <a href="<%= ctx %>/panelHewan.jsp" class="btn btn-sm">Reset</a>
                    <% } %>
                </form>
                <div class="pulse-strip">
                    <div class="pulse-item"><span class="pulse-label">Pelanggan:</span><span class="pulse-val"><%= daftarPemilik.size() %></span></div>
                    <span class="pulse-sep"></span>
                    <div class="pulse-item"><span class="pulse-label">Hewan:</span><span class="pulse-val"><%= daftarHewan.size() %></span></div>
                </div>
            </section>

            <!-- Registration Forms -->
            <div class="grid-2">
                <section class="panel">
                    <div class="panel-header"><h2 class="panel-title">Daftar Pemilik Baru</h2></div>
                    <form method="post" class="panel-pad">
                        <input type="hidden" name="action" value="tambahPemilik">
                        <div class="form-group">
                            <label class="form-label" for="nama">Nama Pemilik</label>
                            <input class="form-control" type="text" id="nama" name="nama" required placeholder="Nama lengkap pelanggan">
                        </div>
                        <div class="form-row">
                            <div class="form-group">
                                <label class="form-label" for="noHp">No. HP (10&ndash;13 digit)</label>
                                <input class="form-control" type="text" id="noHp" name="noHp" required placeholder="081234567890">
                            </div>
                            <div class="form-group">
                                <label class="form-label" for="alamat">Alamat</label>
                                <input class="form-control" type="text" id="alamat" name="alamat" placeholder="Alamat singkat">
                            </div>
                        </div>
                        <button type="submit" class="btn btn-primary">Simpan Pemilik</button>
                    </form>
                </section>

                <section class="panel">
                    <div class="panel-header"><h2 class="panel-title">Registrasi Hewan Baru</h2></div>
                    <form method="post" class="panel-pad">
                        <input type="hidden" name="action" value="tambahHewan">
                        <div class="form-row">
                            <div class="form-group">
                                <label class="form-label" for="idPemilik">Pemilik</label>
                                <select class="form-control" id="idPemilik" name="idPemilik" required>
                                    <% for (Pemilik p : semuaPemilik) { if (!"P000".equals(p.getId())) { %>
                                        <option value="<%= SecurityUtil.escapeHtml(p.getId()) %>">
                                            <%= SecurityUtil.escapeHtml(p.getId()) %> &mdash; <%= SecurityUtil.escapeHtml(p.getNama()) %>
                                        </option>
                                    <% } } %>
                                </select>
                            </div>
                            <div class="form-group">
                                <label class="form-label" for="namaHewan">Nama Hewan</label>
                                <input class="form-control" type="text" id="namaHewan" name="namaHewan" required placeholder="Contoh: Mochi">
                            </div>
                        </div>

                        <div class="form-row">
                            <div class="form-group">
                                <label class="form-label" for="jenis">Jenis</label>
                                <select class="form-control" id="jenis" name="jenis" onchange="toggleJenisHewan()">
                                    <option value="Kucing">Kucing</option>
                                    <option value="Anjing">Anjing</option>
                                </select>
                            </div>
                            <div class="form-group" style="display:grid;grid-template-columns:1fr 1fr;gap:8px;">
                                <div>
                                    <label class="form-label" for="umurBulan">Umur (Bln)</label>
                                    <input class="form-control" type="number" id="umurBulan" name="umurBulan" min="0" value="6" required>
                                </div>
                                <div>
                                    <label class="form-label" for="beratKg">Berat (Kg)</label>
                                    <input class="form-control" type="number" step="0.1" id="beratKg" name="beratKg" min="0.1" value="3.5" required>
                                </div>
                            </div>
                        </div>

                        <div id="opsi-kucing" class="form-group" style="display:flex;gap:18px;font-size:13px;">
                            <label style="display:flex;align-items:center;gap:6px;cursor:pointer;"><input type="checkbox" name="berbuluPanjang"> Berbulu panjang</label>
                            <label style="display:flex;align-items:center;gap:6px;cursor:pointer;"><input type="checkbox" name="sudahSteril"> Sudah steril</label>
                        </div>

                        <div id="opsi-anjing" class="form-row" style="display:none;">
                            <div class="form-group">
                                <label class="form-label" for="ukuran">Ukuran Anjing</label>
                                <select class="form-control" id="ukuran" name="ukuran">
                                    <option value="Kecil">Kecil</option>
                                    <option value="Sedang">Sedang</option>
                                    <option value="Besar">Besar</option>
                                </select>
                            </div>
                            <div class="form-group">
                                <label class="form-label" for="ras">Ras (Opsional)</label>
                                <input class="form-control" type="text" id="ras" name="ras" placeholder="Contoh: Golden Retriever">
                            </div>
                        </div>

                        <button type="submit" class="btn btn-secondary">Simpan Hewan</button>
                    </form>
                </section>
            </div>

            <!-- Read-Only Owners Table (No accidental inline edits, no delete) -->
            <section class="panel">
                <div class="panel-header">
                    <h2 class="panel-title">Daftar Pemilik</h2>
                    <span class="panel-meta"><%= daftarPemilik.size() %> pelanggan</span>
                </div>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Nama Pemilik</th>
                                <th>No. HP</th>
                                <th>Alamat</th>
                                <th>Aksi</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Pemilik p : daftarPemilik) { %>
                            <tr>
                                <td><span class="code-chip"><%= SecurityUtil.escapeHtml(p.getId()) %></span></td>
                                <td><strong><%= SecurityUtil.escapeHtml(p.getNama()) %></strong></td>
                                <td class="tnum"><%= SecurityUtil.escapeHtml(SecurityUtil.maskNoHp(p.getNoHp())) %></td>
                                <td><%= SecurityUtil.escapeHtml(SecurityUtil.maskAlamat(p.getAlamat())) %></td>
                                <td>
                                    <% if (!"P000".equals(p.getId())) { %>
                                        <button type="button" class="btn btn-sm"
                                                onclick="openEditOwner('<%= SecurityUtil.escapeHtml(p.getId()) %>','<%= SecurityUtil.escapeHtml(p.getNama()) %>')">
                                            Edit
                                        </button>
                                    <% } else { %>
                                        <span class="badge badge-neutral">Default</span>
                                    <% } %>
                                </td>
                            </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            </section>

            <!-- Read-Only Pets Table (No accidental inline edits, no delete) -->
            <section class="panel">
                <div class="panel-header">
                    <h2 class="panel-title">Daftar Hewan Peliharaan</h2>
                    <span class="panel-meta"><%= daftarHewan.size() %> hewan (Kucing &amp; Anjing)</span>
                </div>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Nama Hewan</th>
                                <th>Jenis</th>
                                <th>Pemilik</th>
                                <th>Umur</th>
                                <th>Berat</th>
                                <th>Grooming Dasar</th>
                                <th>Aksi</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (daftarHewan.isEmpty()) { %>
                                <tr><td colspan="8" class="empty-state">Belum ada data hewan ditemukan.</td></tr>
                            <% } else {
                                for (Hewan h : daftarHewan) { %>
                            <tr>
                                <td><span class="code-chip"><%= SecurityUtil.escapeHtml(h.getId()) %></span></td>
                                <td><strong><%= SecurityUtil.escapeHtml(h.getNama()) %></strong></td>
                                <td><span class="badge badge-neutral"><%= SecurityUtil.escapeHtml(h.getJenis()) %></span></td>
                                <td><%= h.getPemilik() != null ? SecurityUtil.escapeHtml(h.getPemilik().getNama()) : "-" %></td>
                                <td class="tnum"><%= h.getUmurBulan() %> bln</td>
                                <td class="tnum"><%= h.getBeratKg() %> kg</td>
                                <td class="tnum"><strong>Rp <%= String.format("%,.0f", h.hitungBiayaGroomingDasar()) %></strong></td>
                                <td>
                                    <button type="button" class="btn btn-sm"
                                            onclick="openEditPet('<%= SecurityUtil.escapeHtml(h.getId()) %>','<%= SecurityUtil.escapeHtml(h.getNama()) %>','<%= h.getBeratKg() %>')">
                                        Edit
                                    </button>
                                </td>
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

<!-- Safe Modal Edit Pemilik -->
<div class="modal-backdrop" id="editOwnerModal" onclick="if(event.target===this) closeModals()">
    <div class="modal-box">
        <h3 style="font-size:16px;margin-bottom:14px;">Edit Data Pemilik</h3>
        <form method="post" action="<%= ctx %>/panelHewan.jsp">
            <input type="hidden" name="action" value="ubahPemilik">
            <input type="hidden" name="idPemilik" id="eo-id">
            <div class="form-group">
                <label class="form-label">Nama Pemilik</label>
                <input class="form-control" type="text" name="nama" id="eo-nama" required>
            </div>
            <div class="form-group">
                <label class="form-label">No. HP Baru (kosongkan jika tidak diubah)</label>
                <input class="form-control" type="text" name="noHp" placeholder="10-13 digit angka">
            </div>
            <div class="form-group">
                <label class="form-label">Alamat Baru (kosongkan jika tidak diubah)</label>
                <input class="form-control" type="text" name="alamat" placeholder="Alamat baru">
            </div>
            <div style="display:flex;gap:8px;justify-content:flex-end;">
                <button type="button" class="btn" onclick="closeModals()">Batal</button>
                <button type="submit" class="btn btn-primary">Simpan Perubahan</button>
            </div>
        </form>
    </div>
</div>

<!-- Safe Modal Edit Hewan -->
<div class="modal-backdrop" id="editPetModal" onclick="if(event.target===this) closeModals()">
    <div class="modal-box">
        <h3 style="font-size:16px;margin-bottom:14px;">Edit Data Hewan</h3>
        <form method="post" action="<%= ctx %>/panelHewan.jsp">
            <input type="hidden" name="action" value="ubahHewan">
            <input type="hidden" name="idHewan" id="ep-id">
            <div class="form-group">
                <label class="form-label">Nama Hewan</label>
                <input class="form-control" type="text" name="namaHewan" id="ep-nama" required>
            </div>
            <div class="form-group">
                <label class="form-label">Berat (Kg)</label>
                <input class="form-control tnum" type="number" step="0.1" min="0.1" name="beratKg" id="ep-berat" required>
            </div>
            <div style="display:flex;gap:8px;justify-content:flex-end;">
                <button type="button" class="btn" onclick="closeModals()">Batal</button>
                <button type="submit" class="btn btn-primary">Simpan Perubahan</button>
            </div>
        </form>
    </div>
</div>

<script>
    function toggleJenisHewan() {
        var jenis = document.getElementById('jenis').value;
        document.getElementById('opsi-kucing').style.display = jenis === 'Kucing' ? 'flex' : 'none';
        document.getElementById('opsi-anjing').style.display = jenis === 'Anjing' ? 'grid' : 'none';
    }
    function openEditOwner(id, nama) {
        document.getElementById('eo-id').value = id;
        document.getElementById('eo-nama').value = nama;
        document.getElementById('editOwnerModal').classList.add('open');
    }
    function openEditPet(id, nama, berat) {
        document.getElementById('ep-id').value = id;
        document.getElementById('ep-nama').value = nama;
        document.getElementById('ep-berat').value = berat;
        document.getElementById('editPetModal').classList.add('open');
    }
    function closeModals() {
        document.getElementById('editOwnerModal').classList.remove('open');
        document.getElementById('editPetModal').classList.remove('open');
    }
</script>
</body>
</html>
