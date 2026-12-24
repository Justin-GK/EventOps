package com.justin.eventops.service;

import com.justin.eventops.dao.TaskDao;
import com.justin.eventops.entity.Task;
import com.justin.eventops.util.SessionManager;
import com.justin.eventops.util.ValidationUtil;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class TaskService {
    private final TaskDao taskDao = new TaskDao();
    private final AuditService auditService = new AuditService();

    public List<Task> getAll() throws SQLException {
        return taskDao.findAll();
    }

    public Long createTask(Long eventId, String judulTask, String deskripsi, String prioritas,
                           LocalDateTime deadline, String status) throws SQLException {
        var user = SessionManager.getCurrentUser();
        if (user == null || (!SessionManager.isAdmin() && !SessionManager.isCoordinator())) {
            throw new SecurityException("Hanya Admin atau Koordinator yang dapat membuat task.");
        }
        if (eventId == null) throw new IllegalArgumentException("Event wajib dipilih.");
        ValidationUtil.requireNonBlank(judulTask, "Judul task");

        Task t = new Task();
        t.setEventId(eventId);
        t.setCreatorId(user.getUserId());
        t.setJudulTask(judulTask.trim());
        t.setDeskripsi(deskripsi);
        t.setPrioritas(prioritas == null || prioritas.isBlank() ? "MEDIUM" : prioritas);
        t.setDeadline(deadline);
        t.setStatusTask(status == null || status.isBlank() ? "TODO" : status);

        Long id = taskDao.insert(t);
        auditService.record("Buat task #" + id + " eventId=" + eventId + ": " + t.getJudulTask());
        return id;
    }

    public boolean updateStatus(Long taskId, String status) throws SQLException {
        boolean ok = taskDao.updateStatus(taskId, status);
        if (ok) auditService.record("Update status task #" + taskId + " -> " + status);
        return ok;
    }
}
