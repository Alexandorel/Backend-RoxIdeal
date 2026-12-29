package com.roxideal.backend.brand;

public class BrandNotFoundException extends RuntimeException {

    public BrandNotFoundException(Long id) {
        super("Brand not found: " + id);
    }
}
