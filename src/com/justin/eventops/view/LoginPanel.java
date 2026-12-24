package com.justin.eventops.view;

import com.justin.eventops.entity.User;
import com.justin.eventops.service.AuthService;

import javax.swing.*;
import java.util.function.Consumer;

public class LoginPanel {
    private JPanel rootPanel;
    private JTextField txtEmail;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    private final AuthService authService = new AuthService();
    private final Consumer<User> onLoginSuccess;

    public LoginPanel(Consumer<User> onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;
        btnLogin.addActionListener(e -> handleLogin());
    }

    public JPanel getRootPanel() {
        return rootPanel;
    }

    private void handleLogin() {
        String email = txtEmail.getText();
        String password = new String(txtPassword.getPassword());

        if (email.isBlank() || password.isBlank()) {
            JOptionPane.showMessageDialog(rootPanel, "Email dan password wajib diisi.");
            return;
        }

        btnLogin.setEnabled(false);
        new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() throws Exception {
                return authService.login(email, password);
            }

            @Override
            protected void done() {
                btnLogin.setEnabled(true);
                try {
                    User user = get();
                    if (user == null) {
                        JOptionPane.showMessageDialog(rootPanel, "Email atau password salah.");
                    } else if (onLoginSuccess != null) {
                        onLoginSuccess.accept(user);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(rootPanel, "Error login: " + ex.getMessage());
                }
            }
        }.execute();
    }
}
