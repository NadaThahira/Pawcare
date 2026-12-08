/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author bgzk
 */

package com.pawcare.hewan;

import java.util.ArrayList;
import java.util.List;

public class Pemilik extends Orang {
    private String alamat;
    private List<Hewan> daftarHewan;

    public Pemilik(String id, String nama, String noHp) {
        super(id, nama, noHp);
        this.alamat = "-";
        this.daftarHewan = new ArrayList<>();
    }

    public Pemilik(String id, String nama, String noHp, String alamat) {
        super(id, nama, noHp);
        this.alamat = alamat;
        this.daftarHewan = new ArrayList<>();
    }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    public void tambahHewan(Hewan hewan) {
        if (hewan != null) {
            this.daftarHewan.add(hewan);
        }
    }

    public boolean hapusHewan(String idHewan) {
        return this.daftarHewan.removeIf(h -> h.getId().equalsIgnoreCase(idHewan));
    }

    public List<Hewan> getDaftarHewan() {
        return daftarHewan;
    }

    @Override
    public String getPeran() {
        return "Pemilik";
    }
}