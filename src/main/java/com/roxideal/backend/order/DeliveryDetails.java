package com.roxideal.backend.order;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public record DeliveryDetails(
        @Column(name = "full_name", nullable = false, length = 100) String fullName,
        @Column(nullable = false, length = 20) String phone,
        @Column(nullable = false, length = 50) String county,
        @Column(nullable = false, length = 100) String city,
        @Column(nullable = false) String address,
        @Column(name = "postal_code", length = 10) String postalCode,
        @Column(length = 500) String notes) {
}
