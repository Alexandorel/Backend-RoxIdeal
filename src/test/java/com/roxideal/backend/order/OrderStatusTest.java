package com.roxideal.backend.order;

import org.junit.jupiter.api.Test;

import static com.roxideal.backend.order.OrderStatus.CANCELLED;
import static com.roxideal.backend.order.OrderStatus.CONFIRMED;
import static com.roxideal.backend.order.OrderStatus.DELIVERED;
import static com.roxideal.backend.order.OrderStatus.PLACED;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderStatusTest {

    @Test
    void placed_canBeConfirmedOrCancelled() {
        assertTrue(PLACED.canChangeTo(CONFIRMED));
        assertTrue(PLACED.canChangeTo(CANCELLED));
    }

    @Test
    void confirmed_canBeDeliveredOrCancelled() {
        assertTrue(CONFIRMED.canChangeTo(DELIVERED));
        assertTrue(CONFIRMED.canChangeTo(CANCELLED));
    }

    @Test
    void cannotSkipOrGoBack() {
        assertFalse(PLACED.canChangeTo(DELIVERED));
        assertFalse(CONFIRMED.canChangeTo(PLACED));
    }

    @Test
    void finalStatuses_cannotChange() {
        for (OrderStatus next : OrderStatus.values()) {
            assertFalse(DELIVERED.canChangeTo(next), "DELIVERED → " + next);
            assertFalse(CANCELLED.canChangeTo(next), "CANCELLED → " + next);
        }
    }

    @Test
    void sameStatus_isNotAChange() {
        assertFalse(PLACED.canChangeTo(PLACED));
    }
}
