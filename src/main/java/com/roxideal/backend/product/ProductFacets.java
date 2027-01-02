package com.roxideal.backend.product;

import com.roxideal.backend.brand.BrandDto;

import java.util.List;
import java.util.Map;

// what the shop's filter panel needs: counts per category and the brands in use
public record ProductFacets(long total, Map<String, Long> categories, List<BrandDto> brands) {
}
