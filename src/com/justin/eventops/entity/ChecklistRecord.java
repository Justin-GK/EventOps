package com.justin.eventops.entity;

import java.time.LocalDateTime;

public class ChecklistRecord {
    private Long checklistItemId;
    private Long eventId;
    private Long zoneId;
    private Long picUserId;
    private Long pemeriksaId;
    private String judulChecklist;
    private String kategoriChecklist;
    private String namaItem;
    private String statusPemeriksaan;
    private String catatanHasil;
    private LocalDateTime checkedAt;

    public Long getChecklistItemId() { return checklistItemId; }
    public void setChecklistItemId(Long checklistItemId) { this.checklistItemId = checklistItemId; }
    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    public Long getZoneId() { return zoneId; }
    public void setZoneId(Long zoneId) { this.zoneId = zoneId; }
    public Long getPicUserId() { return picUserId; }
    public void setPicUserId(Long picUserId) { this.picUserId = picUserId; }
    public Long getPemeriksaId() { return pemeriksaId; }
    public void setPemeriksaId(Long pemeriksaId) { this.pemeriksaId = pemeriksaId; }
    public String getJudulChecklist() { return judulChecklist; }
    public void setJudulChecklist(String judulChecklist) { this.judulChecklist = judulChecklist; }
    public String getKategoriChecklist() { return kategoriChecklist; }
    public void setKategoriChecklist(String kategoriChecklist) { this.kategoriChecklist = kategoriChecklist; }
    public String getNamaItem() { return namaItem; }
    public void setNamaItem(String namaItem) { this.namaItem = namaItem; }
    public String getStatusPemeriksaan() { return statusPemeriksaan; }
    public void setStatusPemeriksaan(String statusPemeriksaan) { this.statusPemeriksaan = statusPemeriksaan; }
    public String getCatatanHasil() { return catatanHasil; }
    public void setCatatanHasil(String catatanHasil) { this.catatanHasil = catatanHasil; }
    public LocalDateTime getCheckedAt() { return checkedAt; }
    public void setCheckedAt(LocalDateTime checkedAt) { this.checkedAt = checkedAt; }
}
