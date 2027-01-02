package com.roxideal.backend.brand;

public class DuplicateBrandException extends RuntimeException {

    public DuplicateBrandException(String value) {
        super("Brand already exists: " + value);
    }
}
