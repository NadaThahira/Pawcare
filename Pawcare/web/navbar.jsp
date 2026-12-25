<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.pawcare.auth.AuthServlet"%>
<%@page import="com.pawcare.auth.Role"%>
<%@page import="com.pawcare.auth.User"%>
<%@page import="com.pawcare.config.SecurityUtil"%>
<%
    String activeMenu = request.getParameter("menu");
    if (activeMenu == null) activeMenu = "";
    String ctx = request.getContextPath();
    User currentUser = (session != null && session.getAttribute(AuthServlet.SESSION_USER) instanceof User)
            ? (User) session.getAttribute(AuthServlet.SESSION_USER)
            : null;
    Role role = currentUser != null ? currentUser.getRole() : null;
%>
<div class="mobile-topbar">
    <span style="font-family:var(--font-display);font-weight:700;font-size:15px;">PawCare</span>
    <button type="button" class="menu-toggle" onclick="togglePawSidebar()">Menu</button>
</div>
<div class="sidebar-backdrop" id="paw-backdrop" onclick="togglePawSidebar()"></div>

<aside class="sidebar" id="paw-sidebar">
    <div>
        <div class="sidebar-brand">
            <a class="sidebar-brand-name" href="<%= ctx %>/dashboard" style="text-decoration:none;">PawCare</a>
            <span class="sidebar-brand-sub">Pet Care Management System</span>
            <% if (role != null) { %>
                <span class="sidebar-role-tag"><%= role.getLabel() %></span>
            <% } %>
        </div>

        <nav class="sidebar-nav">
            <div class="nav-section-label">Utama</div>
            <a href="<%= ctx %>/dashboard" class="sidebar-link <%= "dashboard".equals(activeMenu) ? "active" : "" %>">
                <span>Dashboard <%= role != null ? role.getLabel() : "" %></span>
            </a>

            <% if (role == Role.ADMIN) { %>
                <div class="nav-section-label">Operasional</div>
                <a href="<%= ctx %>/panelHewan.jsp" class="sidebar-link <%= "hewan".equals(activeMenu) ? "active" : "" %>">
                    <span>Pelanggan &amp; Hewan</span>
                </a>
                <a href="<%= ctx %>/booking" class="sidebar-link <%= "booking".equals(activeMenu) ? "active" : "" %>">
                    <span>Layanan &amp; Booking</span>
                </a>
                <a href="<%= ctx %>/etalase" class="sidebar-link <%= "etalase".equals(activeMenu) ? "active" : "" %>">
                    <span>Etalase &amp; Kasir Produk</span>
                </a>
                <a href="<%= ctx %>/grooming" class="sidebar-link <%= "grooming".equals(activeMenu) ? "active" : "" %>">
                    <span>Antrean Groomer</span>
                </a>
                <a href="<%= ctx %>/dokter" class="sidebar-link <%= "antrean_dokter".equals(activeMenu) ? "active" : "" %>">
                    <span>Antrean Dokter</span>
                </a>
                <a href="<%= ctx %>/rekam" class="sidebar-link <%= "rekam".equals(activeMenu) ? "active" : "" %>">
                    <span>Rekam Kesehatan</span>
                </a>

                <div class="nav-section-label">Keuangan &amp; Sistem</div>
                <a href="<%= ctx %>/pembayaran" class="sidebar-link <%= "pembayaran".equals(activeMenu) ? "active" : "" %>">
                    <span>Transaksi &amp; Pembayaran</span>
                </a>
                <a href="<%= ctx %>/LaporanServlet" class="sidebar-link <%= "laporan".equals(activeMenu) ? "active" : "" %>">
                    <span>Laporan Bisnis</span>
                </a>
                <a href="<%= ctx %>/users" class="sidebar-link <%= "users".equals(activeMenu) ? "active" : "" %>">
                    <span>Manajemen Pengguna</span>
                </a>
            <% } else if (role == Role.KASIR) { %>
                <div class="nav-section-label">Operasional Kasir</div>
                <a href="<%= ctx %>/etalase" class="sidebar-link <%= "etalase".equals(activeMenu) ? "active" : "" %>">
                    <span>Etalase &amp; Kasir Produk</span>
                </a>
                <a href="<%= ctx %>/pembayaran" class="sidebar-link <%= "pembayaran".equals(activeMenu) ? "active" : "" %>">
                    <span>Transaksi &amp; Pembayaran</span>
                </a>
                <a href="<%= ctx %>/booking" class="sidebar-link <%= "booking".equals(activeMenu) ? "active" : "" %>">
                    <span>Booking Layanan</span>
                </a>
                <a href="<%= ctx %>/panelHewan.jsp" class="sidebar-link <%= "hewan".equals(activeMenu) ? "active" : "" %>">
                    <span>Pelanggan &amp; Hewan</span>
                </a>
            <% } else if (role == Role.GROOMER) { %>
                <div class="nav-section-label">Pekerjaan Grooming</div>
                <a href="<%= ctx %>/grooming" class="sidebar-link <%= "grooming".equals(activeMenu) ? "active" : "" %>">
                    <span>Antrean Grooming</span>
                </a>
            <% } else if (role == Role.DOKTER) { %>
                <div class="nav-section-label">Klinik Dokter Hewan</div>
                <a href="<%= ctx %>/rekam" class="sidebar-link <%= "rekam".equals(activeMenu) ? "active" : "" %>">
                    <span>Rekam Kesehatan</span>
                </a>
            <% } %>
        </nav>
    </div>

    <div class="sidebar-footer">
        <% if (currentUser != null) { %>
            <div class="user-chip">
                <div class="user-avatar"><%= SecurityUtil.escapeHtml(currentUser.getInisial()) %></div>
                <div class="user-meta">
                    <div class="user-name"><%= SecurityUtil.escapeHtml(currentUser.getNama()) %></div>
                    <div class="user-email"><%= SecurityUtil.escapeHtml(currentUser.getEmail()) %></div>
                </div>
            </div>
            <a href="<%= ctx %>/logout" class="logout-btn">Keluar</a>
        <% } %>
    </div>
</aside>

<script>
    function togglePawSidebar() {
        document.getElementById('paw-sidebar').classList.toggle('open');
        document.getElementById('paw-backdrop').classList.toggle('open');
    }
</script>
