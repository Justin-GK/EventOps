package com.justin.eventops.dao;

import com.justin.eventops.entity.Attendance;
import com.justin.eventops.util.MySQLUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class AttendanceDao implements DaoService<Attendance, Long> {
    @Override
    public Long insert(Attendance a) throws SQLException {
        String sql = """
                INSERT INTO attendances (event_id, crew_id, tanggal_kehadiran, waktu_check_in, status_kehadiran, catatan)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, a.getEventId());
            ps.setLong(2, a.getCrewId());
            ps.setDate(3, java.sql.Date.valueOf(a.getTanggalKehadiran()));
            ps.setTimestamp(4, a.getWaktuCheckIn() == null ? null : Timestamp.valueOf(a.getWaktuCheckIn()));
            ps.setString(5, a.getStatusKehadiran());
            ps.setString(6, a.getCatatan());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getLong(1) : null;
            }
        }
    }

    public boolean checkOut(Long attendanceId, LocalDateTime outTime) throws SQLException {
        String sql = "UPDATE attendances SET waktu_check_out=? WHERE attendance_id=?";
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(outTime));
            ps.setLong(2, attendanceId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean existsForEventCrewDate(Long eventId, Long crewId, java.time.LocalDate date) throws SQLException {
        String sql = "SELECT 1 FROM attendances WHERE event_id=? AND crew_id=? AND tanggal_kehadiran=? LIMIT 1";
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setLong(2, crewId);
            ps.setDate(3, java.sql.Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override public boolean update(Attendance a) throws SQLException { return false; }
    @Override public boolean deleteById(Long id) throws SQLException { return false; }
    @Override public Optional<Attendance> findById(Long id) throws SQLException { return Optional.empty(); }

    @Override
    public List<Attendance> findAll() throws SQLException {
        List<Attendance> list = new ArrayList<>();
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM attendances ORDER BY attendance_id DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Attendance a = new Attendance();
                a.setAttendanceId(rs.getLong("attendance_id"));
                a.setEventId(rs.getLong("event_id"));
                a.setCrewId(rs.getLong("crew_id"));
                a.setTanggalKehadiran(rs.getDate("tanggal_kehadiran").toLocalDate());
                Timestamp in = rs.getTimestamp("waktu_check_in");
                Timestamp out = rs.getTimestamp("waktu_check_out");
                if (in != null) a.setWaktuCheckIn(in.toLocalDateTime());
                if (out != null) a.setWaktuCheckOut(out.toLocalDateTime());
                a.setStatusKehadiran(rs.getString("status_kehadiran"));
                a.setCatatan(rs.getString("catatan"));
                list.add(a);
            }
        }
        return list;
    }
}
