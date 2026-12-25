package com.pawcare.hewan;

import com.pawcare.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

public class HewanService {

    private Connection getConn() throws SQLException {
        return DatabaseConnection.getConnection();
    }

    public String buatIdPemilik() throws SQLException {
        String sql = "SELECT id_pemilik FROM pemilik WHERE id_pemilik <> 'P000'";
        int maxNum = 0;
        try (Connection conn = getConn();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String digits = rs.getString("id_pemilik").replaceAll("[^0-9]", "");
                if (!digits.isEmpty()) {
                    int num = Integer.parseInt(digits);
                    if (num > maxNum) maxNum = num;
                }
            }
        }
        return String.format("PMK-%03d", maxNum + 1);
    }

    public String buatIdHewan() throws SQLException {
        String sql = "SELECT id_hewan FROM hewan";
        int maxNum = 0;
        try (Connection conn = getConn();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String digits = rs.getString("id_hewan").replaceAll("[^0-9]", "");
                if (!digits.isEmpty()) {
                    int num = Integer.parseInt(digits);
                    if (num > maxNum) maxNum = num;
                }
            }
        }
        return String.format("HWN-%03d", maxNum + 1);
    }

    public void daftarkanPemilik(Pemilik p) throws Exception {
        if (p.getNama() == null || p.getNama().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pemilik tidak boleh kosong.");
        }
        if (p.getNoHp() == null || !p.getNoHp().trim().matches("\\d{10,13}")) {
            throw new IllegalArgumentException("Nomor HP harus 10 sampai 13 digit angka.");
        }

        String idBaru = (p.getId() == null || p.getId().isEmpty()) ? buatIdPemilik() : p.getId();
        String sql = "INSERT INTO pemilik (id_pemilik, nama_pemilik, no_telepon, alamat, tanggal_daftar) VALUES (?, ?, ?, ?, CURDATE())";
        try (Connection conn = getConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idBaru);
            ps.setString(2, p.getNama().trim());
            ps.setString(3, p.getNoHp().trim());
            ps.setString(4, p.getAlamat());
            ps.executeUpdate();
        }
    }

    public boolean ubahDataPemilik(String id, String nama, String noHp, String alamat) throws Exception {
        if ("P000".equalsIgnoreCase(id)) {
            throw new IllegalArgumentException("Pelanggan Umum (P000) tidak dapat diubah.");
        }
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pemilik tidak boleh kosong.");
        }
        String cleanHp = noHp == null ? "" : noHp.replaceAll("[^0-9]", "");
        if (!cleanHp.matches("\\d{10,13}")) {
            throw new IllegalArgumentException("Nomor HP harus 10 sampai 13 digit angka.");
        }

        String sql = "UPDATE pemilik SET nama_pemilik = ?, no_telepon = ?, alamat = ? WHERE id_pemilik = ?";
        try (Connection conn = getConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama.trim());
            ps.setString(2, cleanHp);
            ps.setString(3, alamat != null ? alamat.trim() : "-");
            ps.setString(4, id.trim());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapusPemilik(String id) throws Exception {
        if ("P000".equalsIgnoreCase(id)) {
            throw new IllegalArgumentException("Pelanggan Umum (P000) tidak dapat dihapus.");
        }
        if (punyaRiwayatPemilik(id)) {
            throw new IllegalStateException("Pemilik tidak dapat dihapus karena memiliki riwayat booking, rekam kesehatan, atau invoice.");
        }

        try (Connection conn = getConn()) {
            try (PreparedStatement psHewan = conn.prepareStatement("DELETE FROM hewan WHERE id_pemilik = ?")) {
                psHewan.setString(1, id);
                psHewan.executeUpdate();
            }
            try (PreparedStatement psPemilik = conn.prepareStatement("DELETE FROM pemilik WHERE id_pemilik = ?")) {
                psPemilik.setString(1, id);
                return psPemilik.executeUpdate() > 0;
            }
        }
    }

    public void tambahHewan(String idPemilik, Hewan h) throws Exception {
        if (h.getNama() == null || h.getNama().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama hewan tidak boleh kosong.");
        }
        if (h.getUmurBulan() < 0) {
            throw new IllegalArgumentException("Umur hewan tidak boleh negatif.");
        }
        if (h.getBeratKg() <= 0) {
            throw new IllegalArgumentException("Berat hewan harus lebih dari nol.");
        }

        String idBaru = (h.getId() == null || h.getId().isEmpty()) ? buatIdHewan() : h.getId();
        LocalDate tglLahir = LocalDate.now().minusMonths(h.getUmurBulan());
        String ras = (h instanceof Anjing) ? ((Anjing) h).getRas() : "Domestik/Campuran";

        String sql = "INSERT INTO hewan (id_hewan, id_pemilik, nama_hewan, jenis_hewan, ras, jenis_kelamin, tanggal_lahir, berat_kg, catatan_khusus) " +
                     "VALUES (?, ?, ?, ?, ?, 'Jantan', ?, ?, ?)";
        try (Connection conn = getConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idBaru);
            ps.setString(2, idPemilik);
            ps.setString(3, h.getNama().trim());
            ps.setString(4, h.getJenis());
            ps.setString(5, (ras != null && !ras.isEmpty()) ? ras : "Domestik/Campuran");
            ps.setDate(6, Date.valueOf(tglLahir));
            ps.setDouble(7, h.getBeratKg());
            ps.setString(8, h.getCatatanKhusus());
            ps.executeUpdate();
        }
    }

    public boolean ubahDataHewan(String idHewan, String namaBaru, double beratBaru) throws Exception {
        if (namaBaru == null || namaBaru.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama hewan tidak boleh kosong.");
        }
        if (beratBaru <= 0) {
            throw new IllegalArgumentException("Berat hewan harus lebih dari nol.");
        }

        String sql = "UPDATE hewan SET nama_hewan = ?, berat_kg = ? WHERE id_hewan = ?";
        try (Connection conn = getConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaBaru.trim());
            ps.setDouble(2, beratBaru);
            ps.setString(3, idHewan);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapusHewan(String idHewan) throws Exception {
        if (punyaRiwayatHewan(idHewan)) {
            throw new IllegalStateException("Hewan tidak dapat dihapus karena sudah memiliki booking atau rekam kesehatan.");
        }
        String sql = "DELETE FROM hewan WHERE id_hewan = ?";
        try (Connection conn = getConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idHewan);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Pemilik> cariPemilik(String kataKunci) throws SQLException {
        List<Pemilik> list = new ArrayList<>();
        String key = "%" + (kataKunci == null ? "" : kataKunci.trim()) + "%";
        String sql = "SELECT * FROM pemilik WHERE id_pemilik LIKE ? OR nama_pemilik LIKE ? OR no_telepon LIKE ? ORDER BY id_pemilik ASC";

        try (Connection conn = getConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Pemilik(
                            rs.getString("id_pemilik"),
                            rs.getString("nama_pemilik"),
                            rs.getString("no_telepon"),
                            rs.getString("alamat")
                    ));
                }
            }
        }
        return list;
    }

    public List<Hewan> cariHewan(String kataKunci) throws SQLException {
        List<Hewan> list = new ArrayList<>();
        String key = "%" + (kataKunci == null ? "" : kataKunci.trim()) + "%";
        String sql = "SELECT h.*, p.nama_pemilik, p.no_telepon, p.alamat " +
                     "FROM hewan h JOIN pemilik p ON h.id_pemilik = p.id_pemilik " +
                     "WHERE h.id_hewan LIKE ? OR h.nama_hewan LIKE ? OR p.nama_pemilik LIKE ? ORDER BY h.id_hewan ASC";

        try (Connection conn = getConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pemilik p = new Pemilik(
                            rs.getString("id_pemilik"),
                            rs.getString("nama_pemilik"),
                            rs.getString("no_telepon"),
                            rs.getString("alamat")
                    );
                    Date tgl = rs.getDate("tanggal_lahir");
                    int umur = (tgl != null) ? (int) Period.between(tgl.toLocalDate(), LocalDate.now()).toTotalMonths() : 0;
                    String catatan = rs.getString("catatan_khusus");

                    Hewan h;
                    if ("Anjing".equalsIgnoreCase(rs.getString("jenis_hewan"))) {
                        String ukuran = (catatan != null && catatan.contains("Besar")) ? "Besar" :
                                        (catatan != null && catatan.contains("Kecil")) ? "Kecil" : "Sedang";
                        h = new Anjing(
                                rs.getString("id_hewan"),
                                rs.getString("nama_hewan"),
                                umur,
                                rs.getDouble("berat_kg"),
                                p,
                                ukuran,
                                rs.getString("ras")
                        );
                    } else {
                        boolean buluPanjang = catatan != null && catatan.toLowerCase().contains("panjang");
                        boolean steril = catatan != null && catatan.toLowerCase().contains("sudah steril");
                        h = new Kucing(
                                rs.getString("id_hewan"),
                                rs.getString("nama_hewan"),
                                umur,
                                rs.getDouble("berat_kg"),
                                p,
                                buluPanjang,
                                steril
                        );
                    }
                    list.add(h);
                }
            }
        }
        return list;
    }

    private boolean punyaRiwayatPemilik(String idPemilik) throws SQLException {
        String[] cekSql = {
            "SELECT COUNT(*) FROM booking WHERE id_pemilik = ?",
            "SELECT COUNT(*) FROM invoice WHERE id_pemilik = ?",
            "SELECT COUNT(*) FROM rekam_kesehatan rk JOIN hewan h ON rk.id_hewan = h.id_hewan WHERE h.id_pemilik = ?"
        };
        try (Connection conn = getConn()) {
            for (String q : cekSql) {
                try (PreparedStatement ps = conn.prepareStatement(q)) {
                    ps.setString(1, idPemilik);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean punyaRiwayatHewan(String idHewan) throws SQLException {
        String[] cekSql = {
            "SELECT COUNT(*) FROM booking WHERE id_hewan = ?",
            "SELECT COUNT(*) FROM rekam_kesehatan WHERE id_hewan = ?"
        };
        try (Connection conn = getConn()) {
            for (String q : cekSql) {
                try (PreparedStatement ps = conn.prepareStatement(q)) {
                    ps.setString(1, idHewan);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) return true;
                    }
                }
            }
        }
        return false;
    }
}