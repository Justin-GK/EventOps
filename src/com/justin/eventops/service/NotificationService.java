package com.justin.eventops.service;

import com.justin.eventops.dao.NotificationDao;
import com.justin.eventops.dao.UserDao;
import com.justin.eventops.entity.Notification;
import com.justin.eventops.entity.User;
import com.justin.eventops.util.SessionManager;
import com.justin.eventops.util.ValidationUtil;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NotificationService {
    private final NotificationDao notificationDao = new NotificationDao();
    private final UserDao userDao = new UserDao();
    private final AuditService auditService = new AuditService();

    public List<Notification> getAll() throws SQLException {
        return notificationDao.findAll();
    }

    public Long sendBroadcast(Long eventId, String tipePesan, String judul, String isiPesan) throws SQLException {
        var user = SessionManager.getCurrentUser();
        if (user == null || (!SessionManager.isAdmin() && !SessionManager.isCoordinator())) {
            throw new SecurityException("Hanya Admin atau Koordinator yang dapat mengirim broadcast.");
        }
        ValidationUtil.requireNonBlank(judul, "Judul pesan");
        ValidationUtil.requireNonBlank(isiPesan, "Isi pesan");

        List<Long> recipients = new ArrayList<>();
        for (User u : userDao.findAll()) {
            if (u.isStatusAktif()) recipients.add(u.getUserId());
        }

        Notification n = new Notification();
        n.setEventId(eventId);
        n.setPengirimId(user.getUserId());
        n.setTipePesan(tipePesan == null || tipePesan.isBlank() ? "BROADCAST" : tipePesan);
        n.setJudul(judul.trim());
        n.setIsiPesan(isiPesan.trim());
        n.setRecipientIds(recipients);

        Long id = notificationDao.insert(n);
        auditService.record("Kirim notifikasi #" + id + " [" + n.getTipePesan() + "] " + n.getJudul());
        return id;
    }

    public boolean markAsRead(Long notificationId) throws SQLException {
        var user = SessionManager.getCurrentUser();
        if (user == null) throw new IllegalStateException("Belum login.");
        return notificationDao.markAsRead(notificationId, user.getUserId());
    }

    public boolean isReadByCurrentUser(Long notificationId) throws SQLException {
        var user = SessionManager.getCurrentUser();
        if (user == null) return false;
        return notificationDao.isReadByUser(notificationId, user.getUserId());
    }
}
