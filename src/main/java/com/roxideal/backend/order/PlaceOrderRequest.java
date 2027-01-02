package com.roxideal.backend.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PlaceOrderRequest(
        @NotBlank(message = "Numele complet este obligatoriu")
        @Size(max = 100, message = "Numele complet poate avea maxim 100 de caractere")
        String fullName,

        @NotBlank(message = "Telefonul este obligatoriu")
        @Pattern(regexp = "^(\\+40|0)[237]\\d{8}$", message = "Număr de telefon invalid")
        String phone,

        @NotBlank(message = "Județul este obligatoriu")
        @Size(max = 50, message = "Județul poate avea maxim 50 de caractere")
        String county,

        @NotBlank(message = "Localitatea este obligatorie")
        @Size(max = 100, message = "Localitatea poate avea maxim 100 de caractere")
        String city,

        @NotBlank(message = "Adresa este obligatorie")
        @Size(max = 255, message = "Adresa poate avea maxim 255 de caractere")
        String address,

        @Pattern(regexp = "^\\d{6}$", message = "Codul poștal trebuie să aibă 6 cifre")
        String postalCode,

        @Size(max = 500, message = "Observațiile pot avea maxim 500 de caractere")
        String notes,

        PaymentMethod paymentMethod) {

    public PlaceOrderRequest {
        phone = phone == null ? null : phone.replaceAll("[\\s.-]", "");
        postalCode = blankToNull(postalCode);
        notes = blankToNull(notes);
        // optional: cash on delivery is the only method for now
        paymentMethod = paymentMethod == null ? PaymentMethod.CASH_ON_DELIVERY : paymentMethod;
    }

    public DeliveryDetails toDelivery() {
        return new DeliveryDetails(fullName, phone, county, city, address, postalCode, notes);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
