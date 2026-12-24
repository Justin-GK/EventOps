package com.justin.eventops.dao;

import com.justin.eventops.entity.Notification;
import com.justin.eventops.util.MySQLUtil;

import java.sql.*;
import java.util.*;

public class NotificationDao implements DaoService<Notification, Long> {
    @Override
    public Long insert(Notification n) throws SQLException {
        String sql = """
                INSERT INTO notifications (event_id, pengirim_id, tipe_pesan, judul, isi_pesan)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection c = MySQLUtil.createConnection()) {
            c.setAutoCommit(false);
            try {
                long notifId;
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    if (n.getEventId() == null) ps.setNull(1, Types.BIGINT); else ps.setLong(1, n.getEventId());
                    ps.setLong(2, n.getPengirimId());
                    ps.setString(3, n.getTipePesan());
                    ps.setString(4, n.getJudul());
                    ps.setString(5, n.getIsiPesan());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("Gagal mengambil notification_id baru.");
                        notifId = rs.getLong(1);
                    }
                }
                if (n.getRecipientIds() != null && !n.getRecipientIds().isEmpty()) {
                    try (PreparedStatement rec = c.prepareStatement(
                            "INSERT IGNORE INTO notification_recipients (notification_id, user_id) VALUES (?, ?)")) {
                        for (Long uid : n.getRecipientIds()) {
                            rec.setLong(1, notifId);
                            rec.setLong(2, uid);
                            rec.addBatch();
                        }
                        rec.executeBatch();
                    }
                }
                c.commit();
                n.setNotificationId(notifId);
                return notifId;
            } catch (Exception ex) {
                c.rollback();
                if (ex instanceof SQLException sqlEx) throw sqlEx;
                throw new SQLException(ex.getMessage(), ex);
            }
        }
    }

    public boolean markAsRead(Long notificationId, Long userId) throws SQLException {
        String sql = """
                INSERT INTO notification_recipients (notification_id, user_id, is_read, read_at)
                VALUES (?, ?, 1, NOW())
                ON DUPLICATE KEY UPDATE is_read=1, read_at=NOW()
                """;
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, notificationId);
            ps.setLong(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isReadByUser(Long notificationId, Long userId) throws SQLException {
        String sql = "SELECT is_read FROM notification_recipients WHERE notification_id=? AND user_id=?";
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, notificationId);
            ps.setLong(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean("is_read");
            }
        }
    }

    @Override public boolean update(Notification n) throws SQLException { return false; }

    @Override
    public boolean deleteById(Long id) throws SQLException {
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM notifications WHERE notification_id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Notification> findById(Long id) throws SQLException {
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM notifications WHERE notification_id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Notification> findAll() throws SQLException {
        List<Notification> list = new ArrayList<>();
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM notifications ORDER BY created_at DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private Notification map(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setNotificationId(rs.getLong("notification_id"));
        long ev = rs.getLong("event_id"); n.setEventId(rs.wasNull() ? null : ev);
        n.setPengirimId(rs.getLong("pengirim_id"));
        n.setTipePesan(rs.getString("tipe_pesan"));
        n.setJudul(rs.getString("judul"));
        n.setIsiPesan(rs.getString("isi_pesan"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) n.setCreatedAt(ts.toLocalDateTime());
        return n;
    }
}
