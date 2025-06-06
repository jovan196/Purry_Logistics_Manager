package com.labpro.parsel;

public class Parcel {
    private String id;
    private int dimensiP;
    private int dimensiL;
    private int dimensiT;
    private int berat; // dalam gram
    private String jenis;
    private Boolean registered;

    public Parcel() {} // Constructor untuk jackson package

    public Parcel(String id, int dimensiP, int dimensiL, int dimensiT, int berat, String jenis) {
        this.id = id;
        this.dimensiP = dimensiP;
        this.dimensiL = dimensiL;
        this.dimensiT = dimensiT;
        this.berat = berat;
        this.jenis = jenis;
        this.registered = false;
    }

    // Getter
    public String getId() {
        return id;
    }
    public int getDimensiP() {
        return dimensiP;
    }
    public int getDimensiL() {
        return dimensiL;
    }
    public int getDimensiT() {
        return dimensiT;
    }
    public int getBerat() {
        return berat;
    }
    public String getJenis() {
        return jenis;
    }
    public Boolean getRegistered() {
        return registered;
    }

    // Setter
    public void setId(String id) {
        this.id = id;
    }
    public void setDimensiP(int dimensiP) {
        this.dimensiP = dimensiP;
    }
    public void setDimensiL(int dimensiL) {
        this.dimensiL = dimensiL;
    }
    public void setDimensiT(int dimensiT) {
        this.dimensiT = dimensiT;
    }
    public void setBerat(int berat) {
        this.berat = berat;
    }
    public void setJenis(String jenis) {
        this.jenis = jenis;
    }
    public void setRegistered(Boolean registered) {
        this.registered = registered;
    }
    public void markAsRegistered() {
        this.registered = true;
    }

    // Cek status parsel
    public Boolean isRegistered() {
        return registered;
    }
}