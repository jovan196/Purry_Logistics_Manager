package com.labpro.pengiriman.pencarian;

import com.labpro.pengiriman.Pengiriman;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class Searcher<T extends Pengiriman> implements ShipmentSearcher<T> {

    private final Collection<T> pengirimanList;

    public Searcher(Collection<T> pengirimanList) {
        this.pengirimanList = pengirimanList;
    }

    @Override
    public Collection<? extends T> search(SearchCriteria criteria) {
        return pengirimanList.stream()
                .filter(shipment -> {
                    boolean match = true;

                    // Pencarian kata kunci di ID, tujuan, atau catatan
                    if (criteria.getKeyword() != null && !criteria.getKeyword().isEmpty()) {
                        String keywordLower = criteria.getKeyword().toLowerCase();
                        match &= shipment.getIdPengiriman().toLowerCase().contains(keywordLower)
                                || shipment.getAlamatTujuan().toLowerCase().contains(keywordLower)
                                || shipment.getCatatan().toLowerCase().contains(keywordLower);
                    }

                    // Filter tipe
                    if (criteria.getTipe() != null && !criteria.getTipe().equalsIgnoreCase("All")) {
                        if (criteria.getTipe().equalsIgnoreCase("Domestik")) {
                            match &= !(shipment instanceof PengirimanInternasional);
                        } else if (criteria.getTipe().equalsIgnoreCase("Internasional")) {
                            match &= shipment instanceof PengirimanInternasional;
                        }
                    }

                    // Filter status
                    if (criteria.getStatus() != null) {
                        match &= shipment.getStatus() == criteria.getStatus();
                    }

                    return match;
                })
                .collect(Collectors.toList());
    }

    // Contoh
    //
    // List<DomesticShipment> daftarDomestik = // ambil dari repository
    // ShipmentSearcher<DomesticShipment> searcher = new DefaultShipmentSearcher<>(daftarDomestik);
    //
    // SearchCriteria criteria = new SearchCriteria("OWCA001", ShipmentStatus.DIPROSES, ShipmentType.DOMESTIK);
    // SearchCriteria criteria = new SearchCriteria(null, null, ShipmentType.DOMESTIK); // null artinya semua (jadi ini nyari semua status dan id, tapi tipenya domestik)
    // Collection<? extends DomesticShipment> hasil = searcher.search(criteria);


}

