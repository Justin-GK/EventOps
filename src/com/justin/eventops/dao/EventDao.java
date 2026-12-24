package com.justin.eventops.dao;

import com.justin.eventops.entity.Event;
import com.justin.eventops.util.MySQLUtil;

import java.sql.*;
import java.util.*;

public class EventDao implements DaoService<Event, Long> {
    @Override
    public Long insert(Event e) throws SQLException {
        String sql = """
                INSERT INTO events (creator_id, nama_event, deskripsi, lokasi_utama, tanggal_mulai, tanggal_selesai, status_event)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, e.getCreatorId());
            ps.setString(2, e.getNamaEvent());
            ps.setString(3, e.getDeskripsi());
            ps.setString(4, e.getLokasiUtama());
            ps.setTimestamp(5, Timestamp.valueOf(e.getTanggalMulai()));
            ps.setTimestamp(6, Timestamp.valueOf(e.getTanggalSelesai()));
            ps.setString(7, e.getStatusEvent());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getLong(1) : null;
            }
        }
    }

    @Override
    public boolean update(Event e) throws SQLException {
        String sql = """
                UPDATE events SET nama_event=?, deskripsi=?, lokasi_utama=?, tanggal_mulai=?, tanggal_selesai=?, status_event=?
                WHERE event_id=?
                """;
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, e.getNamaEvent());
            ps.setString(2, e.getDeskripsi());
            ps.setString(3, e.getLokasiUtama());
            ps.setTimestamp(4, Timestamp.valueOf(e.getTanggalMulai()));
            ps.setTimestamp(5, Timestamp.valueOf(e.getTanggalSelesai()));
            ps.setString(6, e.getStatusEvent());
            ps.setLong(7, e.getEventId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteById(Long id) throws SQLException {
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM events WHERE event_id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Event> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM events WHERE event_id=?";
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Event> findAll() throws SQLException {
        List<Event> out = new ArrayList<>();
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM events ORDER BY tanggal_mulai DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(map(rs));
        }
        return out;
    }

    private Event map(ResultSet rs) throws SQLException {
        Event e = new Event();
        e.setEventId(rs.getLong("event_id"));
        e.setCreatorId(rs.getLong("creator_id"));
        e.setNamaEvent(rs.getString("nama_event"));
        e.setDeskripsi(rs.getString("deskripsi"));
        e.setLokasiUtama(rs.getString("lokasi_utama"));
        e.setTanggalMulai(rs.getTimestamp("tanggal_mulai").toLocalDateTime());
        e.setTanggalSelesai(rs.getTimestamp("tanggal_selesai").toLocalDateTime());
        e.setStatusEvent(rs.getString("status_event"));
        return e;
    }
}
