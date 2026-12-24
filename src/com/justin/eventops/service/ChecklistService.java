package com.justin.eventops.service;

import com.justin.eventops.dao.ChecklistDao;
import com.justin.eventops.entity.ChecklistRecord;
import com.justin.eventops.util.SessionManager;
import com.justin.eventops.util.ValidationUtil;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class ChecklistService {
    private final ChecklistDao checklistDao = new ChecklistDao();
    private final AuditService auditService = new AuditService();

    public List<ChecklistRecord> getAll() throws SQLException {
        return checklistDao.findAll();
    }

    public Long addItem(Long eventId, String judulChecklist, String kategori, String namaItem, String status) throws SQLException {
        if (eventId == null) throw new IllegalArgumentException("Event wajib dipilih.");
        ValidationUtil.requireNonBlank(namaItem, "Nama item checklist");
        var user = SessionManager.getCurrentUser();
        if (user == null) throw new IllegalStateException("Belum login.");

        ChecklistRecord r = new ChecklistRecord();
        r.setEventId(eventId);
        r.setPicUserId(user.getUserId());
        r.setJudulChecklist(judulChecklist == null || judulChecklist.isBlank() ? "Checklist Operasional" : judulChecklist.trim());
        r.setKategoriChecklist(kategori == null || kategori.isBlank() ? "UMUM" : kategori.trim());
        r.setNamaItem(namaItem.trim());
        r.setStatusPemeriksaan(status == null || status.isBlank() ? "PENDING" : status);

        Long id = checklistDao.insert(r);
        auditService.record("Tambah checklist #" + id + " eventId=" + eventId + " item=" + r.getNamaItem());
        return id;
    }

    public boolean updateResult(Long checklistItemId, String status, String catatanHasil) throws SQLException {
        var user = SessionManager.getCurrentUser();
        if (user == null) throw new IllegalStateException("Belum login.");

        ChecklistRecord r = new ChecklistRecord();
        r.setChecklistItemId(checklistItemId);
        r.setStatusPemeriksaan(status);
        r.setCatatanHasil(catatanHasil);
        r.setPemeriksaId(user.getUserId());
        r.setCheckedAt(LocalDateTime.now());

        boolean ok = checklistDao.update(r);
        if (ok) auditService.record("Update checklist #" + checklistItemId + " -> " + status);
        return ok;
    }
}
