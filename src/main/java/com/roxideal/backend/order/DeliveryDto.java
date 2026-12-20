package com.roxideal.backend.order;

public record DeliveryDto(
        String fullName,
        String phone,
        String county,
        String city,
        String address,
        String postalCode,
        String notes) {

    public static DeliveryDto from(DeliveryDetails delivery) {
        return new DeliveryDto(
                delivery.fullName(),
                delivery.phone(),
                delivery.county(),
                delivery.city(),
                delivery.address(),
                delivery.postalCode(),
                delivery.notes());
    }
}
