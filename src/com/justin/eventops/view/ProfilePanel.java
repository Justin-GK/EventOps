package com.justin.eventops.view;

import com.justin.eventops.dao.UserDao;
import com.justin.eventops.entity.User;
import com.justin.eventops.service.AuditService;
import com.justin.eventops.util.PasswordUtil;
import com.justin.eventops.util.SessionManager;
import com.justin.eventops.util.ValidationUtil;

import javax.swing.*;

public class ProfilePanel {
    private JPanel rootPanel;
    private JTextField txtNama;
    private JTextField txtEmail;
    private JTextField txtNoTelepon;
    private JPasswordField txtPasswordBaru;
    private JButton btnSimpan;

    private final UserDao userDao = new UserDao();
    private final AuditService auditService = new AuditService();

    public ProfilePanel() {
        btnSimpan.addActionListener(e -> saveProfile());
        reload();
    }

    public JPanel getRootPanel() { return rootPanel; }

    public void reload() {
        User u = SessionManager.getCurrentUser();
        if (u == null) return;
        txtNama.setText(u.getNamaLengkap());
        txtEmail.setText(u.getEmail());
        txtNoTelepon.setText(u.getNoTelepon() == null ? "" : u.getNoTelepon());
        txtPasswordBaru.setText("");
    }

    private void saveProfile() {
        User u = SessionManager.getCurrentUser();
        if (u == null) return;
        try {
            ValidationUtil.requireNonBlank(txtNama.getText(), "Nama lengkap");
            u.setNamaLengkap(txtNama.getText().trim());
            u.setNoTelepon(txtNoTelepon.getText().trim());
            userDao.update(u);

            String newPass = new String(txtPasswordBaru.getPassword());
            if (!newPass.isBlank()) {
                String hash = PasswordUtil.hashPassword(newPass);
                userDao.updatePasswordHash(u.getUserId(), hash);
                u.setPasswordHash(hash);
            }
            auditService.record("Update profil user #" + u.getUserId());
            txtPasswordBaru.setText("");
            JOptionPane.showMessageDialog(rootPanel, "Profil berhasil diperbarui.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal simpan profil: " + ex.getMessage());
        }
    }
}
