package com.roxideal.backend.product;

import jakarta.validation.constraints.Size;
import org.springframework.util.StringUtils;

import java.util.List;

// the catalog's filters
public record ProductFilter(
        String category,                                   // category slug
        List<String> finish,                               // finish slugs
        List<String> brand,                                // brand slugs
        Boolean inStock,
        @Size(max = 100, message = "Căutarea poate avea maxim 100 de caractere") String q,
        @Size(max = 200, message = "Prea multe favorite deodată") List<Long> ids) {   // favourites, from the browser

    public ProductFilter {
        category = StringUtils.hasText(category) ? category.trim() : null;
        q = StringUtils.hasText(q) ? q.trim() : null;
        finish = finish == null ? List.of() : finish;
        brand = brand == null ? List.of() : brand;
        inStock = Boolean.TRUE.equals(inStock);   // null → false
    }
}
