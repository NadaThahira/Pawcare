<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.pawcare.config.SecurityUtil"%>
<%
    String ctx = request.getContextPath();
    String pesanError = (String) request.getAttribute("pesanError");
    String pesanSukses = (String) request.getAttribute("pesanSukses");
    String lastEmail = (String) request.getAttribute("lastEmail");
    boolean openSignup = Boolean.TRUE.equals(request.getAttribute("openSignup"));
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Masuk — PawCare Management System</title>
    <link rel="stylesheet" href="<%= ctx %>/css/pawcare.css?v=20261209c">
    <style>
        .auth-layout { min-height: 100vh; display: grid; grid-template-columns: 46% 54%; }
        .auth-aside {
            position: relative;
            background: linear-gradient(180deg, #6B444D 0%, var(--sage-forest) 55%, #5E3B43 100%);
            overflow: hidden;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            padding: 40px 36px;
            text-align: center;
        }
        .auth-photo-wrap {
            width: 100%;
            max-width: 390px;
            position: relative;
            margin-bottom: -18px;
        }
        .auth-aside-photo {
            display: block;
            width: 100%;
            aspect-ratio: 3 / 4;
            object-fit: cover;
            object-position: center top;
            border-radius: 14px 14px 0 0;
            -webkit-mask-image: linear-gradient(to bottom, rgba(0, 0, 0, 1) 48%, rgba(0, 0, 0, 0.55) 76%, rgba(0, 0, 0, 0) 100%);
            mask-image: linear-gradient(to bottom, rgba(0, 0, 0, 1) 48%, rgba(0, 0, 0, 0.55) 76%, rgba(0, 0, 0, 0) 100%);
        }
        .auth-aside-caption {
            position: relative;
            z-index: 2;
            color: #F8F5F3;
            margin-top: 8px;
        }
        .auth-aside-brand {
            font-family: var(--font-display);
            font-size: 20px;
            font-weight: 700;
            letter-spacing: 0.12em;
            text-transform: uppercase;
            color: #FFFFFF;
        }
        .auth-aside-sub {
            font-size: 13px;
            color: rgba(248, 245, 243, 0.82);
            margin-top: 4px;
        }
        .auth-main {
            display: flex; align-items: center; justify-content: center;
            padding: 32px 20px; background: var(--bg-ivory);
        }
        .auth-card {
            width: 100%; max-width: 410px; background: var(--surface);
            border: 1px solid var(--border); border-radius: var(--radius); padding: 30px;
        }
        .auth-tabs {
            display: grid; grid-template-columns: 1fr 1fr; gap: 4px;
            background: var(--bg-ivory); padding: 4px; border-radius: var(--radius-sm);
            border: 1px solid var(--border); margin-bottom: 22px;
        }
        .auth-tab {
            border: none; background: transparent; padding: 8px; border-radius: 4px;
            font-family: var(--font-body); font-size: 13px; font-weight: 600;
            color: var(--text-secondary); cursor: pointer;
        }
        .auth-tab.active { background: var(--surface); color: var(--text-primary); }
        details.helper-box {
            margin-top: 18px; padding-top: 14px; border-top: 1px solid var(--border);
            font-size: 12px; color: var(--text-secondary);
        }
        details.helper-box summary { cursor: pointer; font-weight: 500; list-style: none; text-align: center; }
        .demo-row { display: flex; justify-content: space-between; align-items: center; padding: 4px 0; }
        .demo-fill { background: none; border: none; color: var(--sage-forest); font-weight: 600; font-size: 12px; cursor: pointer; }
        @media (max-width: 860px) {
            .auth-layout { grid-template-columns: 1fr; }
            .auth-aside { min-height: 240px; padding: 24px; }
        }
    </style>
</head>
<body>
<div class="auth-layout">
    <section class="auth-aside">
        <div class="auth-photo-wrap">
            <img class="auth-aside-photo" src="<%= ctx %>/assets/login-editorial.jpg" alt="PawCare Pet Care &amp; Grooming Studio">
        </div>
        <div class="auth-aside-caption">
            <div class="auth-aside-brand">PawCare</div>
            <div class="auth-aside-sub">Pet Care, Grooming &amp; Clinic Studio</div>
        </div>
    </section>

    <main class="auth-main">
        <div class="auth-card">
            <div class="auth-tabs">
                <button type="button" class="auth-tab <%= !openSignup ? "active" : "" %>" id="tab-signin" onclick="switchAuthTab('signin')">Masuk</button>
                <button type="button" class="auth-tab <%= openSignup ? "active" : "" %>" id="tab-signup" onclick="switchAuthTab('signup')">Daftar Akun</button>
            </div>

            <% if (pesanError != null) { %>
                <div class="alert alert-error" style="margin-bottom:16px;"><%= SecurityUtil.escapeHtml(pesanError) %></div>
            <% } %>
            <% if (pesanSukses != null) { %>
                <div class="alert alert-success" style="margin-bottom:16px;"><%= SecurityUtil.escapeHtml(pesanSukses) %></div>
            <% } %>

            <!-- SIGN IN PANEL -->
            <div id="panel-signin" style="display:<%= !openSignup ? "block" : "none" %>;">
                <form method="post" action="<%= ctx %>/login">
                    <div class="form-group">
                        <label class="form-label" for="email">Email</label>
                        <input class="form-control" type="email" id="email" name="email" required
                               value="<%= lastEmail != null ? SecurityUtil.escapeHtml(lastEmail) : "" %>"
                               placeholder="nama@pawcare.id">
                    </div>
                    <div class="form-group">
                        <label class="form-label" for="password">Password</label>
                        <input class="form-control" type="password" id="password" name="password" required placeholder="Masukkan password">
                    </div>
                    <div style="display:flex;align-items:center;justify-content:space-between;margin-bottom:18px;font-size:12px;">
                        <label style="display:flex;align-items:center;gap:6px;cursor:pointer;color:var(--text-secondary);">
                            <input type="checkbox" name="remember" checked> Ingat saya
                        </label>
                        <button type="button" onclick="toggleForgot()" style="background:none;border:none;color:var(--sage-forest);font-weight:600;font-size:12px;cursor:pointer;">
                            Lupa password?
                        </button>
                    </div>
                    <button type="submit" class="btn btn-primary btn-block">Masuk</button>
                </form>

                <form method="post" action="<%= ctx %>/forgot-password" id="forgotForm" style="display:none;margin-top:14px;padding-top:14px;border-top:1px solid var(--border);">
                    <div class="form-group">
                        <label class="form-label" for="reset_email">Reset Password</label>
                        <input class="form-control" type="email" id="reset_email" name="reset_email" required placeholder="Masukkan email terdaftar">
                    </div>
                    <button type="submit" class="btn btn-secondary btn-block btn-sm">Kirim Permintaan Reset</button>
                </form>

                <details class="helper-box">
                    <summary>Lihat akun staf default</summary>
                    <div style="margin-top:10px;">
                        <div class="demo-row"><span>Admin &middot; <code>admin@pawcare.id</code></span><button type="button" class="demo-fill" onclick="fillDemo('admin@pawcare.id','admin123')">Isi</button></div>
                        <div class="demo-row"><span>Kasir &middot; <code>kasir@pawcare.id</code></span><button type="button" class="demo-fill" onclick="fillDemo('kasir@pawcare.id','kasir123')">Isi</button></div>
                        <div class="demo-row"><span>Groomer &middot; <code>groomer@pawcare.id</code></span><button type="button" class="demo-fill" onclick="fillDemo('groomer@pawcare.id','groomer123')">Isi</button></div>
                        <div class="demo-row"><span>Dokter &middot; <code>dokter@pawcare.id</code></span><button type="button" class="demo-fill" onclick="fillDemo('dokter@pawcare.id','dokter123')">Isi</button></div>
                    </div>
                </details>
            </div>

            <!-- SIGN UP PANEL -->
            <div id="panel-signup" style="display:<%= openSignup ? "block" : "none" %>;">
                <form method="post" action="<%= ctx %>/register">
                    <div class="form-group">
                        <label class="form-label" for="reg_nama">Nama Lengkap</label>
                        <input class="form-control" type="text" id="reg_nama" name="reg_nama" required placeholder="Contoh: Nada Thahira">
                    </div>
                    <div class="form-group">
                        <label class="form-label" for="reg_email">Email</label>
                        <input class="form-control" type="email" id="reg_email" name="reg_email" required placeholder="nama@email.com">
                    </div>
                    <div class="form-group">
                        <label class="form-label" for="reg_role">Pilih Role</label>
                        <select class="form-control" id="reg_role" name="reg_role" required>
                            <option value="KASIR">Kasir (Etalase, Booking &amp; Pembayaran)</option>
                            <option value="GROOMER">Groomer (Antrean Grooming)</option>
                            <option value="DOKTER">Dokter Hewan (Klinik &amp; Rekam Kesehatan)</option>
                            <option value="ADMIN">Admin (Akses Penuh)</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label class="form-label" for="reg_password">Password</label>
                        <input class="form-control" type="password" id="reg_password" name="reg_password" minlength="6" required placeholder="Minimal 6 karakter">
                    </div>
                    <button type="submit" class="btn btn-primary btn-block">Daftar &amp; Masuk</button>
                </form>
            </div>
        </div>
    </main>
</div>

<script>
    function switchAuthTab(tab) {
        document.getElementById('tab-signin').classList.toggle('active', tab === 'signin');
        document.getElementById('tab-signup').classList.toggle('active', tab === 'signup');
        document.getElementById('panel-signin').style.display = tab === 'signin' ? 'block' : 'none';
        document.getElementById('panel-signup').style.display = tab === 'signup' ? 'block' : 'none';
    }
    function fillDemo(email, pass) {
        switchAuthTab('signin');
        document.getElementById('email').value = email;
        document.getElementById('password').value = pass;
    }
    function toggleForgot() {
        var el = document.getElementById('forgotForm');
        el.style.display = el.style.display === 'none' ? 'block' : 'none';
    }
</script>
</body>
</html>
