package com.labpro.pengiriman;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import com.labpro.parsel.Parcel;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "tipe", visible = true)
@JsonSubTypes({
    @JsonSubTypes.Type(value = Pengiriman.class, name = "DOMESTIK"),
    @JsonSubTypes.Type(value = PengirimanInternasional.class, name = "INTERNASIONAL")
})

public class Pengiriman {

    public enum TipePengiriman {
        DOMESTIK,
        INTERNASIONAL
    }    private String idPengiriman;
    private String nomorResi;
    private String tujuan;
    private TipePengiriman tipe;
    private StatusPengiriman status;
    private LocalDateTime tanggalDibuat;
    private LocalDateTime tanggalDiperbarui;
    private String namaPengirim;
    private String noTelpPengirim;
    private String namaPenerima;
    private String noTelpPenerima;
    private List<Parcel> daftarParsel;
    private List<LogStatus> logStatus;
    private String idCourier;
    private static int idCounter = 0;

    public Pengiriman() {}    // Constructor used by AddShipmentController
    public Pengiriman(String tujuan, String namaPengirim, String noTelpPengirim, String namaPenerima, String noTelpPenerima, TipePengiriman tipe) {
        this.tujuan = tujuan;
        this.namaPengirim = namaPengirim;
        this.noTelpPengirim = noTelpPengirim;
        this.namaPenerima = namaPenerima;
        this.noTelpPenerima = noTelpPenerima;
        this.status = StatusPengiriman.MENUNGGU_KONFIRMASI;
        this.tanggalDibuat = LocalDateTime.now();
        this.tanggalDiperbarui = LocalDateTime.now();
        this.daftarParsel = new ArrayList<>();
        this.logStatus = new ArrayList<>();
        LogStatus initialLog = new LogStatus(
            this.tanggalDibuat, 
            this.status, 
            "Pengiriman berhasil dibuat dan menunggu konfirmasi dari admin."
        );
        this.addLogStatus(initialLog);
        this.idPengiriman = System.currentTimeMillis() + String.valueOf(idCounter++);
        this.nomorResi = "JTN-" + this.idPengiriman;
        this.tipe = tipe;
    }    public Pengiriman(String idPengiriman, String tujuan, TipePengiriman tipe, String namaPengirim, String noTelpPengirim,
                      String namaPenerima, String noTelpPenerima, String idCourier) {
        this.idPengiriman = idPengiriman;
        this.nomorResi = idPengiriman;
        this.tujuan = tujuan;
        this.tipe = tipe;
        this.namaPengirim = namaPengirim;
        this.noTelpPengirim = noTelpPengirim;
        this.namaPenerima = namaPenerima;
        this.noTelpPenerima = noTelpPenerima;
        this.status = StatusPengiriman.MENUNGGU_KONFIRMASI;
        this.tanggalDibuat = LocalDateTime.now();
        this.tanggalDiperbarui = LocalDateTime.now();
        this.daftarParsel = new ArrayList<>();
        this.logStatus = new ArrayList<>();
        this.idCourier = idCourier;
    }    // Full constructor for JSON deserialization
    public Pengiriman(String idPengiriman, String nomorResi, String tujuan, StatusPengiriman status,
                      LocalDateTime tanggalDibuat, LocalDateTime tanggalDiperbarui,
                      String namaPengirim, String noTelpPengirim, String namaPenerima, String noTelpPenerima,
                      List<Parcel> daftarParsel, List<LogStatus> logStatus, String tipe, String idCourier) {
        this.idPengiriman = idPengiriman;
        this.nomorResi = nomorResi != null ? nomorResi : idPengiriman;
        this.tujuan = tujuan;
        this.status = status;
        this.tanggalDibuat = tanggalDibuat;
        this.tanggalDiperbarui = tanggalDiperbarui;
        this.namaPengirim = namaPengirim;
        this.noTelpPengirim = noTelpPengirim;
        this.namaPenerima = namaPenerima;
        this.noTelpPenerima = noTelpPenerima;
        this.daftarParsel = daftarParsel != null ? daftarParsel : new ArrayList<>();
        this.logStatus = logStatus != null ? logStatus : new ArrayList<>();
        this.tipe = TipePengiriman.valueOf(tipe);
        this.idCourier = idCourier;
    }

    // Getter dan Setter
    public String getIdPengiriman() {
        return idPengiriman;
    }    public void setIdPengiriman(String idPengiriman) {
        this.idPengiriman = idPengiriman;
        if (this.nomorResi == null) {
            this.nomorResi = idPengiriman;
        }
    }
    public String getTujuan() {
        return tujuan;
    }
    public void setTujuan(String tujuan) {
        this.tujuan = tujuan;
    }
    public TipePengiriman getTipe() {
        return tipe;
    }    public void setTipe(TipePengiriman tipe) {
        this.tipe = tipe;
    }
    
    public void setTipe(String tipe) {
        this.tipe = TipePengiriman.valueOf(tipe);
    }
    public StatusPengiriman getStatus() {
        return status;
    }
    public void setStatus(StatusPengiriman nextStatus) {
        this.status = nextStatus;
    }
    public LocalDateTime getTanggalDibuat() {
        return tanggalDibuat;
    }
    
    public void setTanggalDibuat(LocalDateTime tanggalDibuat) {
        this.tanggalDibuat = tanggalDibuat;
    }
    
    public LocalDateTime getTanggalDiperbarui() {
        return tanggalDiperbarui;
    }
    public void setTanggalDiperbarui(LocalDateTime tanggalDiperbarui) {
        this.tanggalDiperbarui = tanggalDiperbarui;
    }
    public String getNamaPengirim() {
        return namaPengirim;
    }
    public void setNamaPengirim(String namaPengirim) {
        this.namaPengirim = namaPengirim;
    }
    public String getNoTelpPengirim() {
        return noTelpPengirim;
    }
    public void setNoTelpPengirim(String noTelpPengirim) {
        this.noTelpPengirim = noTelpPengirim;
    }
    public String getNamaPenerima() {
        return namaPenerima;
    }
    public void setNamaPenerima(String namaPenerima) {
        this.namaPenerima = namaPenerima;
    }
    public String getNoTelpPenerima() {
        return noTelpPenerima;
    }
    public void setNoTelpPenerima(String noTelpPenerima) {
        this.noTelpPenerima = noTelpPenerima;
    }
    public List<Parcel> getDaftarParsel() {
        return daftarParsel;
    }
    
    public void setDaftarParsel(List<Parcel> daftarParsel) {
        this.daftarParsel = daftarParsel != null ? daftarParsel : new ArrayList<>();
    }
    
    public String getIdCourier() {
        return idCourier;
    }
    public void setIdCourier(String idCourier) {
        this.idCourier = idCourier;
    }    // Additional required methods
    public String getNomorResi() {
        return nomorResi != null ? nomorResi : idPengiriman;
    }

    public void setNomorResi(String nomorResi) {
        this.nomorResi = nomorResi;
    }

    public List<LogStatus> getLogStatus() {
        return logStatus;
    }

    public void setLogStatus(List<LogStatus> logStatus) {
        this.logStatus = logStatus;
    }

    public void addLogStatus(LogStatus status) {
        this.logStatus.add(status);
    }    // Operasi terkait parsel
    public void tambahParsel(Parcel parsel) {
        if (parsel != null) {
            daftarParsel.add(parsel);
            tanggalDiperbarui = LocalDateTime.now();
        }
    }
    public void hapusParsel(String idParsel) {
        daftarParsel.removeIf(p -> p.getId().equals(idParsel));
        tanggalDiperbarui = LocalDateTime.now();
    }
}
