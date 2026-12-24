package com.justin.eventops.dao;

import com.justin.eventops.entity.Incident;
import com.justin.eventops.util.MySQLUtil;

import java.sql.*;
import java.util.*;

public class IncidentDao implements DaoService<Incident, Long> {
    @Override
    public Long insert(Incident inc) throws SQLException {
        String sql = """
                INSERT INTO incidents (event_id, zone_id, pelapor_id, pic_id, judul_incident, deskripsi, severity, status_incident, bukti_url, riwayat_penanganan, waktu_kejadian)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, inc.getEventId());
            if (inc.getZoneId() == null) ps.setNull(2, Types.BIGINT); else ps.setLong(2, inc.getZoneId());
            ps.setLong(3, inc.getPelaporId());
            if (inc.getPicId() == null) ps.setNull(4, Types.BIGINT); else ps.setLong(4, inc.getPicId());
            ps.setString(5, inc.getJudulIncident());
            ps.setString(6, inc.getDeskripsi());
            ps.setString(7, inc.getSeverity());
            ps.setString(8, inc.getStatusIncident());
            ps.setString(9, inc.getBuktiUrl());
            ps.setString(10, inc.getRiwayatPenanganan());
            ps.setTimestamp(11, Timestamp.valueOf(inc.getWaktuKejadian()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getLong(1) : null;
            }
        }
    }

    public boolean updateStatusAndHistory(Long incidentId, String status, String historyAppend, Long picId) throws SQLException {
        String sql = """
                UPDATE incidents
                SET status_incident=?, pic_id=COALESCE(?, pic_id),
                    riwayat_penanganan=CONCAT(COALESCE(riwayat_penanganan, ''), ?)
                WHERE incident_id=?
                """;
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            if (picId == null) ps.setNull(2, Types.BIGINT); else ps.setLong(2, picId);
            ps.setString(3, historyAppend);
            ps.setLong(4, incidentId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override public boolean update(Incident inc) throws SQLException { return false; }
    @Override public boolean deleteById(Long id) throws SQLException { return false; }
    @Override public Optional<Incident> findById(Long id) throws SQLException { return Optional.empty(); }

    @Override
    public List<Incident> findAll() throws SQLException {
        List<Incident> list = new ArrayList<>();
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM incidents ORDER BY waktu_kejadian DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Incident inc = new Incident();
                inc.setIncidentId(rs.getLong("incident_id"));
                inc.setEventId(rs.getLong("event_id"));
                long z = rs.getLong("zone_id"); inc.setZoneId(rs.wasNull() ? null : z);
                inc.setPelaporId(rs.getLong("pelapor_id"));
                long p = rs.getLong("pic_id"); inc.setPicId(rs.wasNull() ? null : p);
                inc.setJudulIncident(rs.getString("judul_incident"));
                inc.setDeskripsi(rs.getString("deskripsi"));
                inc.setSeverity(rs.getString("severity"));
                inc.setStatusIncident(rs.getString("status_incident"));
                inc.setBuktiUrl(rs.getString("bukti_url"));
                inc.setRiwayatPenanganan(rs.getString("riwayat_penanganan"));
                inc.setWaktuKejadian(rs.getTimestamp("waktu_kejadian").toLocalDateTime());
                list.add(inc);
            }
        }
        return list;
    }
}
