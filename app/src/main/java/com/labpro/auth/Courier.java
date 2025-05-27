package com.labpro.auth;

public class Courier implements User {
    private String name;

    public Courier(String name) {
        if (name == null || name.length() < 3) {
            throw new IllegalArgumentException("Nama kurir minimal 3 karakter");
        }
        this.name = name;
    }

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
