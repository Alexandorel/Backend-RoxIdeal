package com.roxideal.backend.order;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(Long id) {
        super("Comanda nu a fost găsită: " + id);
    }
}
