package com.labpro.auth;

public interface User {
    String getUsername();
    Role getRole();

    enum Role {
        ADMIN,
        COURIER
    }
}