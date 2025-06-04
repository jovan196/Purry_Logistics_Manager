package com.labpro.pengiriman;

public enum StatusPengiriman {
    MENUNGGU_KONFIRMASI,
    DIPROSES,
    MENUNGGU_KURIR,
    DIKIRIM,
    TIBA_DI_TUJUAN,
    GAGAL;

    public StatusPengiriman getNext() {
        return switch (this) {
            case MENUNGGU_KONFIRMASI -> DIPROSES;
            case DIPROSES -> MENUNGGU_KURIR;
            case MENUNGGU_KURIR -> DIKIRIM;
            case DIKIRIM -> TIBA_DI_TUJUAN;
            default -> null;
        };
    }

    public boolean isFinal() {
        return this == TIBA_DI_TUJUAN || this == GAGAL;
    }
}
