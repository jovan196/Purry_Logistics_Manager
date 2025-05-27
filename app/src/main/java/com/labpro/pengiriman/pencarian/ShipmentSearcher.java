package com.labpro.pengiriman.pencarian;

import com.labpro.pengiriman.Pengiriman;

import java.util.Collection;

public interface ShipmentSearcher<T extends Pengiriman> {
    Collection<? extends T> search(SearchCriteria criteria);
}
