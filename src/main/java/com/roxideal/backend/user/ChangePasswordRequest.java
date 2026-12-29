package com.roxideal.backend.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "Parola actuală este obligatorie")
        @MaxBytes(value = 72, message = "Parola este prea lungă")
        String currentPassword,

        @NotBlank(message = "Parola nouă este obligatorie")
        @Size(min = 8, message = "Parola trebuie să aibă minim 8 caractere")
        @MaxBytes(value = 72, message = "Parola este prea lungă")
        String newPassword) {
}
