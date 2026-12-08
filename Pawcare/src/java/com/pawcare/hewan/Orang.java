/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pawcare.hewan;

/**
 *
 * @author bgzk
 */

public abstract class Orang {
    protected String id;
    protected String nama;
    protected String noHp;

    protected Orang(String id, String nama, String noHp) {
        this.id = id;
        this.nama = nama;
        this.noHp = noHp;
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }

    public abstract String getPeran();

    public String tampilkanInfo() {
        return "[" + id + "] " + nama + " (" + noHp + ")";
    }
}
