package com.justin.eventops.view;

import com.justin.eventops.dao.EventDao;
import com.justin.eventops.entity.Event;
import com.justin.eventops.entity.Task;
import com.justin.eventops.service.TaskService;
import com.justin.eventops.util.SessionManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.time.LocalDateTime;

public class TaskPanel {
    private JPanel rootPanel;
    private JPanel topPanel;
    private JComboBox<Event> cmbEvent;
    private JTextField txtJudulTask;
    private JComboBox<String> cmbPrioritas;
    private JComboBox<String> cmbStatus;
    private JButton btnTambah;
    private JButton btnUpdateStatus;
    private JButton btnRefresh;
    private JScrollPane scrollPane;
    private JTable table;

    private final EventDao eventDao = new EventDao();
    private final TaskService taskService = new TaskService();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Event ID", "Judul Task", "Prioritas", "Status", "Deadline"}, 0);

    public TaskPanel() {
        table.setModel(model);
        cmbPrioritas.setModel(new DefaultComboBoxModel<>(new String[]{"LOW", "MEDIUM", "HIGH", "URGENT"}));
        cmbStatus.setModel(new DefaultComboBoxModel<>(new String[]{"TODO", "IN_PROGRESS", "DONE", "BLOCKED"}));

        boolean canCreate = SessionManager.isAdmin() || SessionManager.isCoordinator();
        btnTambah.setVisible(canCreate);

        btnTambah.addActionListener(e -> addTask());
        btnUpdateStatus.addActionListener(e -> updateSelectedStatus());
        btnRefresh.addActionListener(e -> reload());
        reload();
    }

    public JPanel getRootPanel() { return rootPanel; }

    public void reload() {
        try {
            cmbEvent.removeAllItems();
            for (Event ev : eventDao.findAll()) cmbEvent.addItem(ev);

            model.setRowCount(0);
            for (Task t : taskService.getAll()) {
                model.addRow(new Object[]{
                        t.getTaskId(), t.getEventId(), t.getJudulTask(),
                        t.getPrioritas(), t.getStatusTask(), t.getDeadline()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal load task: " + ex.getMessage());
        }
    }

    private void addTask() {
        Event ev = (Event) cmbEvent.getSelectedItem();
        if (ev == null) {
            JOptionPane.showMessageDialog(rootPanel, "Event wajib dipilih.");
            return;
        }
        try {
            taskService.createTask(
                    ev.getEventId(),
                    txtJudulTask.getText(),
                    "Dibuat via EventOps Swing",
                    (String) cmbPrioritas.getSelectedItem(),
                    LocalDateTime.now().plusDays(1),
                    (String) cmbStatus.getSelectedItem()
            );
            txtJudulTask.setText("");
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal tambah task: " + ex.getMessage());
        }
    }

    private void updateSelectedStatus() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Long id = (Long) model.getValueAt(row, 0);
        String status = (String) cmbStatus.getSelectedItem();
        try {
            taskService.updateStatus(id, status);
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal update status task: " + ex.getMessage());
        }
    }
}
