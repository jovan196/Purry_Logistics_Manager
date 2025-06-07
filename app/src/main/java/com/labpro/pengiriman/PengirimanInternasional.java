// PengirimanInternasional.java
package com.labpro.pengiriman;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.labpro.parsel.Parcel;

@JsonTypeName("INTERNASIONAL")
public class PengirimanInternasional extends Pengiriman {
    private CustomsInformation customsInfo;

    public PengirimanInternasional(String tujuan, String namaPengirim, String noTelpPengirim,
                                   String namaPenerima, String noTelpPenerima,
                                   CustomsInformation customsInfo) {

        super(tujuan, namaPengirim, noTelpPengirim, namaPenerima, noTelpPenerima, TipePengiriman.INTERNASIONAL);
        
        if (customsInfo == null) {
            throw new IllegalArgumentException("Informasi bea cukai tidak boleh kosong.");
        }        this.customsInfo = customsInfo;
        setTipe(TipePengiriman.INTERNASIONAL);
    }

    @JsonCreator
    public PengirimanInternasional(
            @JsonProperty("idPengiriman") String idPengiriman, @JsonProperty("nomorResi") String nomorResi,
            @JsonProperty("tujuan") String tujuan, @JsonProperty("status") StatusPengiriman status,
            @JsonProperty("tanggalDibuat") LocalDateTime tanggalDibuat, @JsonProperty("tanggalDiperbarui") LocalDateTime tanggalDiperbarui,
            @JsonProperty("namaPengirim") String namaPengirim, @JsonProperty("noTelpPengirim") String noTelpPengirim,
            @JsonProperty("namaPenerima") String namaPenerima, @JsonProperty("noTelpPenerima") String noTelpPenerima,
            @JsonProperty("daftarParsel") List<Parcel> daftarParsel, @JsonProperty("logStatus") List<LogStatus> logStatus,
            @JsonProperty("tipe") String tipe, @JsonProperty("idCourier") String idCourier,
            @JsonProperty("customsInfo") CustomsInformation customsInfo
    ) {
        super(idPengiriman, nomorResi, tujuan, status, tanggalDibuat, tanggalDiperbarui,
              namaPengirim, noTelpPengirim, namaPenerima, noTelpPenerima,
              daftarParsel, logStatus, tipe, idCourier);
        
        this.customsInfo = customsInfo;
    }

    public CustomsInformation getCustomsInfo() { return customsInfo; }
    public void setCustomsInfo(CustomsInformation customsInfo) { this.customsInfo = customsInfo; }
}
