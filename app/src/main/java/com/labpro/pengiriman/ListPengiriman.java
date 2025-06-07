package com.labpro.pengiriman;

import java.util.ArrayList;
import java.util.List;
// import java.util.Optional;
// import java.util.stream.Collectors;

public class ListPengiriman {
    private List<Pengiriman> daftarPengiriman;

    public ListPengiriman() {
        this.daftarPengiriman = new ArrayList<>();
    }
    public List<Pengiriman> getDaftarPengiriman() {
        return daftarPengiriman;
    }
    public void setDaftarPengiriman(List<Pengiriman> daftarPengiriman) {
        this.daftarPengiriman = daftarPengiriman;
    }
    public void tambahPengiriman(Pengiriman pengiriman) {
        this.daftarPengiriman.add(pengiriman);
    }
    public boolean hapusPengiriman(String idPengiriman) {
        return this.daftarPengiriman.removeIf(p -> p.getIdPengiriman().equals(idPengiriman));
    }
}