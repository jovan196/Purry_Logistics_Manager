package com.labpro;

import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.courier.*;
import com.labpro.pengiriman.Pengiriman;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.PengirimanRepository;

import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        String dataPath = "data/courier.json";
        String dataPath2 = "data/pengiriman.json";
        CourierRepository courierRepository = new CourierRepository(dataPath, new JSONDataStoreAdapter());
        PengirimanRepository pengirimanRepository = new PengirimanRepository(dataPath2, new JSONDataStoreAdapter());

        // Load existing data (COURIER)
        List<Courier> couriers = courierRepository.findAll();
        System.out.println("Existing data COURIER:");
        couriers.forEach(c -> System.out.println(c.getName()));

        // Load existing data (PENGIRIMAN)
        List<Pengiriman> pengirimans = pengirimanRepository.findAll();
        System.out.println("Existing data PENGIRIMAN:");
        pengirimans.forEach(p -> System.out.println(p.getIdPengiriman() + p.getNamaPenerima() + p.getNamaPengirim()));

        // Tambahkan data baru (COURIER)
        Courier newCourier = new Courier("John Doe", Gender.MALE, LocalDate.of(1990, 1, 1), "C01");
        Courier newCourier2 = new Courier("Lana",  Gender.FEMALE, LocalDate.of(2000, 1, 1), "C02");
        couriers.add(newCourier);
        couriers.add(newCourier2);
        courierRepository.saveAll(couriers);
        System.out.println("Data COURIER berhasil disimpan.");

        // Tambahkan data baru (PENGIRIMAN)
        Pengiriman newPengiriman = new Pengiriman("PK01", "Bekasi", Pengiriman.TipePengiriman.DOMESTIK, "Lukas", "08123456789", "Jovandra", "08987654321", "C01");
        pengirimans.add(newPengiriman);
        pengirimanRepository.saveAll(pengirimans);
        System.out.println("Data PENGIRIMAN berhasil disimpan.");

        // Coba cari (COURIER)
        Courier foundCourier = courierRepository.findByName("Lana");
        if (foundCourier != null) {
            System.out.println("Kurir Ditemukan: " + foundCourier.getName());
        } else {
            System.out.println("Kurir tidak ditemukan");
        }

        // Coba cari (PENGIRIMAN)
        Pengiriman foundPengiriman = pengirimanRepository.findById("PK01");
        if (foundPengiriman != null) {
            System.out.println("Pengiriman Ditemukan: " + foundPengiriman.getNamaPengirim());
        } else {
            System.out.println("Pengiriman tidak ditemukan");
        }
    }
}
