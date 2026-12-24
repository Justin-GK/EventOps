package com.justin.eventops.view;

import com.justin.eventops.dao.EventDao;
import com.justin.eventops.entity.Attendance;
import com.justin.eventops.entity.Event;
import com.justin.eventops.service.AttendanceService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AttendancePanel {
    private JPanel rootPanel;
    private JPanel topPanel;
    private JComboBox<Event> cmbEvent;
    private JTextField txtCatatan;
    private JButton btnCheckIn;
    private JButton btnCheckOut;
    private JButton btnRefresh;
    private JScrollPane scrollPane;
    private JTable table;

    private final EventDao eventDao = new EventDao();
    private final AttendanceService attendanceService = new AttendanceService();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Event ID", "Crew ID", "Tanggal", "Check-In", "Check-Out", "Status", "Catatan"}, 0);

    public AttendancePanel() {
        table.setModel(model);
        btnRefresh.addActionListener(e -> reload());
        btnCheckIn.addActionListener(e -> doCheckIn());
        btnCheckOut.addActionListener(e -> doCheckOut());
        reload();
    }

    public JPanel getRootPanel() { return rootPanel; }

    public void reload() {
        try {
            cmbEvent.removeAllItems();
            for (Event ev : eventDao.findAll()) cmbEvent.addItem(ev);

            model.setRowCount(0);
            for (Attendance a : attendanceService.getAll()) {
                model.addRow(new Object[]{
                        a.getAttendanceId(), a.getEventId(), a.getCrewId(), a.getTanggalKehadiran(),
                        a.getWaktuCheckIn(), a.getWaktuCheckOut(), a.getStatusKehadiran(), a.getCatatan()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal load absensi: " + ex.getMessage());
        }
    }

    private void doCheckIn() {
        Event ev = (Event) cmbEvent.getSelectedItem();
        if (ev == null) {
            JOptionPane.showMessageDialog(rootPanel, "Event wajib dipilih.");
            return;
        }
        try {
            attendanceService.checkIn(ev.getEventId(), txtCatatan.getText().trim());
            txtCatatan.setText("");
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Check-in gagal: " + ex.getMessage());
        }
    }

    private void doCheckOut() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Long id = (Long) model.getValueAt(row, 0);
        try {
            attendanceService.checkOut(id);
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Check-out gagal: " + ex.getMessage());
        }
    }
}
