package com.justin.eventops.dao;

import com.justin.eventops.entity.User;
import com.justin.eventops.util.MySQLUtil;

import java.sql.*;
import java.util.*;

public class UserDao implements DaoService<User, Long> {

    @Override
    public Long insert(User u) throws SQLException {
        String sql = """
                INSERT INTO users (nama_lengkap, email, no_telepon, password_hash, foto_profil, nama_role, status_aktif)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = MySQLUtil.createConnection()) {
            c.setAutoCommit(false);
            try {
                long userId;
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, u.getNamaLengkap());
                    ps.setString(2, u.getEmail());
                    ps.setString(3, u.getNoTelepon());
                    ps.setString(4, u.getPasswordHash());
                    ps.setString(5, u.getFotoProfil());
                    ps.setString(6, u.getNamaRole());
                    ps.setBoolean(7, u.isStatusAktif());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("Gagal mengambil user_id baru.");
                        userId = rs.getLong(1);
                    }
                }
                replacePermissions(c, userId, u.getDaftarPermissions());
                c.commit();
                u.setUserId(userId);
                return userId;
            } catch (Exception ex) {
                c.rollback();
                if (ex instanceof SQLException sqlEx) throw sqlEx;
                throw new SQLException(ex.getMessage(), ex);
            }
        }
    }

    @Override
    public boolean update(User u) throws SQLException {
        String sql = """
                UPDATE users
                SET nama_lengkap=?, email=?, no_telepon=?, foto_profil=?, nama_role=?, status_aktif=?
                WHERE user_id=?
                """;
        try (Connection c = MySQLUtil.createConnection()) {
            c.setAutoCommit(false);
            try {
                int updated;
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, u.getNamaLengkap());
                    ps.setString(2, u.getEmail());
                    ps.setString(3, u.getNoTelepon());
                    ps.setString(4, u.getFotoProfil());
                    ps.setString(5, u.getNamaRole());
                    ps.setBoolean(6, u.isStatusAktif());
                    ps.setLong(7, u.getUserId());
                    updated = ps.executeUpdate();
                }
                replacePermissions(c, u.getUserId(), u.getDaftarPermissions());
                c.commit();
                return updated > 0;
            } catch (Exception ex) {
                c.rollback();
                if (ex instanceof SQLException sqlEx) throw sqlEx;
                throw new SQLException(ex.getMessage(), ex);
            }
        }
    }

    public boolean updatePasswordHash(Long userId, String passwordHash) throws SQLException {
        String sql = "UPDATE users SET password_hash=? WHERE user_id=?";
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setLong(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteById(Long id) throws SQLException {
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE user_id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<User> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM users WHERE user_id=?";
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                User u = map(rs);
                u.setDaftarPermissions(loadPermissions(c, u.getUserId()));
                return Optional.of(u);
            }
        }
    }

    public Optional<User> findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE LOWER(email)=LOWER(?) LIMIT 1";
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                User u = map(rs);
                u.setDaftarPermissions(loadPermissions(c, u.getUserId()));
                return Optional.of(u);
            }
        }
    }

    @Override
    public List<User> findAll() throws SQLException {
        List<User> list = new ArrayList<>();
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM users ORDER BY nama_lengkap");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                User u = map(rs);
                u.setDaftarPermissions(loadPermissions(c, u.getUserId()));
                list.add(u);
            }
        }
        return list;
    }

    private void replacePermissions(Connection c, Long userId, List<String> perms) throws SQLException {
        try (PreparedStatement del = c.prepareStatement("DELETE FROM user_permissions WHERE user_id=?")) {
            del.setLong(1, userId);
            del.executeUpdate();
        }
        if (perms == null || perms.isEmpty()) return;
        String insSql = "INSERT INTO user_permissions (user_id, permission_code) VALUES (?, ?)";
        try (PreparedStatement ins = c.prepareStatement(insSql)) {
            for (String p : perms) {
                if (p == null || p.isBlank()) continue;
                ins.setLong(1, userId);
                ins.setString(2, p.trim());
                ins.addBatch();
            }
            ins.executeBatch();
        }
    }

    private List<String> loadPermissions(Connection c, Long userId) throws SQLException {
        List<String> perms = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT permission_code FROM user_permissions WHERE user_id=? ORDER BY permission_code")) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) perms.add(rs.getString("permission_code"));
            }
        }
        return perms;
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getLong("user_id"));
        u.setNamaLengkap(rs.getString("nama_lengkap"));
        u.setEmail(rs.getString("email"));
        u.setNoTelepon(rs.getString("no_telepon"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setFotoProfil(rs.getString("foto_profil"));
        u.setNamaRole(rs.getString("nama_role"));
        u.setStatusAktif(rs.getBoolean("status_aktif"));
        return u;
    }
}
