package com.justin.eventops.service;

import com.justin.eventops.dao.AuditLogDao;
import com.justin.eventops.dao.UserDao;
import com.justin.eventops.entity.AuditLog;
import com.justin.eventops.entity.User;
import com.justin.eventops.util.PasswordUtil;
import com.justin.eventops.util.SessionManager;

import java.sql.SQLException;
import java.util.Optional;

public class AuthService {
    private final UserDao userDao = new UserDao();
    private final AuditLogDao auditLogDao = new AuditLogDao();

    public User login(String email, String plainPassword) throws SQLException {
        Optional<User> opt = userDao.findByEmail(email.trim());
        if (opt.isEmpty()) return null;

        User user = opt.get();
        if (!user.isStatusAktif()) {
            throw new IllegalStateException("Akun tidak aktif.");
        }
        if (!PasswordUtil.verifyPassword(plainPassword, user.getPasswordHash())) {
            return null;
        }

        SessionManager.setCurrentUser(user);
        AuditLog log = new AuditLog();
        log.setUserId(user.getUserId());
        log.setDeskripsi("Login berhasil: " + user.getEmail());
        auditLogDao.insert(log);
        return user;
    }
}