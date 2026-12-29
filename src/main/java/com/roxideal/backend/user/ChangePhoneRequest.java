package com.roxideal.backend.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ChangePhoneRequest(
        @NotBlank(message = "Telefonul este obligatoriu")
        @Pattern(regexp = "^(\\+40|0)[237]\\d{8}$", message = "Număr de telefon invalid")
        String phone) {

    public ChangePhoneRequest {
        phone = phone == null ? null : phone.replaceAll("[\\s.-]", "");
    }
}
