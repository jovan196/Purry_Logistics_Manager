package com.labpro.pengiriman;

public class InternationalPengiriman extends Pengiriman {
    private CustomsInformation customsInfo;

    public InternationalPengiriman(String idPengiriman, String nomorResi, String tujuan, String namaPengirim, String noTelpPengirim, String namaPenerima, String noTelpPenerima) {
        super(idPengiriman, nomorResi, tujuan, namaPengirim, noTelpPengirim, namaPenerima, noTelpPenerima);
    }
}

