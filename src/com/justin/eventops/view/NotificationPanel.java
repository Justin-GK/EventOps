package com.justin.eventops.view;

import com.justin.eventops.entity.Notification;
import com.justin.eventops.service.NotificationService;
import com.justin.eventops.util.SessionManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class NotificationPanel {
    private JPanel rootPanel;
    private JPanel formPanel;
    private JTextField txtJudul;
    private JTextArea txtIsi;
    private JComboBox<String> cmbTipe;
    private JButton btnKirim;
    private JButton btnTandaiBaca;
    private JButton btnRefresh;
    private JScrollPane scrollPane;
    private JTable table;

    private final NotificationService notificationService = new NotificationService();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Tipe", "Judul", "Isi Pesan", "Pengirim", "Waktu", "Dibaca"}, 0);

    public NotificationPanel() {
        table.setModel(model);
        cmbTipe.setModel(new DefaultComboBoxModel<>(new String[]{"BROADCAST", "ALERT", "INFO"}));

        boolean canBroadcast = SessionManager.isAdmin() || SessionManager.isCoordinator();
        btnKirim.setVisible(canBroadcast);

        btnKirim.addActionListener(e -> sendBroadcast());
        btnTandaiBaca.addActionListener(e -> markSelectedRead());
        btnRefresh.addActionListener(e -> reload());
        reload();
    }

    public JPanel getRootPanel() { return rootPanel; }

    public void reload() {
        try {
            model.setRowCount(0);
            for (Notification n : notificationService.getAll()) {
                boolean read = notificationService.isReadByCurrentUser(n.getNotificationId());
                model.addRow(new Object[]{
                        n.getNotificationId(), n.getTipePesan(), n.getJudul(), n.getIsiPesan(),
                        n.getPengirimId(), n.getCreatedAt(), read ? "YA" : "BELUM"
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal load notifikasi: " + ex.getMessage());
        }
    }

    private void sendBroadcast() {
        try {
            notificationService.sendBroadcast(null, (String) cmbTipe.getSelectedItem(), txtJudul.getText(), txtIsi.getText());
            txtJudul.setText("");
            txtIsi.setText("");
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal kirim notifikasi: " + ex.getMessage());
        }
    }

    private void markSelectedRead() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Long id = (Long) model.getValueAt(row, 0);
        try {
            notificationService.markAsRead(id);
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal tandai dibaca: " + ex.getMessage());
        }
    }
}
