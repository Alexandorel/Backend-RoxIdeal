package com.roxideal.backend.cart;

import java.math.BigDecimal;
import java.util.List;

public record CartDto(List<CartItemDto> items, int count, BigDecimal total) {

    public static CartDto from(List<CartItem> cartItems) {
        List<CartItemDto> items = cartItems.stream().map(CartItemDto::from).toList();
        BigDecimal total = items.stream().map(CartItemDto::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartDto(items, items.size(), total);
    }
}
