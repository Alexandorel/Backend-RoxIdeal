package com.roxideal.backend.product;

// one row of "how many products are in each category"
public record CategoryCount(String slug, long count) {
}
