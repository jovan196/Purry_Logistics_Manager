package com.labpro.pengiriman.pencarian;

import com.labpro.pengiriman.Pengiriman;

public class SearchCriteria {
    private String id;
    private Pengiriman.StatusPengiriman status;
    private String tipe;

    // Constructor
    public SearchCriteria(String id, Pengiriman.StatusPengiriman status, String tipe) {
        this.id = id;
        this.status = status;
        this.tipe = tipe;
    }

    // Getters
    public String getId() { return id; }
    public Pengiriman.StatusPengiriman getStatus() { return status; }
    public String getTipe() { return tipe; }
}
