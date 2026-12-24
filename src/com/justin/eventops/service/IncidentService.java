package com.justin.eventops.service;

import com.justin.eventops.dao.AuditLogDao;
import com.justin.eventops.dao.IncidentDao;
import com.justin.eventops.entity.AuditLog;
import com.justin.eventops.entity.Incident;
import com.justin.eventops.util.FileStorageUtil;
import com.justin.eventops.util.SessionManager;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class IncidentService {
    private final IncidentDao incidentDao = new IncidentDao();
    private final AuditLogDao auditDao = new AuditLogDao();

    public List<Incident> getAll() throws SQLException { return incidentDao.findAll(); }

    public Long reportIncident(Long eventId, Long zoneId, String judul, String deskripsi, String severity, File buktiFile)
            throws SQLException, IOException {
        if (eventId == null) throw new IllegalArgumentException("Event wajib dipilih untuk incident.");
        var user = SessionManager.getCurrentUser();
        if (user == null) throw new IllegalStateException("Belum login.");

        String buktiPath = (buktiFile != null) ? FileStorageUtil.saveFile(buktiFile, "incidents") : null;

        Incident inc = new Incident();
        inc.setEventId(eventId);
        inc.setZoneId(zoneId);
        inc.setPelaporId(user.getUserId());
        inc.setJudulIncident(judul);
        inc.setDeskripsi(deskripsi);
        inc.setSeverity(severity);
        inc.setStatusIncident("OPEN");
        inc.setBuktiUrl(buktiPath);
        inc.setWaktuKejadian(LocalDateTime.now());
        inc.setRiwayatPenanganan("[" + LocalDateTime.now() + "] Dibuka oleh " + user.getNamaLengkap() + "\n");

        Long id = incidentDao.insert(inc);
        AuditLog log = new AuditLog();
        log.setUserId(user.getUserId());
        log.setDeskripsi("Lapor incident #" + id + " eventId=" + eventId + " severity=" + severity);
        auditDao.insert(log);
        return id;
    }

    public boolean updateStatus(Long incidentId, String status, String catatan, Long picId) throws SQLException {
        var user = SessionManager.getCurrentUser();
        String append = "[" + LocalDateTime.now() + "] " + status + " - " + catatan + "\n";
        boolean ok = incidentDao.updateStatusAndHistory(incidentId, status, append, picId);
        if (ok && user != null) {
            AuditLog log = new AuditLog();
            log.setUserId(user.getUserId());
            log.setDeskripsi("Update incident #" + incidentId + " -> " + status);
            auditDao.insert(log);
        }
        return ok;
    }
}
