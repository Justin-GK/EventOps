package com.justin.eventops.view;

import com.justin.eventops.dao.EventDao;
import com.justin.eventops.entity.Event;
import com.justin.eventops.entity.Incident;
import com.justin.eventops.service.IncidentService;
import com.justin.eventops.util.SessionManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.File;

public class IncidentPanel {
    private JPanel rootPanel;
    private JPanel topPanel;
    private JComboBox<Event> cmbEvent;
    private JTextField txtJudul;
    private JComboBox<String> cmbSeverity;
    private JButton btnPilihBukti;
    private JButton btnLapor;
    private JComboBox<String> cmbStatus;
    private JButton btnUpdateStatus;
    private JButton btnRefresh;
    private JScrollPane scrollPane;
    private JTable table;

    private final EventDao eventDao = new EventDao();
    private final IncidentService incidentService = new IncidentService();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Event ID", "Judul", "Severity", "Status", "Bukti", "Waktu"}, 0);
    private File selectedProofFile;

    public IncidentPanel() {
        table.setModel(model);
        cmbSeverity.setModel(new DefaultComboBoxModel<>(new String[]{"LOW", "MEDIUM", "HIGH", "CRITICAL"}));
        cmbStatus.setModel(new DefaultComboBoxModel<>(new String[]{"OPEN", "IN_PROGRESS", "ESCALATED", "RESOLVED"}));

        btnPilihBukti.addActionListener(e -> chooseFile());
        btnLapor.addActionListener(e -> submitIncident());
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
            for (Incident inc : incidentService.getAll()) {
                model.addRow(new Object[]{
                        inc.getIncidentId(), inc.getEventId(), inc.getJudulIncident(),
                        inc.getSeverity(), inc.getStatusIncident(), inc.getBuktiUrl(), inc.getWaktuKejadian()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal load incident: " + ex.getMessage());
        }
    }

    private void chooseFile() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(rootPanel) == JFileChooser.APPROVE_OPTION) {
            selectedProofFile = fc.getSelectedFile();
            btnPilihBukti.setText(selectedProofFile.getName());
        }
    }

    private void submitIncident() {
        Event ev = (Event) cmbEvent.getSelectedItem();
        if (ev == null) {
            JOptionPane.showMessageDialog(rootPanel, "Event wajib dipilih.");
            return;
        }
        String judul = txtJudul.getText().trim();
        if (judul.isEmpty()) {
            JOptionPane.showMessageDialog(rootPanel, "Judul incident wajib diisi.");
            return;
        }
        try {
            incidentService.reportIncident(
                    ev.getEventId(), null, judul, "Dilaporkan via EventOps Swing",
                    (String) cmbSeverity.getSelectedItem(), selectedProofFile);
            txtJudul.setText("");
            selectedProofFile = null;
            btnPilihBukti.setText("Pilih Bukti");
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal lapor incident: " + ex.getMessage());
        }
    }

    private void updateSelectedStatus() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Long id = (Long) model.getValueAt(row, 0);
        String status = (String) cmbStatus.getSelectedItem();
        Long picId = SessionManager.getCurrentUser() != null ? SessionManager.getCurrentUser().getUserId() : null;
        try {
            incidentService.updateStatus(id, status, "Update via UI", picId);
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal update status: " + ex.getMessage());
        }
    }
}
