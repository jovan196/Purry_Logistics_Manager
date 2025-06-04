package com.labpro.auth;

import com.labpro.courier.Courier;

public class UserCourier implements User {
    private Courier courier;
    public UserCourier(Courier courier) {
        this.courier = courier;
    }
    @Override
    public Role getRole() {
        return Role.COURIER;
    }
    public Courier getCourier() {
        return courier;
    }
    @Override
    public String getUsername() {
        return courier.getName();
    }
}