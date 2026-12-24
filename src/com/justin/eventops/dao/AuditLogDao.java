package com.justin.eventops.dao;

import com.justin.eventops.entity.AuditLog;
import com.justin.eventops.util.MySQLUtil;

import java.sql.*;
import java.util.*;

public class AuditLogDao implements DaoService<AuditLog, Long> {
    @Override
    public Long insert(AuditLog e) throws SQLException {
        String sql = "INSERT INTO audit_logs (user_id, deskripsi) VALUES (?, ?)";
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (e.getUserId() == null) ps.setNull(1, Types.BIGINT);
            else ps.setLong(1, e.getUserId());
            ps.setString(2, e.getDeskripsi());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getLong(1) : null;
            }
        }
    }

    @Override public boolean update(AuditLog e) throws SQLException { return false; }
    @Override public boolean deleteById(Long id) throws SQLException { return false; }
    @Override public Optional<AuditLog> findById(Long id) throws SQLException { return Optional.empty(); }

    @Override
    public List<AuditLog> findAll() throws SQLException {
        String sql = "SELECT log_id, user_id, deskripsi, created_at FROM audit_logs ORDER BY log_id DESC LIMIT 500";
        List<AuditLog> list = new ArrayList<>();
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                AuditLog a = new AuditLog();
                a.setLogId(rs.getLong("log_id"));
                long uid = rs.getLong("user_id");
                a.setUserId(rs.wasNull() ? null : uid);
                a.setDeskripsi(rs.getString("deskripsi"));
                Timestamp ts = rs.getTimestamp("created_at");
                if (ts != null) a.setCreatedAt(ts.toLocalDateTime());
                list.add(a);
            }
        }
        return list;
    }
}
