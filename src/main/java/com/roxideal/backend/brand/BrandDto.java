package com.roxideal.backend.brand;

public record BrandDto(Long id, String name, String slug) {

    public static BrandDto from(Brand brand) {
        return new BrandDto(brand.getId(), brand.getName(), brand.getSlug());
    }
}
