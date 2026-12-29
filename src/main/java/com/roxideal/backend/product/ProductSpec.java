package com.roxideal.backend.product;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Embeddable
public record ProductSpec(
        @Column(name = "spec_label", nullable = false)
        @NotBlank(message = "Eticheta specificației este obligatorie")
        @Size(max = 255, message = "Eticheta poate avea maxim 255 de caractere")
        String label,

        @Column(name = "spec_value", nullable = false)
        @NotBlank(message = "Valoarea specificației este obligatorie")
        @Size(max = 255, message = "Valoarea poate avea maxim 255 de caractere")
        String value) {
}
