package com.justin.eventops.entity;

import java.time.LocalDateTime;

public class Event {
    private Long eventId;
    private Long creatorId;
    private String namaEvent;
    private String deskripsi;
    private String lokasiUtama;
    private LocalDateTime tanggalMulai;
    private LocalDateTime tanggalSelesai;
    private String statusEvent;

    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    public Long getCreatorId() { return creatorId; }
    public void setCreatorId(Long creatorId) { this.creatorId = creatorId; }
    public String getNamaEvent() { return namaEvent; }
    public void setNamaEvent(String namaEvent) { this.namaEvent = namaEvent; }
    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
    public String getLokasiUtama() { return lokasiUtama; }
    public void setLokasiUtama(String lokasiUtama) { this.lokasiUtama = lokasiUtama; }
    public LocalDateTime getTanggalMulai() { return tanggalMulai; }
    public void setTanggalMulai(LocalDateTime tanggalMulai) { this.tanggalMulai = tanggalMulai; }
    public LocalDateTime getTanggalSelesai() { return tanggalSelesai; }
    public void setTanggalSelesai(LocalDateTime tanggalSelesai) { this.tanggalSelesai = tanggalSelesai; }
    public String getStatusEvent() { return statusEvent; }
    public void setStatusEvent(String statusEvent) { this.statusEvent = statusEvent; }

    @Override
    public String toString() {
        return namaEvent + " (" + statusEvent + ")";
    }
}
