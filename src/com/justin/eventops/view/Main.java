package com.justin.eventops.view;

import com.justin.eventops.entity.User;
import com.justin.eventops.util.SessionManager;

import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("EventOps - Event Organizer Desktop");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setSize(1180, 760);
            frame.setLocationRelativeTo(null);

            CardLayout cards = new CardLayout();
            JPanel container = new JPanel(cards);

            LoginPanel loginPanel = new LoginPanel(user -> showMainWorkspace(frame, cards, container, user));
            container.add(loginPanel.getRootPanel(), "LOGIN");

            frame.setContentPane(container);
            cards.show(container, "LOGIN");
            frame.setVisible(true);
        });
    }

    private static void showMainWorkspace(JFrame frame, CardLayout cards, JPanel container, User user) {
        MainPanel mainPanel = new MainPanel(user, () -> {
            SessionManager.clear();
            cards.show(container, "LOGIN");
        });
        container.add(mainPanel.getRootPanel(), "MAIN");
        cards.show(container, "MAIN");
        frame.revalidate();
    }
}
