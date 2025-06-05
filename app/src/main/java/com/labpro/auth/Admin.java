package com.labpro.auth;

public class Admin implements User {
    @Override
    public String getUsername() {
        return "admin";
    }

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }
}