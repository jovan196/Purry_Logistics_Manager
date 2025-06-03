package com.labpro.pengiriman;

import com.labpro.parsel.Parcel;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Pengiriman {
    public enum TipePengiriman {
        DOMESTIK,
        INTERNASIONAL
    }
    public enum StatusPengiriman {
        MENUNGGU_KONFIRMASI,
        DIPROSES,
        MENUNGGU_KURIR,
        DIKIRIM,
        TIBA_DI_TUJUAN,
        GAGAL
    }

    private String idPengiriman;
    private String tujuan;
    private TipePengiriman tipe;
    private StatusPengiriman status;
    private LocalDate tanggalDibuat;
    private LocalDate tanggalDiperbarui;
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
        this.tanggalDibuat = LocalDate.now();
        this.tanggalDiperbarui = LocalDate.now();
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
    public void setStatus(StatusPengiriman status) {
        this.status = status;
        this.tanggalDiperbarui = LocalDate.now(); // Update waktu saat status berubah
    }
    public LocalDate getTanggalDibuat() {
        return tanggalDibuat;
    }
    public LocalDate getTanggalDiperbarui() {
        return tanggalDiperbarui;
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
