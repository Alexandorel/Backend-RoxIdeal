package com.roxideal.backend.cart;

import com.roxideal.backend.product.Product;
import com.roxideal.backend.product.Unit;

import java.math.BigDecimal;

public record CartItemDto(
        Long productId,
        String sku,
        String name,
        String imageUrl,
        String swatch,
        Unit unit,
        BigDecimal price,
        int quantity,
        int stock,
        BigDecimal subtotal) {

    public static CartItemDto from(CartItem item) {
        Product product = item.getProduct();
        return new CartItemDto(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getImageUrl(),
                product.getSwatch(),
                product.getUnit(),
                product.getPrice(),
                item.getQuantity(),
                product.getStock(),
                product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
    }
}
