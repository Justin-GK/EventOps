package com.justin.eventops.view;

import com.justin.eventops.dao.EventDao;
import com.justin.eventops.dao.RunsheetDao;
import com.justin.eventops.entity.Event;
import com.justin.eventops.entity.Runsheet;
import com.justin.eventops.service.AuditService;
import com.justin.eventops.util.SessionManager;
import com.justin.eventops.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.time.LocalDateTime;

public class RunsheetPanel {
    private JPanel rootPanel;
    private JPanel topPanel;
    private JComboBox<Event> cmbEvent;
    private JSpinner spnUrutan;
    private JTextField txtNamaKegiatan;
    private JComboBox<String> cmbStatus;
    private JButton btnTambah;
    private JButton btnHapus;
    private JButton btnRefresh;
    private JScrollPane scrollPane;
    private JTable table;

    private final EventDao eventDao = new EventDao();
    private final RunsheetDao runsheetDao = new RunsheetDao();
    private final AuditService auditService = new AuditService();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Event ID", "Urutan", "Kegiatan", "Mulai", "Selesai", "Status"}, 0);

    public RunsheetPanel() {
        table.setModel(model);
        spnUrutan.setModel(new SpinnerNumberModel(1, 1, 999, 1));
        cmbStatus.setModel(new DefaultComboBoxModel<>(new String[]{"SCHEDULED", "ONGOING", "DONE", "DELAYED"}));

        boolean canManage = SessionManager.isAdmin() || SessionManager.isCoordinator();
        btnTambah.setVisible(canManage);
        btnHapus.setVisible(canManage);

        btnTambah.addActionListener(e -> addAgenda());
        btnHapus.addActionListener(e -> deleteSelected());
        btnRefresh.addActionListener(e -> reload());
        reload();
    }

    public JPanel getRootPanel() { return rootPanel; }

    public void reload() {
        try {
            cmbEvent.removeAllItems();
            for (Event ev : eventDao.findAll()) cmbEvent.addItem(ev);

            model.setRowCount(0);
            for (Runsheet r : runsheetDao.findAll()) {
                model.addRow(new Object[]{
                        r.getRunsheetId(), r.getEventId(), r.getUrutanAgenda(),
                        r.getNamaKegiatan(), r.getWaktuMulai(), r.getWaktuSelesai(), r.getStatusAgenda()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal load runsheet: " + ex.getMessage());
        }
    }

    private void addAgenda() {
        Event ev = (Event) cmbEvent.getSelectedItem();
        if (ev == null) {
            JOptionPane.showMessageDialog(rootPanel, "Event wajib dipilih.");
            return;
        }
        try {
            ValidationUtil.requireNonBlank(txtNamaKegiatan.getText(), "Nama kegiatan");
            LocalDateTime now = LocalDateTime.now();
            Runsheet r = new Runsheet();
            r.setEventId(ev.getEventId());
            if (SessionManager.getCurrentUser() != null) r.setPicUserId(SessionManager.getCurrentUser().getUserId());
            r.setUrutanAgenda((Integer) spnUrutan.getValue());
            r.setNamaKegiatan(txtNamaKegiatan.getText().trim());
            r.setDeskripsiKegiatan("-");
            r.setWaktuMulai(now);
            r.setWaktuSelesai(now.plusHours(1));
            r.setStatusAgenda((String) cmbStatus.getSelectedItem());

            Long id = runsheetDao.insert(r);
            auditService.record("Tambah runsheet #" + id + " eventId=" + ev.getEventId());
            txtNamaKegiatan.setText("");
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal tambah agenda: " + ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Long id = (Long) model.getValueAt(row, 0);
        try {
            runsheetDao.deleteById(id);
            auditService.record("Hapus runsheet #" + id);
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal hapus agenda: " + ex.getMessage());
        }
    }
}
