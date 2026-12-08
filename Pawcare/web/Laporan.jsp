<%-- 
    Document   : Laporan
    Created on : 2 Dec 2026, 06.25.02
    Author     : Jie
--%>


<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Laporan Transaksi - PawCare</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background: #f4f7fb;
            margin: 0;
            padding: 30px;
        }

        .container {
            max-width: 1000px;
            margin: auto;
        }

        h1 {
            color: #17365d;
        }

        .card {
            background: white;
            padding: 25px;
            border-radius: 12px;
            margin-top: 20px;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 20px;
        }

        th, td {
            padding: 14px;
            border-bottom: 1px solid #ddd;
            text-align: left;
        }

        th {
            background: #eaf1fb;
            color: #17365d;
        }

        .empty {
            text-align: center;
            color: gray;
        }
    </style>
</head>

<body>
    <div class="container">
        <jsp:include page="navbar.jsp">
            <jsp:param name="menu" value="laporan" />
        </jsp:include>

        <h1>Laporan Transaksi PawCare</h1>
        <p>Rekap transaksi dan pendapatan PawCare.</p>

        <div class="card">
            <h2>Riwayat Transaksi</h2>

            <table>
                <thead>
                    <tr>
                        <th>ID Invoice</th>
                        <th>Deskripsi</th>
                        <th>Tanggal</th>
                        <th>Total</th>
                        <th>Status</th>
                    </tr>
                </thead>

                <tbody>
                    <tr>
                        <td colspan="5" class="empty">
                            Belum ada data transaksi.
                        </td>
                    </tr>
                </tbody>
            </table>
        </div>

    </div>
</body>
</html>
