package com.labpro.pengiriman;

public class PengirimanInternasional extends Pengiriman {
    private CustomsInformation customsInfo;

    public PengirimanInternasional(String idPengiriman, String nomorResi, String tujuan, String namaPengirim, 
                                   String noTelpPengirim, String namaPenerima, String noTelpPenerima,
                                   CustomsInformation customsInfo) {
        super(idPengiriman, nomorResi, tujuan, namaPengirim, noTelpPengirim, namaPenerima, noTelpPenerima);
        
        if (customsInfo == null) {
            throw new IllegalArgumentException("Informasi bea cukai tidak boleh kosong untuk pengiriman internasional.");
        }
        this.customsInfo = customsInfo;
    }

    public CustomsInformation getCustomsInfo() {
        return customsInfo;
    }
}