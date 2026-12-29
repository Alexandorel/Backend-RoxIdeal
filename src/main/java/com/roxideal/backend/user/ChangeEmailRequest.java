package com.roxideal.backend.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangeEmailRequest(
        @NotBlank(message = "Parola actuală este obligatorie")
        @MaxBytes(value = 72, message = "Parola este prea lungă")
        String currentPassword,

        @NotBlank(message = "Emailul este obligatoriu")
        @Email(message = "Email invalid")
        @Size(max = 254, message = "Emailul poate avea maxim 254 de caractere")
        String email) {

    public ChangeEmailRequest {
        email = User.normalizeEmail(email);
    }
}
