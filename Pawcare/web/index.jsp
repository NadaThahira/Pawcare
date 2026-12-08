<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>PawCare - Sistem Manajemen Pet Shop</title>
    <style>
        * { box-sizing: border-box; font-family: 'Segoe UI', Tahoma, sans-serif; }
        body { margin: 0; background: #f4f7f6; color: #1f2937; padding: 24px; }
        .container { max-width: 1120px; margin: 0 auto; }
        .hero {
            background: linear-gradient(135deg, #1e6f5c, #289672);
            color: #fff;
            padding: 28px 32px;
            border-radius: 14px;
            margin-bottom: 24px;
            box-shadow: 0 4px 12px rgba(30, 111, 92, 0.18);
        }
        .hero h1 { margin: 0 0 8px; font-size: 26px; }
        .hero p { margin: 0; opacity: 0.92; font-size: 15px; line-height: 1.5; }
        .cards {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
            gap: 18px;
        }
        .card {
            background: #fff;
            border-radius: 12px;
            padding: 22px;
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
            display: flex;
            flex-direction: column;
            justify-content: space-between;
        }
        .card h2 { margin: 0 0 8px; font-size: 18px; color: #1e6f5c; }
        .card p { margin: 0 0 18px; font-size: 14px; color: #4b5563; line-height: 1.5; }
        .btn {
            display: inline-block;
            text-align: center;
            text-decoration: none;
            background: #1e6f5c;
            color: #fff;
            padding: 10px 16px;
            border-radius: 8px;
            font-weight: 600;
            font-size: 14px;
        }
        .btn:hover { background: #155747; }
    </style>
</head>
<body>
<div class="container">
    <jsp:include page="navbar.jsp">
        <jsp:param name="menu" value="beranda" />
    </jsp:include>

    <section class="hero">
        <h1>Selamat Datang di PawCare</h1>
        <p>Sistem Manajemen Pet Shop, Grooming, Penitipan Hewan, dan Laporan Transaksi terintegrasi dengan database <code>pawcare_db</code>.</p>
    </section>

    <div class="cards">
        <div class="card">
            <div>
                <h2>Modul A &mdash; Pemilik &amp; Hewan</h2>
                <p>Kelola pendaftaran pemilik, data kucing &amp; anjing, pencarian, ubah data, serta penghapusan data.</p>
            </div>
            <a class="btn" href="<%= request.getContextPath() %>/panelHewan.jsp">Buka Pemilik &amp; Hewan</a>
        </div>

        <div class="card">
            <div>
                <h2>Modul B &mdash; Layanan &amp; Booking</h2>
                <p>Buat jadwal booking grooming atau penitipan hewan, kelola status layanan, dan filter berdasarkan tanggal.</p>
            </div>
            <a class="btn" href="<%= request.getContextPath() %>/booking">Buka Layanan &amp; Booking</a>
        </div>

        <div class="card">
            <div>
                <h2>Modul E &mdash; Laporan Transaksi</h2>
                <p>Lihat rekap riwayat transaksi, invoice pembayaran, dan total pendapatan PawCare.</p>
            </div>
            <a class="btn" href="<%= request.getContextPath() %>/LaporanServlet">Buka Laporan Transaksi</a>
        </div>
    </div>
</div>
</body>
</html>
