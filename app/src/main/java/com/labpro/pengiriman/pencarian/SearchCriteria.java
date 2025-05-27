package com.labpro.pengiriman.pencarian;

import com.labpro.pengiriman.Pengiriman;

public class SearchCriteria {
    private String id;
    private Pengiriman.StatusPengiriman status;
    private Pengiriman.TipePengiriman tipe;

    // Constructor
    public SearchCriteria(String id, Pengiriman.StatusPengiriman status, Pengiriman.TipePengiriman tipe) {
        this.id = id;
        this.status = status;
        this.tipe = tipe;
    }

    // Getters
    public String getId() { return id; }
    public Pengiriman.StatusPengiriman getStatus() { return status; }
    public Pengiriman.TipePengiriman getTipe() { return tipe; }
}
