package com.roxideal.backend.product;

import org.springframework.data.domain.Sort;

// the only orders the catalog accepts
public enum ProductSort {
    REC(Sort.by("id")),
    PRICE_ASC(Sort.by(Sort.Order.asc("price").nullsLast(), Sort.Order.asc("id"))),
    PRICE_DESC(Sort.by(Sort.Order.desc("price").nullsLast(), Sort.Order.asc("id"))),
    NAME(Sort.by("name", "id"));

    private final Sort sort;

    ProductSort(Sort sort) {
        this.sort = sort;
    }

    public Sort sort() {
        return sort;
    }
}
