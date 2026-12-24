package com.justin.eventops.dao;

import com.justin.eventops.entity.Runsheet;
import com.justin.eventops.util.MySQLUtil;

import java.sql.*;
import java.util.*;

public class RunsheetDao implements DaoService<Runsheet, Long> {
    @Override
    public Long insert(Runsheet r) throws SQLException {
        String sql = """
                INSERT INTO runsheets
                (event_id, zone_id, pic_user_id, urutan_agenda, nama_kegiatan, deskripsi_kegiatan, waktu_mulai, waktu_selesai, status_agenda)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, r.getEventId());
            if (r.getZoneId() == null) ps.setNull(2, Types.BIGINT); else ps.setLong(2, r.getZoneId());
            if (r.getPicUserId() == null) ps.setNull(3, Types.BIGINT); else ps.setLong(3, r.getPicUserId());
            ps.setInt(4, r.getUrutanAgenda());
            ps.setString(5, r.getNamaKegiatan());
            ps.setString(6, r.getDeskripsiKegiatan());
            ps.setTimestamp(7, Timestamp.valueOf(r.getWaktuMulai()));
            ps.setTimestamp(8, Timestamp.valueOf(r.getWaktuSelesai()));
            ps.setString(9, r.getStatusAgenda());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getLong(1) : null;
            }
        }
    }

    @Override
    public boolean update(Runsheet r) throws SQLException {
        String sql = """
                UPDATE runsheets
                SET urutan_agenda=?, nama_kegiatan=?, deskripsi_kegiatan=?, waktu_mulai=?, waktu_selesai=?, status_agenda=?
                WHERE runsheet_id=?
                """;
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, r.getUrutanAgenda());
            ps.setString(2, r.getNamaKegiatan());
            ps.setString(3, r.getDeskripsiKegiatan());
            ps.setTimestamp(4, Timestamp.valueOf(r.getWaktuMulai()));
            ps.setTimestamp(5, Timestamp.valueOf(r.getWaktuSelesai()));
            ps.setString(6, r.getStatusAgenda());
            ps.setLong(7, r.getRunsheetId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteById(Long id) throws SQLException {
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM runsheets WHERE runsheet_id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Runsheet> findById(Long id) throws SQLException {
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM runsheets WHERE runsheet_id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Runsheet> findAll() throws SQLException {
        List<Runsheet> list = new ArrayList<>();
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM runsheets ORDER BY event_id DESC, urutan_agenda ASC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private Runsheet map(ResultSet rs) throws SQLException {
        Runsheet r = new Runsheet();
        r.setRunsheetId(rs.getLong("runsheet_id"));
        r.setEventId(rs.getLong("event_id"));
        long z = rs.getLong("zone_id"); r.setZoneId(rs.wasNull() ? null : z);
        long pic = rs.getLong("pic_user_id"); r.setPicUserId(rs.wasNull() ? null : pic);
        r.setUrutanAgenda(rs.getInt("urutan_agenda"));
        r.setNamaKegiatan(rs.getString("nama_kegiatan"));
        r.setDeskripsiKegiatan(rs.getString("deskripsi_kegiatan"));
        r.setWaktuMulai(rs.getTimestamp("waktu_mulai").toLocalDateTime());
        r.setWaktuSelesai(rs.getTimestamp("waktu_selesai").toLocalDateTime());
        r.setStatusAgenda(rs.getString("status_agenda"));
        return r;
    }
}
