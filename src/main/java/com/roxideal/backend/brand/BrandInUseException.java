package com.roxideal.backend.brand;

public class BrandInUseException extends RuntimeException {

    public BrandInUseException(Long id) {
        super("Brand " + id + " still has products");
    }
}
