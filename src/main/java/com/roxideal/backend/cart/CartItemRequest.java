package com.roxideal.backend.cart;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CartItemRequest(
        @NotNull(message = "Cantitatea este obligatorie")
        @Positive(message = "Cantitatea trebuie să fie cel puțin 1")
        Integer quantity) {
}
