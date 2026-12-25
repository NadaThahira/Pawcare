<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.pawcare.config.SecurityUtil"%>
<%
    String ctx = request.getContextPath();
    String blockedPath = (String) request.getAttribute("blockedPath");
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Akses Ditolak - PawCare</title>
    <link rel="stylesheet" href="<%= ctx %>/css/pawcare.css?v=20261209c">
</head>
<body>
<div class="app-shell">
    <jsp:include page="navbar.jsp" />
    <div class="main-area">
        <main class="page-body" style="max-width:600px;margin:48px auto;">
            <div class="panel panel-pad">
                <span class="badge badge-error" style="margin-bottom:10px;">403 · Akses Terbatas</span>
                <h1 style="font-size:20px;margin-bottom:8px;">Anda tidak memiliki izin membuka halaman ini</h1>
                <p style="color:var(--text-secondary);margin-bottom:18px;">
                    Halaman <code><%= SecurityUtil.escapeHtml(blockedPath != null ? blockedPath : "-") %></code> hanya dapat diakses oleh role yang berwenang.
                </p>
                <a href="<%= ctx %>/dashboard" class="btn btn-primary">Kembali ke Dashboard Anda</a>
            </div>
        </main>
    </div>
</div>
</body>
</html>
