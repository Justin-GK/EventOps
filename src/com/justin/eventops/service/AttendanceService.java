package com.justin.eventops.service;

import com.justin.eventops.dao.AttendanceDao;
import com.justin.eventops.dao.AuditLogDao;
import com.justin.eventops.entity.Attendance;
import com.justin.eventops.entity.AuditLog;
import com.justin.eventops.util.SessionManager;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class AttendanceService {
    private final AttendanceDao attendanceDao = new AttendanceDao();
    private final AuditLogDao auditDao = new AuditLogDao();

    public List<Attendance> getAll() throws SQLException { return attendanceDao.findAll(); }

    public Long checkIn(Long eventId, String catatan) throws SQLException {
        if (eventId == null) throw new IllegalArgumentException("Event wajib dipilih untuk absensi.");
        var user = SessionManager.getCurrentUser();
        if (user == null) throw new IllegalStateException("Belum login.");

        LocalDate today = LocalDate.now();
        if (attendanceDao.existsForEventCrewDate(eventId, user.getUserId(), today)) {
            throw new IllegalStateException("Sudah absen pada event ini untuk tanggal " + today);
        }

        Attendance a = new Attendance();
        a.setEventId(eventId);
        a.setCrewId(user.getUserId());
        a.setTanggalKehadiran(today);
        a.setWaktuCheckIn(LocalDateTime.now());
        a.setStatusKehadiran("HADIR");
        a.setCatatan(catatan);

        Long id = attendanceDao.insert(a);
        AuditLog log = new AuditLog();
        log.setUserId(user.getUserId());
        log.setDeskripsi("Check-in eventId=" + eventId + " tanggal=" + today);
        auditDao.insert(log);
        return id;
    }

    public boolean checkOut(Long attendanceId) throws SQLException {
        return attendanceDao.checkOut(attendanceId, LocalDateTime.now());
    }
}
