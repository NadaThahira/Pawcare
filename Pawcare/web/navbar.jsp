<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    String activeMenu = request.getParameter("menu");
    if (activeMenu == null) {
        activeMenu = "";
    }
    String ctx = request.getContextPath();
%>
<style>
    .paw-nav {
        background: #1e293b;
        color: #fff;
        border-radius: 12px;
        padding: 12px 18px;
        margin-bottom: 20px;
        display: flex;
        align-items: center;
        justify-content: space-between;
        flex-wrap: wrap;
        gap: 12px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
        font-family: 'Segoe UI', Tahoma, sans-serif;
    }
    .paw-nav-brand {
        font-size: 18px;
        font-weight: 700;
        color: #fff;
        text-decoration: none;
        display: flex;
        align-items: center;
        gap: 8px;
    }
    .paw-nav-links {
        display: flex;
        flex-wrap: wrap;
        gap: 8px;
    }
    .paw-nav-links a {
        color: #cbd5e1;
        text-decoration: none;
        padding: 8px 14px;
        border-radius: 8px;
        font-size: 14px;
        font-weight: 600;
        transition: background 0.15s, color 0.15s;
    }
    .paw-nav-links a:hover {
        background: #334155;
        color: #fff;
    }
    .paw-nav-links a.active {
        background: #1e6f5c;
        color: #fff;
    }
</style>
<nav class="paw-nav">
    <a class="paw-nav-brand" href="<%= ctx %>/index.jsp">PawCare</a>
    <div class="paw-nav-links">
        <a href="<%= ctx %>/index.jsp" class="<%= "beranda".equals(activeMenu) ? "active" : "" %>">Beranda</a>
        <a href="<%= ctx %>/panelHewan.jsp" class="<%= "hewan".equals(activeMenu) ? "active" : "" %>">Pemilik &amp; Hewan</a>
        <a href="<%= ctx %>/booking" class="<%= "booking".equals(activeMenu) ? "active" : "" %>">Layanan &amp; Booking</a>
        <a href="<%= ctx %>/LaporanServlet" class="<%= "laporan".equals(activeMenu) ? "active" : "" %>">Laporan Transaksi</a>
    </div>
</nav>
