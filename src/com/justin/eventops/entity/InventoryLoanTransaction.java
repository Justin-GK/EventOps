package com.justin.eventops.entity;

import java.time.LocalDateTime;

public class InventoryLoanTransaction {
    private Long loanDetailId;
    private String kodeTransaksiPinjam;
    private Long eventId;
    private Long itemId;
    private Long peminjamId;
    private Long approverId;
    private String nomorSeri;
    private int jumlahPinjam;
    private int jumlahKembali;
    private LocalDateTime tanggalPinjam;
    private LocalDateTime rencanaKembali;
    private LocalDateTime tanggalKembaliAktual;
    private String statusPeminjaman;
    private String kondisiAwal;
    private String kondisiKembali;
    private String catatanInspeksi;

    public Long getLoanDetailId() { return loanDetailId; }
    public void setLoanDetailId(Long loanDetailId) { this.loanDetailId = loanDetailId; }
    public String getKodeTransaksiPinjam() { return kodeTransaksiPinjam; }
    public void setKodeTransaksiPinjam(String kodeTransaksiPinjam) { this.kodeTransaksiPinjam = kodeTransaksiPinjam; }
    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }
    public Long getPeminjamId() { return peminjamId; }
    public void setPeminjamId(Long peminjamId) { this.peminjamId = peminjamId; }
    public Long getApproverId() { return approverId; }
    public void setApproverId(Long approverId) { this.approverId = approverId; }
    public String getNomorSeri() { return nomorSeri; }
    public void setNomorSeri(String nomorSeri) { this.nomorSeri = nomorSeri; }
    public int getJumlahPinjam() { return jumlahPinjam; }
    public void setJumlahPinjam(int jumlahPinjam) { this.jumlahPinjam = jumlahPinjam; }
    public int getJumlahKembali() { return jumlahKembali; }
    public void setJumlahKembali(int jumlahKembali) { this.jumlahKembali = jumlahKembali; }
    public LocalDateTime getTanggalPinjam() { return tanggalPinjam; }
    public void setTanggalPinjam(LocalDateTime tanggalPinjam) { this.tanggalPinjam = tanggalPinjam; }
    public LocalDateTime getRencanaKembali() { return rencanaKembali; }
    public void setRencanaKembali(LocalDateTime rencanaKembali) { this.rencanaKembali = rencanaKembali; }
    public LocalDateTime getTanggalKembaliAktual() { return tanggalKembaliAktual; }
    public void setTanggalKembaliAktual(LocalDateTime tanggalKembaliAktual) { this.tanggalKembaliAktual = tanggalKembaliAktual; }
    public String getStatusPeminjaman() { return statusPeminjaman; }
    public void setStatusPeminjaman(String statusPeminjaman) { this.statusPeminjaman = statusPeminjaman; }
    public String getKondisiAwal() { return kondisiAwal; }
    public void setKondisiAwal(String kondisiAwal) { this.kondisiAwal = kondisiAwal; }
    public String getKondisiKembali() { return kondisiKembali; }
    public void setKondisiKembali(String kondisiKembali) { this.kondisiKembali = kondisiKembali; }
    public String getCatatanInspeksi() { return catatanInspeksi; }
    public void setCatatanInspeksi(String catatanInspeksi) { this.catatanInspeksi = catatanInspeksi; }
}
