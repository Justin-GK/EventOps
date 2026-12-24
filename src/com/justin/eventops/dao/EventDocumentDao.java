package com.justin.eventops.dao;

import com.justin.eventops.entity.EventDocument;
import com.justin.eventops.util.MySQLUtil;

import java.sql.*;
import java.util.*;

public class EventDocumentDao implements DaoService<EventDocument, Long> {
    @Override
    public Long insert(EventDocument d) throws SQLException {
        String sql = """
                INSERT INTO event_document (event_id, uploader_id, judul_dokumen, kategori_dokumen, file_url)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, d.getEventId());
            ps.setLong(2, d.getUploaderId());
            ps.setString(3, d.getJudulDokumen());
            ps.setString(4, d.getKategoriDokumen());
            ps.setString(5, d.getFileUrl());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getLong(1) : null;
            }
        }
    }

    @Override
    public boolean update(EventDocument d) throws SQLException {
        String sql = "UPDATE event_document SET judul_dokumen=?, kategori_dokumen=? WHERE document_id=?";
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, d.getJudulDokumen());
            ps.setString(2, d.getKategoriDokumen());
            ps.setLong(3, d.getDocumentId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteById(Long id) throws SQLException {
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM event_document WHERE document_id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<EventDocument> findById(Long id) throws SQLException {
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM event_document WHERE document_id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<EventDocument> findAll() throws SQLException {
        List<EventDocument> list = new ArrayList<>();
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM event_document ORDER BY uploaded_at DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private EventDocument map(ResultSet rs) throws SQLException {
        EventDocument d = new EventDocument();
        d.setDocumentId(rs.getLong("document_id"));
        d.setEventId(rs.getLong("event_id"));
        d.setUploaderId(rs.getLong("uploader_id"));
        d.setJudulDokumen(rs.getString("judul_dokumen"));
        d.setKategoriDokumen(rs.getString("kategori_dokumen"));
        d.setFileUrl(rs.getString("file_url"));
        Timestamp ts = rs.getTimestamp("uploaded_at");
        if (ts != null) d.setUploadedAt(ts.toLocalDateTime());
        return d;
    }
}
