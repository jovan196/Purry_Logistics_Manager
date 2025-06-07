package com.labpro.pengiriman;

import com.labpro.parsel.Parcel;

// import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Pengiriman {

    public enum TipePengiriman {
        DOMESTIK,
        INTERNASIONAL
    }

    private String idPengiriman;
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
    private String idCourier;

    public Pengiriman() {}

    public Pengiriman(String idPengiriman, String tujuan, TipePengiriman tipe, String namaPengirim, String noTelpPengirim,
                      String namaPenerima, String noTelpPenerima, String idCourier) {
        this.idPengiriman = idPengiriman;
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
        this.idCourier = idCourier;
    }

    // Getter dan Setter
    public String getIdPengiriman() {
        return idPengiriman;
    }
    public void setIdPengiriman(String idPengiriman) {
        this.idPengiriman = idPengiriman;
    }
    public String getTujuan() {
        return tujuan;
    }
    public void setTujuan(String tujuan) {
        this.tujuan = tujuan;
    }
    public TipePengiriman getTipe() {
        return tipe;
    }
    public void setTipe(TipePengiriman tipe) {
        this.tipe = tipe;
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
    public LocalDateTime getTanggalDiperbarui() {
        return tanggalDiperbarui;
    }
    public void setTanggalDiperbarui(LocalDateTime tanggalDiperbarui) {
        this.tanggalDiperbarui = tanggalDiperbarui;
    }
    public String getNamaPengirim() {
        return namaPengirim;
    }
    public String getNoTelpPengirim() {
        return noTelpPengirim;
    }
    public String getNamaPenerima() {
        return namaPenerima;
    }
    public String getNoTelpPenerima() {
        return noTelpPenerima;
    }
    public List<Parcel> getDaftarParsel() {
        return daftarParsel;
    }
    public String getIdCourier() {
        return idCourier;
    }
    public void setIdCourier(String idCourier) {
        this.idCourier = idCourier;
    }

    // Operasi terkait parsel
    public void tambahParsel(Parcel parsel) {
        daftarParsel.add(parsel);
    }
    public void hapusParsel(String idParsel) {
        daftarParsel.removeIf(p -> p.getId().equals(idParsel));
    }
}
