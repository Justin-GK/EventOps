package com.justin.eventops.entity;

import java.time.LocalDateTime;

public class Runsheet {
    private Long runsheetId;
    private Long eventId;
    private Long zoneId;
    private Long picUserId;
    private int urutanAgenda;
    private String namaKegiatan;
    private String deskripsiKegiatan;
    private LocalDateTime waktuMulai;
    private LocalDateTime waktuSelesai;
    private String statusAgenda;

    public Long getRunsheetId() { return runsheetId; }
    public void setRunsheetId(Long runsheetId) { this.runsheetId = runsheetId; }
    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    public Long getZoneId() { return zoneId; }
    public void setZoneId(Long zoneId) { this.zoneId = zoneId; }
    public Long getPicUserId() { return picUserId; }
    public void setPicUserId(Long picUserId) { this.picUserId = picUserId; }
    public int getUrutanAgenda() { return urutanAgenda; }
    public void setUrutanAgenda(int urutanAgenda) { this.urutanAgenda = urutanAgenda; }
    public String getNamaKegiatan() { return namaKegiatan; }
    public void setNamaKegiatan(String namaKegiatan) { this.namaKegiatan = namaKegiatan; }
    public String getDeskripsiKegiatan() { return deskripsiKegiatan; }
    public void setDeskripsiKegiatan(String deskripsiKegiatan) { this.deskripsiKegiatan = deskripsiKegiatan; }
    public LocalDateTime getWaktuMulai() { return waktuMulai; }
    public void setWaktuMulai(LocalDateTime waktuMulai) { this.waktuMulai = waktuMulai; }
    public LocalDateTime getWaktuSelesai() { return waktuSelesai; }
    public void setWaktuSelesai(LocalDateTime waktuSelesai) { this.waktuSelesai = waktuSelesai; }
    public String getStatusAgenda() { return statusAgenda; }
    public void setStatusAgenda(String statusAgenda) { this.statusAgenda = statusAgenda; }
}
