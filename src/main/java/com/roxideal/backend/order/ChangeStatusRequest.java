package com.roxideal.backend.order;

import jakarta.validation.constraints.NotNull;

public record ChangeStatusRequest(
        @NotNull(message = "Alege noua stare a comenzii")
        OrderStatus status) {
}
