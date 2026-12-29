package com.roxideal.backend.user;

// 400 in the same shape as validation errors: { errors: { field: message } }
public class InvalidFieldException extends RuntimeException {

    private final String field;

    public InvalidFieldException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
