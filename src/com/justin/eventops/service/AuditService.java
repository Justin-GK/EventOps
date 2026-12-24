package com.justin.eventops.service;

import com.justin.eventops.dao.AuditLogDao;
import com.justin.eventops.entity.AuditLog;
import com.justin.eventops.util.SessionManager;

import java.sql.SQLException;
import java.util.List;

public class AuditService {
    private final AuditLogDao auditLogDao = new AuditLogDao();

    public List<AuditLog> getAll() throws SQLException {
        return auditLogDao.findAll();
    }

    public void record(String deskripsi) throws SQLException {
        AuditLog log = new AuditLog();
        var user = SessionManager.getCurrentUser();
        log.setUserId(user != null ? user.getUserId() : null);
        log.setDeskripsi(deskripsi);
        auditLogDao.insert(log);
    }
}
