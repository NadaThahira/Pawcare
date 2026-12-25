package com.pawcare.config;

/**
 * Utilitas keamanan dasar aplikasi web PawCare:
 * - Data masking untuk data sensitif (No. HP, alamat, token/referensi pembayaran, API key)
 * - HTML escaping untuk mencegah serangan Cross-Site Scripting (XSS)
 */
public final class SecurityUtil {

    private SecurityUtil() {
    }

    /**
     * Menyamarkan nomor HP, contoh: 081234567890 -> 0812****7890.
     */
    public static String maskNoHp(String noHp) {
        if (noHp == null || noHp.isBlank()) {
            return "-";
        }
        String s = noHp.trim();
        if (s.length() <= 4) {
            return "****";
        }
        if (s.length() <= 7) {
            return s.substring(0, 2) + "***" + s.substring(s.length() - 2);
        }
        int maskLen = s.length() - 7;
        return s.substring(0, 4) + "*".repeat(maskLen) + s.substring(s.length() - 3);
    }

    /**
     * Menyamarkan alamat lengkap, hanya menampilkan awalan kota/jalan.
     */
    public static String maskAlamat(String alamat) {
        if (alamat == null || alamat.isBlank() || "-".equals(alamat.trim())) {
            return "-";
        }
        String s = alamat.trim();
        if (s.length() <= 6) {
            return s.charAt(0) + "***";
        }
        return s.substring(0, 6) + " *** (disamarkan)";
    }

    /**
     * Menyamarkan token pembayaran / referensi sensitif, contoh: SIM-1234ABCD -> SIM-****ABCD.
     */
    public static String maskToken(String token) {
        if (token == null || token.isBlank()) {
            return "-";
        }
        String s = token.trim();
        if (s.length() <= 8) {
            return "****" + s.substring(Math.max(0, s.length() - 2));
        }
        return s.substring(0, 4) + "********" + s.substring(s.length() - 4);
    }

    /**
     * Melakukan escaping karakter HTML berbahaya untuk mencegah XSS.
     */
    public static String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            switch (c) {
                case '&' -> sb.append("&amp;");
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '"' -> sb.append("&quot;");
                case '\'' -> sb.append("&#x27;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }
}
