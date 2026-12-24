package com.justin.eventops.service;

import com.justin.eventops.dao.AuditLogDao;
import com.justin.eventops.entity.AuditLog;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;

public class ReportService {
    private final AuditLogDao auditLogDao = new AuditLogDao();

    public void exportAuditLogsCsv(File targetFile) throws SQLException, IOException {
        List<AuditLog> logs = auditLogDao.findAll();
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(targetFile), StandardCharsets.UTF_8))) {
            bw.write("log_id,user_id,created_at,deskripsi");
            bw.newLine();
            for (AuditLog l : logs) {
                bw.write(l.getLogId() + ","
                        + (l.getUserId() == null ? "" : l.getUserId()) + ","
                        + csvEscape(String.valueOf(l.getCreatedAt())) + ","
                        + csvEscape(l.getDeskripsi()));
                bw.newLine();
            }
        }
    }

    private String csvEscape(String v) {
        if (v == null) return "\"\"";
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }
}
