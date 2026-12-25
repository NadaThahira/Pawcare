package com.pawcare.auth;

import java.io.Serializable;

/**
 * Entity akun pengguna internal PawCare (Admin, Kasir, Groomer).
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String idUser;
    private String nama;
    private String email;
    private Role role;
    private String googleSub;
    private boolean aktif;

    public User(String idUser, String nama, String email, Role role, String googleSub, boolean aktif) {
        this.idUser = idUser;
        this.nama = nama;
        this.email = email;
        this.role = role;
        this.googleSub = googleSub;
        this.aktif = aktif;
    }

    public String getIdUser() { return idUser; }
    public String getNama() { return nama; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
    public String getGoogleSub() { return googleSub; }
    public boolean isAktif() { return aktif; }

    public String getInisial() {
        if (nama == null || nama.isBlank()) return "U";
        String[] parts = nama.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase();
        return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
    }
}
