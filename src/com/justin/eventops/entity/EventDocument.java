package com.justin.eventops.entity;

import java.time.LocalDateTime;

public class EventDocument {
    private Long documentId;
    private Long eventId;
    private Long uploaderId;
    private String judulDokumen;
    private String kategoriDokumen;
    private String fileUrl;
    private LocalDateTime uploadedAt;

    public Long getDocumentId() { return documentId; }
    public void setDocumentId(Long documentId) { this.documentId = documentId; }
    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    public Long getUploaderId() { return uploaderId; }
    public void setUploaderId(Long uploaderId) { this.uploaderId = uploaderId; }
    public String getJudulDokumen() { return judulDokumen; }
    public void setJudulDokumen(String judulDokumen) { this.judulDokumen = judulDokumen; }
    public String getKategoriDokumen() { return kategoriDokumen; }
    public void setKategoriDokumen(String kategoriDokumen) { this.kategoriDokumen = kategoriDokumen; }
    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }
}
