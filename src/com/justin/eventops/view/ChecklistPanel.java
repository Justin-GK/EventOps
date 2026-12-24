package com.justin.eventops.view;

import com.justin.eventops.dao.EventDao;
import com.justin.eventops.entity.ChecklistRecord;
import com.justin.eventops.entity.Event;
import com.justin.eventops.service.ChecklistService;
import com.justin.eventops.util.SessionManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ChecklistPanel {
    private JPanel rootPanel;
    private JPanel topPanel;
    private JComboBox<Event> cmbEvent;
    private JTextField txtNamaItem;
    private JComboBox<String> cmbStatus;
    private JButton btnTambah;
    private JButton btnUpdate;
    private JButton btnRefresh;
    private JScrollPane scrollPane;
    private JTable table;

    private final EventDao eventDao = new EventDao();
    private final ChecklistService checklistService = new ChecklistService();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Event ID", "Checklist", "Kategori", "Item", "Status", "Catatan", "Checked At"}, 0);

    public ChecklistPanel() {
        table.setModel(model);
        cmbStatus.setModel(new DefaultComboBoxModel<>(new String[]{"PENDING", "PASS", "FAIL", "NA"}));

        boolean canCreate = SessionManager.isAdmin() || SessionManager.isCoordinator();
        btnTambah.setVisible(canCreate);

        btnTambah.addActionListener(e -> addItem());
        btnUpdate.addActionListener(e -> updateSelected());
        btnRefresh.addActionListener(e -> reload());
        reload();
    }

    public JPanel getRootPanel() { return rootPanel; }

    public void reload() {
        try {
            cmbEvent.removeAllItems();
            for (Event ev : eventDao.findAll()) cmbEvent.addItem(ev);

            model.setRowCount(0);
            for (ChecklistRecord r : checklistService.getAll()) {
                model.addRow(new Object[]{
                        r.getChecklistItemId(), r.getEventId(), r.getJudulChecklist(),
                        r.getKategoriChecklist(), r.getNamaItem(), r.getStatusPemeriksaan(),
                        r.getCatatanHasil(), r.getCheckedAt()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal load checklist: " + ex.getMessage());
        }
    }

    private void addItem() {
        Event ev = (Event) cmbEvent.getSelectedItem();
        if (ev == null) {
            JOptionPane.showMessageDialog(rootPanel, "Event wajib dipilih.");
            return;
        }
        try {
            checklistService.addItem(
                    ev.getEventId(),
                    "Checklist Operasional",
                    "OPERASIONAL",
                    txtNamaItem.getText(),
                    (String) cmbStatus.getSelectedItem()
            );
            txtNamaItem.setText("");
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal tambah item checklist: " + ex.getMessage());
        }
    }

    private void updateSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Long id = (Long) model.getValueAt(row, 0);
        String status = (String) cmbStatus.getSelectedItem();
        String catatan = JOptionPane.showInputDialog(rootPanel, "Catatan hasil pemeriksaan:", "OK");
        if (catatan == null) return;
        try {
            checklistService.updateResult(id, status, catatan);
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal update checklist: " + ex.getMessage());
        }
    }
}
