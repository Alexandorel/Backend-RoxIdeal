package com.roxideal.backend.order;

public class InvalidStatusChangeException extends RuntimeException {

    public InvalidStatusChangeException(OrderStatus from, OrderStatus to) {
        super("Order can't go from " + from + " to " + to);
    }
}
