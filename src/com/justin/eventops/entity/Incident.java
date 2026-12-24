package com.justin.eventops.entity;

import java.time.LocalDateTime;

public class Incident {
    private Long incidentId;
    private Long eventId;
    private Long zoneId;
    private Long pelaporId;
    private Long picId;
    private String judulIncident;
    private String deskripsi;
    private String severity;
    private String statusIncident;
    private String buktiUrl;
    private String riwayatPenanganan;
    private LocalDateTime waktuKejadian;

    public Long getIncidentId() { return incidentId; }
    public void setIncidentId(Long incidentId) { this.incidentId = incidentId; }
    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    public Long getZoneId() { return zoneId; }
    public void setZoneId(Long zoneId) { this.zoneId = zoneId; }
    public Long getPelaporId() { return pelaporId; }
    public void setPelaporId(Long pelaporId) { this.pelaporId = pelaporId; }
    public Long getPicId() { return picId; }
    public void setPicId(Long picId) { this.picId = picId; }
    public String getJudulIncident() { return judulIncident; }
    public void setJudulIncident(String judulIncident) { this.judulIncident = judulIncident; }
    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public String getStatusIncident() { return statusIncident; }
    public void setStatusIncident(String statusIncident) { this.statusIncident = statusIncident; }
    public String getBuktiUrl() { return buktiUrl; }
    public void setBuktiUrl(String buktiUrl) { this.buktiUrl = buktiUrl; }
    public String getRiwayatPenanganan() { return riwayatPenanganan; }
    public void setRiwayatPenanganan(String riwayatPenanganan) { this.riwayatPenanganan = riwayatPenanganan; }
    public LocalDateTime getWaktuKejadian() { return waktuKejadian; }
    public void setWaktuKejadian(LocalDateTime waktuKejadian) { this.waktuKejadian = waktuKejadian; }
}
