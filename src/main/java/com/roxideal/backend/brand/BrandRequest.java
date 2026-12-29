package com.roxideal.backend.brand;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BrandRequest(
        @NotBlank(message = "Numele este obligatoriu")
        @Size(max = 255, message = "Numele poate avea maxim 255 de caractere")
        String name,

        // used in URLs: ?brand=san-marco
        @NotBlank(message = "Slug-ul este obligatoriu")
        @Size(max = 255, message = "Slug-ul poate avea maxim 255 de caractere")
        @Pattern(regexp = "[a-z0-9-]+",
                message = "Folosește doar litere mici fără diacritice, cifre și cratimă, de ex. san-marco")
        String slug) {
}
