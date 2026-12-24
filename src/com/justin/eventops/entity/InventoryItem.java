package com.justin.eventops.entity;

public class InventoryItem {
    private Long itemId;
    private String kodeBarang;
    private String namaBarang;
    private String namaKategori;
    private String spesifikasi;
    private boolean serialized;
    private String nomorSeri;
    private int stokTotal;
    private int stokTersedia;
    private String kondisiSaatIni;
    private String statusUnit;

    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }
    public String getKodeBarang() { return kodeBarang; }
    public void setKodeBarang(String kodeBarang) { this.kodeBarang = kodeBarang; }
    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }
    public String getNamaKategori() { return namaKategori; }
    public void setNamaKategori(String namaKategori) { this.namaKategori = namaKategori; }
    public String getSpesifikasi() { return spesifikasi; }
    public void setSpesifikasi(String spesifikasi) { this.spesifikasi = spesifikasi; }
    public boolean isSerialized() { return serialized; }
    public void setSerialized(boolean serialized) { this.serialized = serialized; }
    public String getNomorSeri() { return nomorSeri; }
    public void setNomorSeri(String nomorSeri) { this.nomorSeri = nomorSeri; }
    public int getStokTotal() { return stokTotal; }
    public void setStokTotal(int stokTotal) { this.stokTotal = stokTotal; }
    public int getStokTersedia() { return stokTersedia; }
    public void setStokTersedia(int stokTersedia) { this.stokTersedia = stokTersedia; }
    public String getKondisiSaatIni() { return kondisiSaatIni; }
    public void setKondisiSaatIni(String kondisiSaatIni) { this.kondisiSaatIni = kondisiSaatIni; }
    public String getStatusUnit() { return statusUnit; }
    public void setStatusUnit(String statusUnit) { this.statusUnit = statusUnit; }

    @Override
    public String toString() {
        return kodeBarang + " - " + namaBarang + " (tersedia: " + stokTersedia + ")";
    }
}
