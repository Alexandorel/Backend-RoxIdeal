package com.roxideal.backend.order;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlaceOrderRequestTest {

    static PlaceOrderRequest request(PaymentMethod paymentMethod) {
        return new PlaceOrderRequest("Ana Pop", "0722123456", "Cluj", "Cluj-Napoca",
                "Str. Lalelelor 5", null, null, paymentMethod);
    }

    @Test
    void missingPaymentMethod_defaultsToCashOnDelivery() {
        assertEquals(PaymentMethod.CASH_ON_DELIVERY, request(null).paymentMethod());
    }

    @Test
    void chosenPaymentMethod_isKept() {
        assertEquals(PaymentMethod.CASH_ON_DELIVERY, request(PaymentMethod.CASH_ON_DELIVERY).paymentMethod());
    }
}
