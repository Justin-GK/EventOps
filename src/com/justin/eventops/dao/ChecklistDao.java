package com.justin.eventops.dao;

import com.justin.eventops.entity.ChecklistRecord;
import com.justin.eventops.util.MySQLUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class ChecklistDao implements DaoService<ChecklistRecord, Long> {
    @Override
    public Long insert(ChecklistRecord r) throws SQLException {
        String sql = """
                INSERT INTO checklist_records
                (event_id, zone_id, pic_user_id, pemeriksa_id, judul_checklist, kategori_checklist, nama_item, status_pemeriksaan, catatan_hasil, checked_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, r.getEventId());
            if (r.getZoneId() == null) ps.setNull(2, Types.BIGINT); else ps.setLong(2, r.getZoneId());
            if (r.getPicUserId() == null) ps.setNull(3, Types.BIGINT); else ps.setLong(3, r.getPicUserId());
            if (r.getPemeriksaId() == null) ps.setNull(4, Types.BIGINT); else ps.setLong(4, r.getPemeriksaId());
            ps.setString(5, r.getJudulChecklist());
            ps.setString(6, r.getKategoriChecklist());
            ps.setString(7, r.getNamaItem());
            ps.setString(8, r.getStatusPemeriksaan());
            ps.setString(9, r.getCatatanHasil());
            if (r.getCheckedAt() == null) ps.setNull(10, Types.TIMESTAMP);
            else ps.setTimestamp(10, Timestamp.valueOf(r.getCheckedAt()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getLong(1) : null;
            }
        }
    }

    @Override
    public boolean update(ChecklistRecord r) throws SQLException {
        String sql = """
                UPDATE checklist_records
                SET status_pemeriksaan=?, catatan_hasil=?, pemeriksa_id=?, checked_at=?
                WHERE checklist_item_id=?
                """;
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getStatusPemeriksaan());
            ps.setString(2, r.getCatatanHasil());
            if (r.getPemeriksaId() == null) ps.setNull(3, Types.BIGINT); else ps.setLong(3, r.getPemeriksaId());
            ps.setTimestamp(4, r.getCheckedAt() == null ? Timestamp.valueOf(LocalDateTime.now()) : Timestamp.valueOf(r.getCheckedAt()));
            ps.setLong(5, r.getChecklistItemId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteById(Long id) throws SQLException {
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM checklist_records WHERE checklist_item_id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<ChecklistRecord> findById(Long id) throws SQLException {
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM checklist_records WHERE checklist_item_id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<ChecklistRecord> findAll() throws SQLException {
        List<ChecklistRecord> list = new ArrayList<>();
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM checklist_records ORDER BY checklist_item_id DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private ChecklistRecord map(ResultSet rs) throws SQLException {
        ChecklistRecord r = new ChecklistRecord();
        r.setChecklistItemId(rs.getLong("checklist_item_id"));
        r.setEventId(rs.getLong("event_id"));
        long z = rs.getLong("zone_id"); r.setZoneId(rs.wasNull() ? null : z);
        long pic = rs.getLong("pic_user_id"); r.setPicUserId(rs.wasNull() ? null : pic);
        long chk = rs.getLong("pemeriksa_id"); r.setPemeriksaId(rs.wasNull() ? null : chk);
        r.setJudulChecklist(rs.getString("judul_checklist"));
        r.setKategoriChecklist(rs.getString("kategori_checklist"));
        r.setNamaItem(rs.getString("nama_item"));
        r.setStatusPemeriksaan(rs.getString("status_pemeriksaan"));
        r.setCatatanHasil(rs.getString("catatan_hasil"));
        Timestamp ts = rs.getTimestamp("checked_at");
        if (ts != null) r.setCheckedAt(ts.toLocalDateTime());
        return r;
    }
}
