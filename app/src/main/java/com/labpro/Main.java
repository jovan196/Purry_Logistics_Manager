package com.labpro;

import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.courier.*;
import com.labpro.repository.CourierRepository;

import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        String dataPath = "data/courier.json";
        CourierRepository courierRepository = new CourierRepository(dataPath, new JSONDataStoreAdapter());

        // Load existing data
        List<Courier> couriers = courierRepository.findAll();
        System.out.println("Existing data:");
        couriers.forEach(c -> System.out.println(c.getName()));

        // Tambahkan data baru
        Courier newCourier = new Courier("John Doe", Gender.MALE, LocalDate.of(1990, 1, 1));
        Courier newCourier2 = new Courier("Lana",  Gender.FEMALE, LocalDate.of(2000, 1, 1));
        couriers.add(newCourier);
        couriers.add(newCourier2);
        courierRepository.saveAll(couriers);
        System.out.println("Data berhasil disimpan.");

        // Coba cari
        Courier foundCourier = courierRepository.findByName("Lana");
        if (foundCourier != null) {
            System.out.println("Ditemukan: " + foundCourier.getName());
        } else {
            System.out.println("Kurir tidak ditemukan");
        }
    }
}
