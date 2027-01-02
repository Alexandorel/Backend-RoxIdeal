package com.roxideal.backend.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

// OrderDto + who placed it
public record AdminOrderDto(
        Long id,
        OrderStatus status,
        Instant createdAt,
        String customerEmail,
        DeliveryDto delivery,
        List<OrderItemDto> items,
        BigDecimal total,
        PaymentMethod paymentMethod) {

    public static AdminOrderDto from(Order order) {
        return new AdminOrderDto(
                order.getId(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getUser().getEmail(),
                DeliveryDto.from(order.getDelivery()),
                order.getItems().stream().map(OrderItemDto::from).toList(),
                order.getTotal(),
                order.getPaymentMethod());
    }
}
