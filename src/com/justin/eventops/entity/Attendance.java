package com.justin.eventops.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Attendance {
    private Long attendanceId;
    private Long eventId;
    private Long crewId;
    private LocalDate tanggalKehadiran;
    private LocalDateTime waktuCheckIn;
    private LocalDateTime waktuCheckOut;
    private String statusKehadiran;
    private String catatan;

    public Long getAttendanceId() { return attendanceId; }
    public void setAttendanceId(Long attendanceId) { this.attendanceId = attendanceId; }
    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    public Long getCrewId() { return crewId; }
    public void setCrewId(Long crewId) { this.crewId = crewId; }
    public LocalDate getTanggalKehadiran() { return tanggalKehadiran; }
    public void setTanggalKehadiran(LocalDate tanggalKehadiran) { this.tanggalKehadiran = tanggalKehadiran; }
    public LocalDateTime getWaktuCheckIn() { return waktuCheckIn; }
    public void setWaktuCheckIn(LocalDateTime waktuCheckIn) { this.waktuCheckIn = waktuCheckIn; }
    public LocalDateTime getWaktuCheckOut() { return waktuCheckOut; }
    public void setWaktuCheckOut(LocalDateTime waktuCheckOut) { this.waktuCheckOut = waktuCheckOut; }
    public String getStatusKehadiran() { return statusKehadiran; }
    public void setStatusKehadiran(String statusKehadiran) { this.statusKehadiran = statusKehadiran; }
    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }
}
