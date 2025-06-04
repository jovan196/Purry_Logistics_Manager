package com.labpro.pengiriman;

import com.labpro.parsel.Parcel; 
import com.labpro.auth.Courier;     

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Pengiriman {
    public enum StatusPengiriman {
        MENUNGGU_KONFIRMASI, DIPROSES, MENUNGGU_KURIR, DIKIRIM, TIBA_DI_TUJUAN, GAGAL
    }

    // --- PERBAIKAN: static dihilangkan ---
    private String idPengiriman;
    private String nomorResi;
    private String tujuan;
    private StatusPengiriman status;
    private LocalDateTime tanggalDibuat;
    private LocalDateTime tanggalDiperbarui;
    private String namaPengirim;
    private String noTelpPengirim;
    private String namaPenerima;
    private String noTelpPenerima;
    private List<Parcel> daftarParsel;
    
    
    private Courier kurir;
    private List<LogStatus> logStatus;

    public Pengiriman(String idPengiriman, String nomorResi, String tujuan, String namaPengirim, String noTelpPengirim,
                      String namaPenerima, String noTelpPenerima) {
        if (idPengiriman == null || idPengiriman.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Pengiriman tidak boleh kosong.");
        }
        if (namaPengirim == null || namaPengirim.trim().length() < 3) {
            throw new IllegalArgumentException("Nama pengirim minimal 3 karakter.");
        }
        if (noTelpPengirim == null || !noTelpPengirim.matches("\\d{10,15}")) {
            throw new IllegalArgumentException("Nomor telepon pengirim harus 10-15 digit angka.");
        }
        if (namaPenerima == null || namaPenerima.trim().length() < 3) {
            throw new IllegalArgumentException("Nama penerima minimal 3 karakter.");
        }
        if (noTelpPenerima == null || !noTelpPenerima.matches("\\d{10,15}")) {
            throw new IllegalArgumentException("Nomor telepon penerima harus 10-15 digit angka.");
        }

        this.idPengiriman = idPengiriman;
        this.nomorResi = nomorResi;
        this.tujuan = tujuan;
        this.namaPengirim = namaPengirim.trim();
        this.noTelpPengirim = noTelpPengirim;
        this.namaPenerima = namaPenerima.trim();
        this.noTelpPenerima = noTelpPenerima;
        
        this.daftarParsel = new ArrayList<>();
        this.logStatus = new ArrayList<>();
        this.tanggalDibuat = LocalDateTime.now();

        setStatus(StatusPengiriman.MENUNGGU_KONFIRMASI, "Pengiriman dibuat.");
    }

    public String getIdPengiriman() { return idPengiriman; }
    public String getNomorResi() { return nomorResi; }
    public String getTujuan() { return tujuan; }
    public StatusPengiriman getStatus() { return status; }
    public LocalDateTime getTanggalDibuat() { return tanggalDibuat; }
    public LocalDateTime getTanggalDiperbarui() { return tanggalDiperbarui; }
    public String getNamaPengirim() { return namaPengirim; }
    public String getNamaPenerima() { return namaPenerima; }
    public List<LogStatus> getLogStatus() { return logStatus; }
    public Courier getKurir() { return kurir; }
    public void setKurir(Courier kurir) { this.kurir = kurir; }
    public String getNoTelpPengirim() {return noTelpPengirim;}

    public String getNoTelpPenerima() {return noTelpPenerima;}

    public void setStatus(StatusPengiriman status, String message) {
        this.status = status;
        this.tanggalDiperbarui = LocalDateTime.now();
        this.logStatus.add(new LogStatus(this.tanggalDiperbarui, status, message));
    }
    
    public String getTipe() {
        if (this instanceof PengirimanInternasional) {
            return "Internasional";
        }
        return "Domestik";
    }
    
    public List<Parcel> getDaftarParsel() {return daftarParsel;}
}