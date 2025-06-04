package com.labpro.auth;

public class SessionManager {
    private static User currentUser;
    public static void login(User user) {
        currentUser = user;
    }
    public static void logout() {
        currentUser = null;
    }
    public static User getCurrentUser() {
        return currentUser;
    }
    public static boolean isLoggedIn() {
        return currentUser != null;
    }
    public static boolean isAdmin() {
        return isLoggedIn() && currentUser.getRole().name().equals("ADMIN");
    }
    public static boolean isCourier() {
        return isLoggedIn() && currentUser.getRole().name().equals("COURIER");
    }
}
