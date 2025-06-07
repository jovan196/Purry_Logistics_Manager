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

                    if (criteria.getId() != null && !criteria.getId().isEmpty()) {
                        match &= shipment.getIdPengiriman().toLowerCase()
                                .contains(criteria.getId().toLowerCase());
                    }

                    if (criteria.getStatus() != null) {
                        match &= shipment.getStatus() == criteria.getStatus();
                    }

                    if (criteria.getTipe() != null && !"All".equalsIgnoreCase(criteria.getTipe())) {
                        match &= shipment.getTipe().equalsIgnoreCase(criteria.getTipe());
                    }

                    if (criteria.getTujuan() != null && !criteria.getTujuan().isEmpty()) {
                        match &= shipment.getTujuan().toLowerCase()
                                .contains(criteria.getTujuan().toLowerCase());
                    }


//                    if (criteria.getCatatan() != null && !criteria.getCatatan().isEmpty()) {
//                        match &= shipment.getCatatan().toLowerCase()
//                                .contains(criteria.getCatatan().toLowerCase());
//                    }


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

