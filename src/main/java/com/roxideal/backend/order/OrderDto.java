package com.roxideal.backend.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderDto(
        Long id,
        OrderStatus status,
        Instant createdAt,
        DeliveryDto delivery,
        List<OrderItemDto> items,
        BigDecimal total,
        PaymentMethod paymentMethod) {

    public static OrderDto from(Order order) {
        return new OrderDto(
                order.getId(),
                order.getStatus(),
                order.getCreatedAt(),
                DeliveryDto.from(order.getDelivery()),
                order.getItems().stream().map(OrderItemDto::from).toList(),
                order.getTotal(),
                order.getPaymentMethod());
    }
}
