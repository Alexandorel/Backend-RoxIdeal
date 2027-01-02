package com.roxideal.backend.order;

public enum OrderStatus {
    PLACED,
    CONFIRMED,
    DELIVERED,
    CANCELLED;

    // placed → confirmed → delivered; cancel until delivered
    public boolean canChangeTo(OrderStatus next) {
        return switch (this) {
            case PLACED -> next == CONFIRMED || next == CANCELLED;
            case CONFIRMED -> next == DELIVERED || next == CANCELLED;
            case DELIVERED, CANCELLED -> false;
        };
    }
}
