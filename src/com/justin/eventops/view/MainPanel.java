package com.justin.eventops.view;

import com.justin.eventops.entity.User;
import com.justin.eventops.service.ReportService;
import com.justin.eventops.util.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class MainPanel {
    private JPanel rootPanel;
    private JPanel sidebarPanel;
    private JLabel lblUserInfo;
    private JButton btnDashboard;
    private JButton btnEvents;
    private JButton btnRunsheet;
    private JButton btnTasks;
    private JButton btnChecklist;
    private JButton btnInventory;
    private JButton btnAttendance;
    private JButton btnIncidents;
    private JButton btnDocuments;
    private JButton btnNotifications;
    private JButton btnUsers;
    private JButton btnProfile;
    private JButton btnExportCsv;
    private JButton btnLogout;
    private JPanel contentPanel;

    private final ReportService reportService = new ReportService();

    public MainPanel(User user, Runnable onLogout) {
        lblUserInfo.setText(user.getNamaLengkap() + " [" + user.getNamaRole() + "]");

        CardLayout layout = (CardLayout) contentPanel.getLayout();
        DashboardPanel dashboardPanel = new DashboardPanel();
        EventPanel eventPanel = new EventPanel();
        RunsheetPanel runsheetPanel = new RunsheetPanel();
        TaskPanel taskPanel = new TaskPanel();
        ChecklistPanel checklistPanel = new ChecklistPanel();
        InventoryPanel inventoryPanel = new InventoryPanel();
        AttendancePanel attendancePanel = new AttendancePanel();
        IncidentPanel incidentPanel = new IncidentPanel();
        DocumentPanel documentPanel = new DocumentPanel();
        NotificationPanel notificationPanel = new NotificationPanel();
        UserManagementPanel userPanel = new UserManagementPanel();
        ProfilePanel profilePanel = new ProfilePanel();

        contentPanel.add(dashboardPanel.getRootPanel(), "DASHBOARD");
        contentPanel.add(eventPanel.getRootPanel(), "EVENTS");
        contentPanel.add(runsheetPanel.getRootPanel(), "RUNSHEET");
        contentPanel.add(taskPanel.getRootPanel(), "TASKS");
        contentPanel.add(checklistPanel.getRootPanel(), "CHECKLIST");
        contentPanel.add(inventoryPanel.getRootPanel(), "INVENTORY");
        contentPanel.add(attendancePanel.getRootPanel(), "ATTENDANCE");
        contentPanel.add(incidentPanel.getRootPanel(), "INCIDENTS");
        contentPanel.add(documentPanel.getRootPanel(), "DOCUMENTS");
        contentPanel.add(notificationPanel.getRootPanel(), "NOTIFICATIONS");
        contentPanel.add(userPanel.getRootPanel(), "USERS");
        contentPanel.add(profilePanel.getRootPanel(), "PROFILE");

        btnDashboard.addActionListener(e -> { dashboardPanel.reload(); layout.show(contentPanel, "DASHBOARD"); });
        btnEvents.addActionListener(e -> { eventPanel.reload(); layout.show(contentPanel, "EVENTS"); });
        btnRunsheet.addActionListener(e -> { runsheetPanel.reload(); layout.show(contentPanel, "RUNSHEET"); });
        btnTasks.addActionListener(e -> { taskPanel.reload(); layout.show(contentPanel, "TASKS"); });
        btnChecklist.addActionListener(e -> { checklistPanel.reload(); layout.show(contentPanel, "CHECKLIST"); });
        btnInventory.addActionListener(e -> { inventoryPanel.reload(); layout.show(contentPanel, "INVENTORY"); });
        btnAttendance.addActionListener(e -> { attendancePanel.reload(); layout.show(contentPanel, "ATTENDANCE"); });
        btnIncidents.addActionListener(e -> { incidentPanel.reload(); layout.show(contentPanel, "INCIDENTS"); });
        btnDocuments.addActionListener(e -> { documentPanel.reload(); layout.show(contentPanel, "DOCUMENTS"); });
        btnNotifications.addActionListener(e -> { notificationPanel.reload(); layout.show(contentPanel, "NOTIFICATIONS"); });
        btnUsers.addActionListener(e -> { userPanel.reload(); layout.show(contentPanel, "USERS"); });
        btnProfile.addActionListener(e -> { profilePanel.reload(); layout.show(contentPanel, "PROFILE"); });

        btnUsers.setVisible(SessionManager.isAdmin());
        btnExportCsv.setVisible(SessionManager.isAdmin() || SessionManager.isCoordinator());
        btnExportCsv.addActionListener(e -> exportCsv());
        btnLogout.addActionListener(e -> onLogout.run());

        layout.show(contentPanel, "DASHBOARD");
    }

    public JPanel getRootPanel() { return rootPanel; }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("audit_logs.csv"));
        if (chooser.showSaveDialog(rootPanel) == JFileChooser.APPROVE_OPTION) {
            try {
                reportService.exportAuditLogsCsv(chooser.getSelectedFile());
                JOptionPane.showMessageDialog(rootPanel, "Export CSV berhasil.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(rootPanel, "Gagal export: " + ex.getMessage());
            }
        }
    }
}
