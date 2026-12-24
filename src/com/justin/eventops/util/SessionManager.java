package com.justin.eventops.util;

import com.justin.eventops.entity.User;

public final class SessionManager {
    private static User currentUser;

    private SessionManager() {}

    public static void setCurrentUser(User user) { currentUser = user; }
    public static User getCurrentUser() { return currentUser; }
    public static void clear() { currentUser = null; }

    public static boolean isAdmin() {
        return currentUser != null && "ADMIN".equalsIgnoreCase(currentUser.getNamaRole());
    }

    public static boolean isCoordinator() {
        return currentUser != null && "COORDINATOR".equalsIgnoreCase(currentUser.getNamaRole());
    }
}