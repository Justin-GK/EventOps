package com.justin.eventops.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Notification {
    private Long notificationId;
    private Long eventId;
    private Long pengirimId;
    private String tipePesan;
    private String judul;
    private String isiPesan;
    private LocalDateTime createdAt;
    private List<Long> recipientIds = new ArrayList<>();

    public Long getNotificationId() { return notificationId; }
    public void setNotificationId(Long notificationId) { this.notificationId = notificationId; }
    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    public Long getPengirimId() { return pengirimId; }
    public void setPengirimId(Long pengirimId) { this.pengirimId = pengirimId; }
    public String getTipePesan() { return tipePesan; }
    public void setTipePesan(String tipePesan) { this.tipePesan = tipePesan; }
    public String getJudul() { return judul; }
    public void setJudul(String judul) { this.judul = judul; }
    public String getIsiPesan() { return isiPesan; }
    public void setIsiPesan(String isiPesan) { this.isiPesan = isiPesan; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<Long> getRecipientIds() { return recipientIds; }
    public void setRecipientIds(List<Long> recipientIds) { this.recipientIds = recipientIds; }
}
