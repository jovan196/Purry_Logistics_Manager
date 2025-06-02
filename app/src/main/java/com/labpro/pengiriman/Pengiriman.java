package com.labpro.pengiriman;

import com.labpro.parsel.Parcel;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Pengiriman {
    public enum StatusPengiriman {
        MENUNGGU_KONFIRMASI,
        DIPROSES,
        MENUNGGU_KURIR,
        DIKIRIM,
        TIBA_DI_TUJUAN,
        GAGAL
    }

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

    public Pengiriman(String idPengiriman, String nomorResi, String tujuan, String namaPengirim, String noTelpPengirim,
                      String namaPenerima, String noTelpPenerima) {
        this.idPengiriman = idPengiriman;
        this.nomorResi = nomorResi;
        this.tujuan = tujuan;
        this.namaPengirim = namaPengirim;
        this.noTelpPengirim = noTelpPengirim;
        this.namaPenerima = namaPenerima;
        this.noTelpPenerima = noTelpPenerima;
        this.status = StatusPengiriman.MENUNGGU_KONFIRMASI;
        this.tanggalDibuat = LocalDateTime.now();
        this.tanggalDiperbarui = LocalDateTime.now();
        this.daftarParsel = new ArrayList<>();
    }

    // Getter dan Setter
    public String getIdPengiriman() {
        return idPengiriman;
    }
    public void setIdPengiriman(String idPengiriman) {
        this.idPengiriman = idPengiriman;
    }
    public String getNomorResi() {
        return nomorResi;
    }
    public void setNomorResi(String nomorResi) {
        this.nomorResi = nomorResi;
    }
    public String getTujuan() {
        return tujuan;
    }
    public void setTujuan(String tujuan) {
        this.tujuan = tujuan;
    }
    public StatusPengiriman getStatus() {
        return status;
    }
    public void setStatus(StatusPengiriman status) {
        this.status = status;
        this.tanggalDiperbarui = LocalDateTime.now(); // Update waktu saat status berubah
    }
    public LocalDateTime getTanggalDibuat() {
        return tanggalDibuat;
    }
    public LocalDateTime getTanggalDiperbarui() {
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

    // Operasi terkait parsel
    public void tambahParsel(Parcel parsel) {
        daftarParsel.add(parsel);
    }
    public void hapusParsel(String idParsel) {
        daftarParsel.removeIf(p -> p.getId().equals(idParsel));
    }
}
