package com.justin.eventops.dao;

import com.justin.eventops.entity.Task;
import com.justin.eventops.util.MySQLUtil;

import java.sql.*;
import java.util.*;

public class TaskDao implements DaoService<Task, Long> {
    @Override
    public Long insert(Task t) throws SQLException {
        String sql = """
                INSERT INTO tasks (event_id, zone_id, creator_id, judul_task, deskripsi, prioritas, deadline, status_task)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = MySQLUtil.createConnection()) {
            c.setAutoCommit(false);
            try {
                long taskId;
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, t.getEventId());
                    if (t.getZoneId() == null) ps.setNull(2, Types.BIGINT); else ps.setLong(2, t.getZoneId());
                    ps.setLong(3, t.getCreatorId());
                    ps.setString(4, t.getJudulTask());
                    ps.setString(5, t.getDeskripsi());
                    ps.setString(6, t.getPrioritas());
                    if (t.getDeadline() == null) ps.setNull(7, Types.TIMESTAMP);
                    else ps.setTimestamp(7, Timestamp.valueOf(t.getDeadline()));
                    ps.setString(8, t.getStatusTask());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("Gagal mengambil task_id baru.");
                        taskId = rs.getLong(1);
                    }
                }
                replaceAssignees(c, taskId, t.getAssignedCrewIds());
                c.commit();
                t.setTaskId(taskId);
                return taskId;
            } catch (Exception ex) {
                c.rollback();
                if (ex instanceof SQLException sqlEx) throw sqlEx;
                throw new SQLException(ex.getMessage(), ex);
            }
        }
    }

    public boolean updateStatus(Long taskId, String status) throws SQLException {
        String sql = "UPDATE tasks SET status_task=? WHERE task_id=?";
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, taskId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(Task t) throws SQLException {
        String sql = """
                UPDATE tasks SET judul_task=?, deskripsi=?, prioritas=?, deadline=?, status_task=?
                WHERE task_id=?
                """;
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getJudulTask());
            ps.setString(2, t.getDeskripsi());
            ps.setString(3, t.getPrioritas());
            if (t.getDeadline() == null) ps.setNull(4, Types.TIMESTAMP);
            else ps.setTimestamp(4, Timestamp.valueOf(t.getDeadline()));
            ps.setString(5, t.getStatusTask());
            ps.setLong(6, t.getTaskId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteById(Long id) throws SQLException {
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM tasks WHERE task_id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Task> findById(Long id) throws SQLException {
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM tasks WHERE task_id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                Task t = map(rs);
                t.setAssignedCrewIds(loadAssignees(c, t.getTaskId()));
                return Optional.of(t);
            }
        }
    }

    @Override
    public List<Task> findAll() throws SQLException {
        List<Task> list = new ArrayList<>();
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM tasks ORDER BY task_id DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Task t = map(rs);
                t.setAssignedCrewIds(loadAssignees(c, t.getTaskId()));
                list.add(t);
            }
        }
        return list;
    }

    private void replaceAssignees(Connection c, Long taskId, List<Long> ids) throws SQLException {
        try (PreparedStatement del = c.prepareStatement("DELETE FROM task_assignees WHERE task_id=?")) {
            del.setLong(1, taskId);
            del.executeUpdate();
        }
        if (ids == null || ids.isEmpty()) return;
        try (PreparedStatement ins = c.prepareStatement("INSERT IGNORE INTO task_assignees (task_id, user_id) VALUES (?, ?)")) {
            for (Long uid : ids) {
                ins.setLong(1, taskId);
                ins.setLong(2, uid);
                ins.addBatch();
            }
            ins.executeBatch();
        }
    }

    private List<Long> loadAssignees(Connection c, Long taskId) throws SQLException {
        List<Long> ids = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT user_id FROM task_assignees WHERE task_id=?")) {
            ps.setLong(1, taskId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getLong("user_id"));
            }
        }
        return ids;
    }

    private Task map(ResultSet rs) throws SQLException {
        Task t = new Task();
        t.setTaskId(rs.getLong("task_id"));
        t.setEventId(rs.getLong("event_id"));
        long z = rs.getLong("zone_id"); t.setZoneId(rs.wasNull() ? null : z);
        t.setCreatorId(rs.getLong("creator_id"));
        t.setJudulTask(rs.getString("judul_task"));
        t.setDeskripsi(rs.getString("deskripsi"));
        t.setPrioritas(rs.getString("prioritas"));
        Timestamp dl = rs.getTimestamp("deadline");
        if (dl != null) t.setDeadline(dl.toLocalDateTime());
        t.setStatusTask(rs.getString("status_task"));
        return t;
    }
}
