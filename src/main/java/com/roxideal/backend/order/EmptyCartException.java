package com.roxideal.backend.order;

public class EmptyCartException extends RuntimeException {

    public EmptyCartException() {
        super("Coșul este gol");
    }
}
