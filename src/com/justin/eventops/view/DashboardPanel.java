package com.justin.eventops.view;

import com.justin.eventops.dao.EventDao;
import com.justin.eventops.dao.IncidentDao;
import com.justin.eventops.dao.InventoryLoanDao;
import com.justin.eventops.dao.TaskDao;
import com.justin.eventops.entity.AuditLog;
import com.justin.eventops.service.AuditService;
import com.justin.eventops.service.ReportService;
import com.justin.eventops.util.SessionManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.File;

public class DashboardPanel {
    private JPanel rootPanel;
    private JPanel summaryPanel;
    private JLabel lblTotalEvents;
    private JLabel lblActiveTasks;
    private JLabel lblOpenIncidents;
    private JLabel lblPendingLoans;
    private JScrollPane scrollPane;
    private JTable tblAuditLogs;
    private JPanel bottomPanel;
    private JButton btnRefresh;
    private JButton btnExportCsv;

    private final EventDao eventDao = new EventDao();
    private final TaskDao taskDao = new TaskDao();
    private final IncidentDao incidentDao = new IncidentDao();
    private final InventoryLoanDao loanDao = new InventoryLoanDao();
    private final AuditService auditService = new AuditService();
    private final ReportService reportService = new ReportService();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Log ID", "User ID", "Waktu", "Aktivitas"}, 0);

    public DashboardPanel() {
        tblAuditLogs.setModel(model);
        btnExportCsv.setVisible(SessionManager.isAdmin() || SessionManager.isCoordinator());
        btnRefresh.addActionListener(e -> reload());
        btnExportCsv.addActionListener(e -> exportCsv());
        reload();
    }

    public JPanel getRootPanel() { return rootPanel; }

    public void reload() {
        try {
            int totalEvents = eventDao.findAll().size();
            long activeTasks = taskDao.findAll().stream()
                    .filter(t -> !"DONE".equalsIgnoreCase(t.getStatusTask())).count();
            long openIncidents = incidentDao.findAll().stream()
                    .filter(i -> !"RESOLVED".equalsIgnoreCase(i.getStatusIncident())).count();
            long pendingLoans = loanDao.findAll().stream()
                    .filter(l -> "PENDING".equalsIgnoreCase(l.getStatusPeminjaman())).count();

            lblTotalEvents.setText("Total Events: " + totalEvents);
            lblActiveTasks.setText("Active Tasks: " + activeTasks);
            lblOpenIncidents.setText("Open Incidents: " + openIncidents);
            lblPendingLoans.setText("Pending Loans: " + pendingLoans);

            model.setRowCount(0);
            for (AuditLog log : auditService.getAll()) {
                model.addRow(new Object[]{log.getLogId(), log.getUserId(), log.getCreatedAt(), log.getDeskripsi()});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal load dashboard: " + ex.getMessage());
        }
    }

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
