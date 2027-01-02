package com.roxideal.backend.order;

// one row of "how many orders are in each status"
public record StatusCount(OrderStatus status, long count) {
}
