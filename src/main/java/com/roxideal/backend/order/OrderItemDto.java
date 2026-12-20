package com.roxideal.backend.order;

import com.roxideal.backend.product.Unit;

import java.math.BigDecimal;

public record OrderItemDto(
        Long productId,
        String productName,
        String sku,
        Unit unit,
        BigDecimal price,
        int quantity,
        BigDecimal subtotal) {

    public static OrderItemDto from(OrderItem item) {
        return new OrderItemDto(
                item.getProduct() == null ? null : item.getProduct().getId(),
                item.getProductName(),
                item.getSku(),
                item.getUnit(),
                item.getPrice(),
                item.getQuantity(),
                item.getSubtotal());
    }
}
