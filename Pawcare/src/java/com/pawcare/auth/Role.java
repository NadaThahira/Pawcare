package com.pawcare.auth;

/**
 * Role pengguna sistem PawCare untuk Role-Based Access Control (RBAC).
 */
public enum Role {
    ADMIN("Admin", "Operasional & Manajemen"),
    KASIR("Kasir", "Transaksi, Etalase & Pembayaran"),
    GROOMER("Groomer", "Layanan Grooming"),
    DOKTER("Dokter Hewan", "Pemeriksaan & Rekam Kesehatan");

    private final String label;
    private final String deskripsi;

    Role(String label, String deskripsi) {
        this.label = label;
        this.deskripsi = deskripsi;
    }

    public String getLabel() {
        return label;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public static Role fromString(String value) {
        if (value == null) {
            return null;
        }
        for (Role r : values()) {
            if (r.name().equalsIgnoreCase(value.trim())) {
                return r;
            }
        }
        return null;
    }
}
