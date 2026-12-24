package com.justin.eventops.view;

import com.justin.eventops.dao.UserDao;
import com.justin.eventops.entity.User;
import com.justin.eventops.service.AuditService;
import com.justin.eventops.util.PasswordUtil;
import com.justin.eventops.util.SessionManager;
import com.justin.eventops.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class UserManagementPanel {
    private JPanel rootPanel;
    private JPanel topPanel;
    private JTextField txtNama;
    private JTextField txtEmail;
    private JComboBox<String> cmbRole;
    private JCheckBox chkAktif;
    private JButton btnTambah;
    private JButton btnToggleStatus;
    private JButton btnRefresh;
    private JScrollPane scrollPane;
    private JTable table;

    private final UserDao userDao = new UserDao();
    private final AuditService auditService = new AuditService();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Nama Lengkap", "Email", "No. Telepon", "Role", "Aktif"}, 0);

    public UserManagementPanel() {
        table.setModel(model);
        cmbRole.setModel(new DefaultComboBoxModel<>(new String[]{"ADMIN", "COORDINATOR", "CREW"}));

        boolean isAdmin = SessionManager.isAdmin();
        btnTambah.setVisible(isAdmin);
        btnToggleStatus.setVisible(isAdmin);

        btnTambah.addActionListener(e -> addUser());
        btnToggleStatus.addActionListener(e -> toggleSelectedStatus());
        btnRefresh.addActionListener(e -> reload());
        reload();
    }

    public JPanel getRootPanel() { return rootPanel; }

    public void reload() {
        try {
            model.setRowCount(0);
            for (User u : userDao.findAll()) {
                model.addRow(new Object[]{
                        u.getUserId(), u.getNamaLengkap(), u.getEmail(),
                        u.getNoTelepon(), u.getNamaRole(), u.isStatusAktif() ? "AKTIF" : "NONAKTIF"
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal load users: " + ex.getMessage());
        }
    }

    private void addUser() {
        if (!SessionManager.isAdmin()) {
            JOptionPane.showMessageDialog(rootPanel, "Hanya Admin yang dapat menambah user.");
            return;
        }
        try {
            ValidationUtil.requireNonBlank(txtNama.getText(), "Nama lengkap");
            ValidationUtil.requireValidEmail(txtEmail.getText());

            String pass = JOptionPane.showInputDialog(rootPanel, "Password awal user:", "Admin123!");
            if (pass == null || pass.isBlank()) return;

            User u = new User();
            u.setNamaLengkap(txtNama.getText().trim());
            u.setEmail(txtEmail.getText().trim());
            u.setNoTelepon("-");
            u.setPasswordHash(PasswordUtil.hashPassword(pass));
            u.setNamaRole((String) cmbRole.getSelectedItem());
            u.setStatusAktif(chkAktif.isSelected());

            Long id = userDao.insert(u);
            auditService.record("Tambah user #" + id + " (" + u.getEmail() + ")");
            txtNama.setText("");
            txtEmail.setText("");
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal tambah user: " + ex.getMessage());
        }
    }

    private void toggleSelectedStatus() {
        if (!SessionManager.isAdmin()) return;
        int row = table.getSelectedRow();
        if (row < 0) return;
        Long id = (Long) model.getValueAt(row, 0);
        try {
            var opt = userDao.findById(id);
            if (opt.isEmpty()) return;
            User u = opt.get();
            u.setStatusAktif(!u.isStatusAktif());
            userDao.update(u);
            auditService.record("Ubah status user #" + id + " -> " + (u.isStatusAktif() ? "AKTIF" : "NONAKTIF"));
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal ubah status user: " + ex.getMessage());
        }
    }
}
