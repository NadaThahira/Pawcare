package com.pawcare.auth;

import com.pawcare.config.DatabaseConnection;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * DAO pengelolaan akun pengguna, autentikasi email/password, Google Sign-In,
 * dan Remember Me token pada database pawcare_db (dengan fallback aman).
 */
public class UserDAO {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Map<String, User> FALLBACK_USERS = new ConcurrentHashMap<>();
    private static final Map<String, String> FALLBACK_PASSWORDS = new ConcurrentHashMap<>();
    private static final Map<String, String> FALLBACK_TOKENS = new ConcurrentHashMap<>();

    static {
        seedFallback();
    }

    private static void seedFallback() {
        FALLBACK_USERS.put("admin@pawcare.id", new User("USR-001", "Nada Admin", "admin@pawcare.id", Role.ADMIN, null, true));
        FALLBACK_PASSWORDS.put("admin@pawcare.id", hashPassword("admin123", "pawcare-salt-1"));

        FALLBACK_USERS.put("kasir@pawcare.id", new User("USR-002", "Jihan Kasir", "kasir@pawcare.id", Role.KASIR, null, true));
        FALLBACK_PASSWORDS.put("kasir@pawcare.id", hashPassword("kasir123", "pawcare-salt-2"));

        FALLBACK_USERS.put("groomer@pawcare.id", new User("USR-003", "Rani Groomer", "groomer@pawcare.id", Role.GROOMER, null, true));
        FALLBACK_PASSWORDS.put("groomer@pawcare.id", hashPassword("groomer123", "pawcare-salt-3"));

        FALLBACK_USERS.put("dokter@pawcare.id", new User("USR-004", "drh. Budi Santoso", "dokter@pawcare.id", Role.DOKTER, null, true));
        FALLBACK_PASSWORDS.put("dokter@pawcare.id", hashPassword("dokter123", "pawcare-salt-4"));
    }

    public static String hashPassword(String rawPassword, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest((salt + ":" + rawPassword).getBytes(StandardCharsets.UTF_8));
            return salt + "$" + Base64.getEncoder().encodeToString(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Gagal melakukan hash password", e);
        }
    }

    public static boolean verifyPassword(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null || !storedHash.contains("$")) {
            return false;
        }
        String salt = storedHash.substring(0, storedHash.indexOf('$'));
        return hashPassword(rawPassword, salt).equals(storedHash);
    }

    public static String generateToken() {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public void ensureTableAndSeed() {
        String ddl = """
            CREATE TABLE IF NOT EXISTS users (
                id_user VARCHAR(15) NOT NULL PRIMARY KEY,
                nama VARCHAR(100) NOT NULL,
                email VARCHAR(120) NOT NULL UNIQUE,
                password_hash VARCHAR(255) NOT NULL,
                role ENUM('ADMIN','KASIR','GROOMER','DOKTER') NOT NULL,
                google_sub VARCHAR(120) DEFAULT NULL,
                remember_token VARCHAR(120) DEFAULT NULL,
                aktif TINYINT(1) NOT NULL DEFAULT 1,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """;
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate(ddl);
            try {
                st.executeUpdate("ALTER TABLE users MODIFY COLUMN role ENUM('ADMIN','KASIR','GROOMER','DOKTER') NOT NULL");
            } catch (SQLException ignored) {}
            insertDefaultUser(conn, "USR-001", "Nada Admin", "admin@pawcare.id", "admin123", "pawcare-salt-1", Role.ADMIN);
            insertDefaultUser(conn, "USR-002", "Jihan Kasir", "kasir@pawcare.id", "kasir123", "pawcare-salt-2", Role.KASIR);
            insertDefaultUser(conn, "USR-003", "Rani Groomer", "groomer@pawcare.id", "groomer123", "pawcare-salt-3", Role.GROOMER);
            insertDefaultUser(conn, "USR-004", "drh. Budi Santoso", "dokter@pawcare.id", "dokter123", "pawcare-salt-4", Role.DOKTER);
        } catch (SQLException ignored) {
            // Fallback in-memory tetap siap jika MySQL sedang tidak aktif.
        }
    }

    private void insertDefaultUser(Connection conn, String id, String nama, String email, String pass, String salt, Role role) throws SQLException {
        String sql = "INSERT IGNORE INTO users (id_user, nama, email, password_hash, role, aktif) VALUES (?, ?, ?, ?, ?, 1)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, nama);
            ps.setString(3, email);
            ps.setString(4, hashPassword(pass, salt));
            ps.setString(5, role.name());
            ps.executeUpdate();
        }
    }

    public User authenticate(String email, String password) {
        if (email == null || password == null) return null;
        String cleanEmail = email.trim().toLowerCase();
        ensureTableAndSeed();

        String sql = "SELECT id_user, nama, email, password_hash, role, google_sub, aktif FROM users WHERE LOWER(email) = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cleanEmail);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    boolean aktif = rs.getInt("aktif") == 1;
                    if (!aktif) return null;
                    String hash = rs.getString("password_hash");
                    if (verifyPassword(password, hash)) {
                        return mapUser(rs);
                    }
                    return null;
                }
            }
        } catch (SQLException e) {
            User fb = FALLBACK_USERS.get(cleanEmail);
            if (fb != null && fb.isAktif() && verifyPassword(password, FALLBACK_PASSWORDS.get(cleanEmail))) {
                return fb;
            }
        }
        return null;
    }

    /**
     * Memeriksa email Google pada database users, mengaitkan google_sub jika belum terhubung,
     * dan mengembalikan User beserta role dari database.
     */
    public User authenticateGoogle(String email, String googleSub) {
        if (email == null || email.isBlank()) return null;
        String cleanEmail = email.trim().toLowerCase();
        ensureTableAndSeed();

        String sql = "SELECT id_user, nama, email, role, google_sub, aktif FROM users WHERE LOWER(email) = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cleanEmail);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    if (rs.getInt("aktif") != 1) return null;
                    User u = mapUser(rs);
                    if (googleSub != null && !googleSub.isBlank() && (u.getGoogleSub() == null || u.getGoogleSub().isBlank())) {
                        try (PreparedStatement up = conn.prepareStatement("UPDATE users SET google_sub = ? WHERE id_user = ?")) {
                            up.setString(1, googleSub);
                            up.setString(2, u.getIdUser());
                            up.executeUpdate();
                        }
                    }
                    return u;
                }
            }
        } catch (SQLException e) {
            User fb = FALLBACK_USERS.get(cleanEmail);
            if (fb != null && fb.isAktif()) return fb;
        }
        return null;
    }

    public void saveRememberToken(String idUser, String token) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE users SET remember_token = ? WHERE id_user = ?")) {
            ps.setString(1, token);
            ps.setString(2, idUser);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (token != null) FALLBACK_TOKENS.put(token, idUser);
        }
    }

    public User findByRememberToken(String token) {
        if (token == null || token.isBlank()) return null;
        ensureTableAndSeed();
        String sql = "SELECT id_user, nama, email, role, google_sub, aktif FROM users WHERE remember_token = ? AND aktif = 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapUser(rs);
            }
        } catch (SQLException e) {
            String uid = FALLBACK_TOKENS.get(token);
            if (uid != null) {
                for (User u : FALLBACK_USERS.values()) {
                    if (u.getIdUser().equals(uid) && u.isAktif()) return u;
                }
            }
        }
        return null;
    }

    public boolean emailExists(String email) {
        if (email == null || email.isBlank()) return false;
        String cleanEmail = email.trim().toLowerCase();
        ensureTableAndSeed();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM users WHERE LOWER(email) = ?")) {
            ps.setString(1, cleanEmail);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            return FALLBACK_USERS.containsKey(cleanEmail);
        }
    }

    public List<User> findAll() {
        ensureTableAndSeed();
        List<User> list = new ArrayList<>();
        String sql = "SELECT id_user, nama, email, role, google_sub, aktif FROM users ORDER BY id_user ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapUser(rs));
            }
            return list;
        } catch (SQLException e) {
            list.addAll(FALLBACK_USERS.values());
            return list;
        }
    }

    public String createUser(String nama, String email, String rawPassword, Role role) throws SQLException {
        return createUser(nama, email, rawPassword, role, null, null, null);
    }

    public String createUser(String nama, String email, String rawPassword, Role role,
                             String infoUtama, String infoSekunder, String noTelepon) throws SQLException {
        ensureTableAndSeed();
        String cleanEmail = email.trim().toLowerCase();
        String salt = generateToken().substring(0, 12);
        String hash = hashPassword(rawPassword, salt);
        String suffix = String.format("%03d", (int) (System.currentTimeMillis() % 900 + 100));
        String id = "USR-" + suffix;

        String sql = "INSERT INTO users (id_user, nama, email, password_hash, role, aktif) VALUES (?, ?, ?, ?, ?, 1)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, nama.trim());
            ps.setString(3, cleanEmail);
            ps.setString(4, hash);
            ps.setString(5, role.name());
            ps.executeUpdate();

            // Sinkronkan otomatis ke tabel petugas (groomer / dokter_hewan) jika role-nya petugas lapangan
            if (role == Role.GROOMER) {
                try (Statement st = conn.createStatement()) {
                    st.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS groomer (
                            id_groomer VARCHAR(15) NOT NULL PRIMARY KEY,
                            nama_groomer VARCHAR(100) NOT NULL,
                            level_sertifikasi VARCHAR(60) DEFAULT 'Junior',
                            shift VARCHAR(30) DEFAULT 'Pagi',
                            no_telepon VARCHAR(20) DEFAULT '-',
                            aktif TINYINT(1) NOT NULL DEFAULT 1
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                        """);
                }
                String sqlG = "INSERT INTO groomer (id_groomer, nama_groomer, level_sertifikasi, shift, no_telepon, aktif) VALUES (?, ?, ?, ?, ?, 1)";
                try (PreparedStatement psG = conn.prepareStatement(sqlG)) {
                    psG.setString(1, "GRM-" + suffix);
                    psG.setString(2, nama.trim());
                    psG.setString(3, (infoUtama != null && !infoUtama.isBlank()) ? infoUtama.trim() : "Junior");
                    psG.setString(4, (infoSekunder != null && !infoSekunder.isBlank()) ? infoSekunder.trim() : "Pagi");
                    psG.setString(5, (noTelepon != null && !noTelepon.isBlank()) ? noTelepon.trim() : "-");
                    psG.executeUpdate();
                }
            } else if (role == Role.DOKTER) {
                String sqlD = "INSERT INTO dokter_hewan (id_dokter, nama_dokter, spesialisasi, no_str, no_telepon) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement psD = conn.prepareStatement(sqlD)) {
                    psD.setString(1, "DOK-" + suffix);
                    psD.setString(2, nama.trim());
                    psD.setString(3, (infoUtama != null && !infoUtama.isBlank()) ? infoUtama.trim() : "Hewan Kecil");
                    psD.setString(4, (infoSekunder != null && !infoSekunder.isBlank()) ? infoSekunder.trim() : ("STR-" + suffix));
                    psD.setString(5, (noTelepon != null && !noTelepon.isBlank()) ? noTelepon.trim() : "-");
                    psD.executeUpdate();
                }
            }
            return id;
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().toLowerCase().contains("duplicate")) {
                throw new SQLException("Email " + cleanEmail + " atau No. STR sudah terdaftar.");
            }
            FALLBACK_USERS.put(cleanEmail, new User(id, nama.trim(), cleanEmail, role, null, true));
            FALLBACK_PASSWORDS.put(cleanEmail, hash);
            return id;
        }
    }

    public void toggleActive(String idUser, boolean aktif) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE users SET aktif = ? WHERE id_user = ?")) {
            ps.setInt(1, aktif ? 1 : 0);
            ps.setString(2, idUser);
            ps.executeUpdate();
        } catch (SQLException ignored) {
            for (Map.Entry<String, User> entry : FALLBACK_USERS.entrySet()) {
                User u = entry.getValue();
                if (u.getIdUser().equals(idUser)) {
                    FALLBACK_USERS.put(entry.getKey(), new User(u.getIdUser(), u.getNama(), u.getEmail(), u.getRole(), u.getGoogleSub(), aktif));
                }
            }
        }
    }

    public void deleteUser(String idUser) throws SQLException {
        String sql = "DELETE FROM users WHERE id_user = ? AND aktif = 0";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idUser);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Akun harus dinonaktifkan terlebih dahulu sebelum dihapus.");
            }
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("dinonaktifkan")) throw e;
            FALLBACK_USERS.entrySet().removeIf(en -> en.getValue().getIdUser().equals(idUser) && !en.getValue().isAktif());
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getString("id_user"),
                rs.getString("nama"),
                rs.getString("email"),
                Role.fromString(rs.getString("role")),
                rs.getString("google_sub"),
                rs.getInt("aktif") == 1
        );
    }
}
