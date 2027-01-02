package com.roxideal.backend.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "Numele este obligatoriu")
        @Size(max = 255, message = "Numele poate avea maxim 255 de caractere")
        String name,

        // used in URLs: ?cat=finisaje
        @NotBlank(message = "Slug-ul este obligatoriu")
        @Size(max = 255, message = "Slug-ul poate avea maxim 255 de caractere")
        @Pattern(regexp = "[a-z0-9-]+",
                message = "Folosește doar litere mici fără diacritice, cifre și cratimă, de ex. finisaje-decorative")
        String slug,

        @NotBlank(message = "Titlul este obligatoriu")
        @Size(max = 255, message = "Titlul poate avea maxim 255 de caractere")
        String title) {
}
