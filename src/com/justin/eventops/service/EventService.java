package com.justin.eventops.service;

import com.justin.eventops.dao.EventDao;
import com.justin.eventops.entity.Event;
import com.justin.eventops.util.SessionManager;
import com.justin.eventops.util.ValidationUtil;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class EventService {
    private final EventDao eventDao = new EventDao();
    private final AuditService auditService = new AuditService();

    public List<Event> getAll() throws SQLException {
        return eventDao.findAll();
    }

    public Long createEvent(String namaEvent, String lokasiUtama, String deskripsi,
                            LocalDateTime mulai, LocalDateTime selesai, String status) throws SQLException {
        requireManagerRole();
        ValidationUtil.requireNonBlank(namaEvent, "Nama event");
        ValidationUtil.requireNonBlank(lokasiUtama, "Lokasi utama");
        ValidationUtil.requireDateRange(mulai, selesai);

        var user = SessionManager.getCurrentUser();
        Event e = new Event();
        e.setCreatorId(user.getUserId());
        e.setNamaEvent(namaEvent.trim());
        e.setLokasiUtama(lokasiUtama.trim());
        e.setDeskripsi(deskripsi);
        e.setTanggalMulai(mulai);
        e.setTanggalSelesai(selesai);
        e.setStatusEvent(status == null || status.isBlank() ? "DRAFT" : status);

        Long id = eventDao.insert(e);
        auditService.record("Buat event #" + id + ": " + e.getNamaEvent());
        return id;
    }

    public boolean updateEvent(Event e) throws SQLException {
        requireManagerRole();
        ValidationUtil.requireNonBlank(e.getNamaEvent(), "Nama event");
        ValidationUtil.requireNonBlank(e.getLokasiUtama(), "Lokasi utama");
        ValidationUtil.requireDateRange(e.getTanggalMulai(), e.getTanggalSelesai());

        boolean ok = eventDao.update(e);
        if (ok) auditService.record("Update event #" + e.getEventId() + " -> " + e.getStatusEvent());
        return ok;
    }

    public boolean deleteEvent(Long eventId) throws SQLException {
        requireManagerRole();
        boolean ok = eventDao.deleteById(eventId);
        if (ok) auditService.record("Hapus event #" + eventId);
        return ok;
    }

    private void requireManagerRole() {
        if (SessionManager.getCurrentUser() == null || (!SessionManager.isAdmin() && !SessionManager.isCoordinator())) {
            throw new SecurityException("Hanya Admin atau Koordinator yang dapat mengelola event.");
        }
    }
}
