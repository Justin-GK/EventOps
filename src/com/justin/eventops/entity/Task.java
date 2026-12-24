package com.justin.eventops.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Task {
    private Long taskId;
    private Long eventId;
    private Long zoneId;
    private Long creatorId;
    private String judulTask;
    private String deskripsi;
    private String prioritas;
    private LocalDateTime deadline;
    private String statusTask;
    private List<Long> assignedCrewIds = new ArrayList<>();

    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }
    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    public Long getZoneId() { return zoneId; }
    public void setZoneId(Long zoneId) { this.zoneId = zoneId; }
    public Long getCreatorId() { return creatorId; }
    public void setCreatorId(Long creatorId) { this.creatorId = creatorId; }
    public String getJudulTask() { return judulTask; }
    public void setJudulTask(String judulTask) { this.judulTask = judulTask; }
    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
    public String getPrioritas() { return prioritas; }
    public void setPrioritas(String prioritas) { this.prioritas = prioritas; }
    public LocalDateTime getDeadline() { return deadline; }
    public void setDeadline(LocalDateTime deadline) { this.deadline = deadline; }
    public String getStatusTask() { return statusTask; }
    public void setStatusTask(String statusTask) { this.statusTask = statusTask; }
    public List<Long> getAssignedCrewIds() { return assignedCrewIds; }
    public void setAssignedCrewIds(List<Long> assignedCrewIds) { this.assignedCrewIds = assignedCrewIds; }
}
