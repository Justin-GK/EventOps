package com.justin.eventops.entity;

import java.util.ArrayList;
import java.util.List;

public class User {
    private Long userId;
    private String namaLengkap;
    private String email;
    private String noTelepon;
    private String passwordHash;
    private String fotoProfil;
    private String namaRole;
    private boolean statusAktif;
    private List<String> daftarPermissions = new ArrayList<>();

    public Long getUserId() {
        return userId;
    }
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    public String getNamaLengkap() {
        return namaLengkap;
    }
    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) { this.email = email; }
    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getFotoProfil() { return fotoProfil; }
    public void setFotoProfil(String fotoProfil) { this.fotoProfil = fotoProfil; }
    public String getNamaRole() { return namaRole; }
    public void setNamaRole(String namaRole) { this.namaRole = namaRole; }
    public boolean isStatusAktif() { return statusAktif; }
    public void setStatusAktif(boolean statusAktif) { this.statusAktif = statusAktif; }
    public List<String> getDaftarPermissions() { return daftarPermissions; }
    public void setDaftarPermissions(List<String> daftarPermissions) { this.daftarPermissions = daftarPermissions; }

    @Override
    public String toString() {
        return namaLengkap + " (" + namaRole + ")";
    }
}