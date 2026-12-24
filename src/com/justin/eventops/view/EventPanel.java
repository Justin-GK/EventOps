package com.justin.eventops.view;

import com.justin.eventops.entity.Event;
import com.justin.eventops.service.EventService;
import com.justin.eventops.util.SessionManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.time.LocalDateTime;

public class EventPanel {
    private JPanel rootPanel;
    private JPanel topPanel;
    private JTextField txtNamaEvent;
    private JTextField txtLokasi;
    private JComboBox<String> cmbStatus;
    private JButton btnTambah;
    private JButton btnHapus;
    private JButton btnRefresh;
    private JScrollPane scrollPane;
    private JTable table;

    private final EventService eventService = new EventService();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Nama Event", "Lokasi", "Mulai", "Selesai", "Status"}, 0);

    public EventPanel() {
        table.setModel(model);
        cmbStatus.setModel(new DefaultComboBoxModel<>(new String[]{"DRAFT", "PLANNING", "ONGOING", "COMPLETED", "CANCELLED"}));

        boolean canManage = SessionManager.isAdmin() || SessionManager.isCoordinator();
        btnTambah.setVisible(canManage);
        btnHapus.setVisible(canManage);

        btnTambah.addActionListener(e -> addEvent());
        btnHapus.addActionListener(e -> deleteSelected());
        btnRefresh.addActionListener(e -> reload());
        reload();
    }

    public JPanel getRootPanel() { return rootPanel; }

    public void reload() {
        try {
            model.setRowCount(0);
            for (Event ev : eventService.getAll()) {
                model.addRow(new Object[]{
                        ev.getEventId(), ev.getNamaEvent(), ev.getLokasiUtama(),
                        ev.getTanggalMulai(), ev.getTanggalSelesai(), ev.getStatusEvent()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal load event: " + ex.getMessage());
        }
    }

    private void addEvent() {
        try {
            LocalDateTime now = LocalDateTime.now();
            eventService.createEvent(
                    txtNamaEvent.getText(),
                    txtLokasi.getText(),
                    "Dibuat melalui EventOps Swing",
                    now,
                    now.plusDays(1),
                    (String) cmbStatus.getSelectedItem()
            );
            txtNamaEvent.setText("");
            txtLokasi.setText("");
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal tambah event: " + ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Long id = (Long) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(rootPanel, "Hapus event #" + id + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            eventService.deleteEvent(id);
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal hapus event: " + ex.getMessage());
        }
    }
}
