package com.labpro.auth;

public class UserCourier implements User {
    private String name;

    public UserCourier(String name) {
        if (name == null || name.length() < 3) {
            throw new IllegalArgumentException("Nama kurir minimal 3 karakter");
        }
        this.name = name;
    }

    // AUTHENTICATION PURPOSES
    @Override
    public String getUsername() {
        return name;
    }

    public void setUsername(String username) {
        this.name = username;
    }

    @Override
    public Role getRole() {
        return Role.COURIER;
    }
}
