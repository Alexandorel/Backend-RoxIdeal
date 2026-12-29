package com.roxideal.backend.product;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

// limits match the columns: Postgres would silently round extra decimals
public record ProductRequest(
        @NotBlank(message = "Numele este obligatoriu")
        @Size(max = 255, message = "Numele poate avea maxim 255 de caractere")
        String name,

        @Size(max = 2000, message = "Descrierea poate avea maxim 2000 de caractere")
        String description,

        @NotNull(message = "Prețul este obligatoriu")
        @Positive(message = "Prețul trebuie să fie mai mare decât 0")
        @Digits(integer = 8, fraction = 2, message = "Preț invalid: maxim 8 cifre și 2 zecimale")
        BigDecimal price,

        @PositiveOrZero(message = "Stocul nu poate fi negativ")
        int stock,

        @Size(max = 255, message = "Adresa imaginii poate avea maxim 255 de caractere")
        String imageUrl,

        @NotNull(message = "Alege unitatea de măsură")
        Unit unit,

        @NotNull(message = "Alege categoria")
        Long categoryId,

        @NotBlank(message = "Codul produsului este obligatoriu")
        @Size(max = 255, message = "Codul poate avea maxim 255 de caractere")
        String sku,

        @Size(max = 255, message = "Brandul poate avea maxim 255 de caractere")
        String brand,

        @Size(max = 255, message = "Specificația scurtă poate avea maxim 255 de caractere")
        String spec,

        Long finishId,

        @Size(max = 255, message = "Eticheta poate avea maxim 255 de caractere")
        String tag,

        @Positive(message = "Acoperirea trebuie să fie mai mare decât 0")
        @Digits(integer = 3, fraction = 3, message = "Acoperire invalidă: maxim 3 cifre și 3 zecimale")
        BigDecimal coverage,

        @Size(max = 2000, message = "Textul de montaj poate avea maxim 2000 de caractere")
        String care,

        @Size(max = 255, message = "Culoarea poate avea maxim 255 de caractere")
        String swatch,

        List<@Valid ProductSpec> specs) {
}
