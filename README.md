# EventOps

eventops/
├───lib/
│       mysql-connector-j-x.x.x.jar
├───uploads/
│       documents/
│       incidents/
├───sql/
│       schema.sql
└───src/
    └───com/justin/eventops/
        ├───dao/
        │       AttendanceDao.java
        │       AuditLogDao.java
        │       ChecklistDao.java
        │       DaoService.java
        │       EventDao.java
        │       EventDocumentDao.java
        │       IncidentDao.java
        │       InventoryItemDao.java
        │       InventoryLoanDao.java
        │       NotificationDao.java
        │       RunsheetDao.java
        │       TaskDao.java
        │       UserDao.java
        ├───entity/
        │       Attendance.java
        │       AuditLog.java
        │       ChecklistRecord.java
        │       Event.java
        │       EventDocument.java
        │       Incident.java
        │       InventoryItem.java
        │       InventoryLoanTransaction.java
        │       Notification.java
        │       Runsheet.java
        │       Task.java
        │       User.java
        ├───service/
        │       AttendanceService.java
        │       AuditService.java
        │       AuthService.java
        │       ChecklistService.java
        │       EventService.java
        │       IncidentService.java
        │       InventoryService.java
        │       NotificationService.java
        │       ReportService.java
        │       TaskService.java
        ├───util/
        │       FileStorageUtil.java
        │       MySQLUtil.java
        │       PasswordUtil.java
        │       SessionManager.java
        │       ValidationUtil.java
        └───view/
                AttendancePanel.form
                AttendancePanel.java
                ChecklistPanel.form
                ChecklistPanel.java
                DashboardPanel.form
                DashboardPanel.java
                DocumentPanel.form
                DocumentPanel.java
                EventPanel.form
                EventPanel.java
                IncidentPanel.form
                IncidentPanel.java
                InventoryPanel.form
                InventoryPanel.java
                LoginPanel.form
                LoginPanel.java
                Main.java
                MainPanel.form
                MainPanel.java
                NotificationPanel.form
                NotificationPanel.java
                ProfilePanel.form
                ProfilePanel.java
                RunsheetPanel.form
                RunsheetPanel.java
                TaskPanel.form
                TaskPanel.java
                UserManagementPanel.form
                UserManagementPanel.java
