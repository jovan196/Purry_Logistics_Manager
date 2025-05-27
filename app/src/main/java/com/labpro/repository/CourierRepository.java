package com.labpro.repository;

import com.labpro.auth.Courier;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CourierRepository {

    public Courier findByName(String name) {
        return couriers.stream()
                .filter(c -> c.getUsername().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    private final List<Courier> couriers = new ArrayList<>(Arrays.asList(
            new Courier("Perry"),
            new Courier("Carl"),
            new Courier("Ferb")
    ));

    public void addCourier(Courier courier) {
        couriers.add(courier);
    }

}