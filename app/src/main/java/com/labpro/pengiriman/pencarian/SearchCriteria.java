package com.labpro.pengiriman.pencarian;

import com.labpro.pengiriman.Pengiriman;
import com.labpro.pengiriman.Pengiriman.StatusPengiriman;

public class SearchCriteria {
    private String id;
    private Pengiriman.StatusPengiriman status;
    private String tipe;
    private String tujuan;
//    private String catatan;

    // Constructor
    public SearchCriteria(String id, Pengiriman.StatusPengiriman status, String tipe, String tujuan) {
        this.id = id;
        this.status = status;
        this.tipe = tipe;
        this.tujuan = tujuan;
//        this.catatan = catatan;
    }

    // Getters
    public String getId() { return id; }
    public Pengiriman.StatusPengiriman getStatus() { return status; }
    public String getTipe() { return tipe; }
    public String getTujuan() { return tujuan; }
//    public String getCatatan() { return catatan; }
}
