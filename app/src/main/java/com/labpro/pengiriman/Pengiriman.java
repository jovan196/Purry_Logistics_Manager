package com.labpro.pengiriman;

import com.labpro.parsel.Parcel; 
import com.labpro.courier.Courier; 

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME, 
    include = JsonTypeInfo.As.PROPERTY, 
    property = "tipe",
    defaultImpl = Pengiriman.class,
    visible = true
)
@JsonSubTypes({ 
    @JsonSubTypes.Type(value = PengirimanInternasional.class, name = "INTERNASIONAL") 
})
public class Pengiriman {
    public enum StatusPengiriman { MENUNGGU_KONFIRMASI, DIPROSES, MENUNGGU_KURIR, DIKIRIM, TIBA_DI_TUJUAN, GAGAL }
    public enum TipePengiriman { DOMESTIK, INTERNASIONAL }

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
    private List<LogStatus> logStatus;
    private String idCourier;
    private String tipe;

    @JsonIgnore
    private Courier kurir;

    public Pengiriman() {
        this.daftarParsel = new ArrayList<>();
        this.logStatus = new ArrayList<>();
    }

    public Pengiriman(String tujuan, String namaPengirim, String noTelpPengirim,
                      String namaPenerima, String noTelpPenerima) {
        this(); 

        if (tujuan == null || tujuan.trim().isEmpty()) { throw new IllegalArgumentException("Tujuan tidak boleh kosong."); }
        if (namaPengirim == null || namaPengirim.trim().length() < 3) { throw new IllegalArgumentException("Nama pengirim minimal 3 karakter."); }
        if (noTelpPengirim == null || !noTelpPengirim.matches("\\d{10,15}")) { throw new IllegalArgumentException("Nomor telepon pengirim harus 10-15 digit angka."); }
        if (namaPenerima == null || namaPenerima.trim().length() < 3) { throw new IllegalArgumentException("Nama penerima minimal 3 karakter."); }
        if (noTelpPenerima == null || !noTelpPenerima.matches("\\d{10,15}")) { throw new IllegalArgumentException("Nomor telepon penerima harus 10-15 digit angka."); }
        
        this.idPengiriman = "PK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.nomorResi = "OWCA-" + this.idPengiriman;

        this.tujuan = tujuan;
        this.namaPengirim = namaPengirim.trim();
        this.noTelpPengirim = noTelpPengirim;
        this.namaPenerima = namaPenerima.trim();
        this.noTelpPenerima = noTelpPenerima;
        this.tanggalDibuat = LocalDateTime.now();
        this.status = StatusPengiriman.MENUNGGU_KONFIRMASI;
        this.logStatus.add(new LogStatus(this.tanggalDibuat, this.status, "Pengiriman dibuat. Menunggu konfirmasi kurir."));
        this.tipe = TipePengiriman.DOMESTIK.name();
    }

    @JsonCreator
    public Pengiriman(
            @JsonProperty("idPengiriman") String idPengiriman, @JsonProperty("nomorResi") String nomorResi,
            @JsonProperty("tujuan") String tujuan, @JsonProperty("status") StatusPengiriman status,
            @JsonProperty("tanggalDibuat") LocalDateTime tanggalDibuat, @JsonProperty("tanggalDiperbarui") LocalDateTime tanggalDiperbarui,
            @JsonProperty("namaPengirim") String namaPengirim, @JsonProperty("noTelpPengirim") String noTelpPengirim,
            @JsonProperty("namaPenerima") String namaPenerima, @JsonProperty("noTelpPenerima") String noTelpPenerima,
            @JsonProperty("daftarParsel") List<Parcel> daftarParsel, @JsonProperty("logStatus") List<LogStatus> logStatus,
            @JsonProperty("tipe") String tipe, @JsonProperty("idCourier") String idCourier) {
        this.idPengiriman = idPengiriman; this.nomorResi = nomorResi; this.tujuan = tujuan;
        this.status = status; this.tanggalDibuat = tanggalDibuat; this.tanggalDiperbarui = tanggalDiperbarui;
        this.namaPengirim = namaPengirim; this.noTelpPengirim = noTelpPengirim;
        this.namaPenerima = namaPenerima; this.noTelpPenerima = noTelpPenerima;
        this.daftarParsel = (daftarParsel != null) ? new ArrayList<>(daftarParsel) : new ArrayList<>();
        this.logStatus = (logStatus != null) ? new ArrayList<>(logStatus) : new ArrayList<>();
        this.tipe = tipe; this.idCourier = idCourier;
    }

    public String getIdPengiriman() { return idPengiriman; }
    public void setIdPengiriman(String idPengiriman) { this.idPengiriman = idPengiriman; }
    public String getNomorResi() { return nomorResi; }
    public void setNomorResi(String nomorResi) { this.nomorResi = nomorResi; }
    public String getTujuan() { return tujuan; }
    public void setTujuan(String tujuan) { this.tujuan = tujuan; }
    public StatusPengiriman getStatus() { return status; }
    public void setStatus(StatusPengiriman status, String message) {
        this.status = status;
        this.tanggalDiperbarui = LocalDateTime.now();
        if (this.logStatus == null) { this.logStatus = new ArrayList<>(); }
        this.logStatus.add(new LogStatus(this.tanggalDiperbarui, this.status, message));
    }
    public void setStatus(StatusPengiriman status) { this.status = status; }
    public LocalDateTime getTanggalDibuat() { return tanggalDibuat; }
    public void setTanggalDibuat(LocalDateTime tanggalDibuat) { this.tanggalDibuat = tanggalDibuat; }
    public LocalDateTime getTanggalDiperbarui() { return tanggalDiperbarui; }
    public void setTanggalDiperbarui(LocalDateTime tanggalDiperbarui) { this.tanggalDiperbarui = tanggalDiperbarui; }
    public String getNamaPengirim() { return namaPengirim; }
    public void setNamaPengirim(String namaPengirim) { this.namaPengirim = namaPengirim; }
    public String getNoTelpPengirim() { return noTelpPengirim; }
    public void setNoTelpPengirim(String noTelpPengirim) { this.noTelpPengirim = noTelpPengirim; }
    public String getNamaPenerima() { return namaPenerima; }
    public void setNamaPenerima(String namaPenerima) { this.namaPenerima = namaPenerima; }
    public String getNoTelpPenerima() { return noTelpPenerima; }
    public void setNoTelpPenerima(String noTelpPenerima) { this.noTelpPenerima = noTelpPenerima; }
    public List<Parcel> getDaftarParsel() { return daftarParsel; }
    public void setDaftarParsel(List<Parcel> daftarParsel) { this.daftarParsel = daftarParsel; }
    public List<LogStatus> getLogStatus() { return logStatus; }
    public void setLogStatus(List<LogStatus> logStatus) { this.logStatus = logStatus; }
    public String getIdCourier() { return idCourier; }
    public void setIdCourier(String idCourier) { this.idCourier = idCourier; this.kurir = null; }
    @JsonIgnore
    public Courier getKurir() { return kurir; }
    public void assignKurir(Courier kurir) { this.kurir = kurir; this.idCourier = (kurir != null) ? kurir.getId() : null; }
    public String getTipe() { return tipe; }
    public void setTipe(String tipe) { this.tipe = tipe; }
}
