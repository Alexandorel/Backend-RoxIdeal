package com.roxideal.backend.product;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductRequestTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    // field → message
    private Map<String, String> errors(ProductRequest request) {
        return validator.validate(request).stream()
                .collect(Collectors.toMap(v -> v.getPropertyPath().toString(), ConstraintViolation::getMessage,
                        (a, b) -> a));
    }

    private ProductRequest request(String name, String price, String coverage, List<ProductSpec> specs) {
        return new ProductRequest(name, null, price == null ? null : new BigDecimal(price), 10, null, Unit.BUC,
                1L, "RX-001", null, null, null, null, coverage == null ? null : new BigDecimal(coverage),
                null, null, specs);
    }

    @Test
    void validRequestHasNoErrors() {
        assertEquals(Map.of(), errors(request("Panou riflat", "89.00", "0.354", List.of(new ProductSpec("Grosime", "12 mm")))));
    }

    @Test
    void missingFieldsHaveRomanianMessages() {
        Map<String, String> errors = errors(new ProductRequest(" ", null, null, -1, null, null, null, "",
                null, null, null, null, null, null, null, null));

        assertEquals("Numele este obligatoriu", errors.get("name"));
        assertEquals("Prețul este obligatoriu", errors.get("price"));
        assertEquals("Stocul nu poate fi negativ", errors.get("stock"));
        assertEquals("Alege unitatea de măsură", errors.get("unit"));
        assertEquals("Alege categoria", errors.get("categoryId"));
        assertEquals("Codul produsului este obligatoriu", errors.get("sku"));
    }

    @Test
    void priceWithThreeDecimalsIsRejected() {
        assertTrue(errors(request("Panou", "89.999", null, null)).containsKey("price"));
    }

    @Test
    void coverageWithFourDecimalsIsRejected() {
        assertTrue(errors(request("Panou", "89.00", "0.3541", null)).containsKey("coverage"));
    }

    @Test
    void tooLongNameIsRejected() {
        assertTrue(errors(request("x".repeat(256), "89.00", null, null)).containsKey("name"));
    }

    @Test
    void blankSpecValueIsRejected() {
        Map<String, String> errors = errors(request("Panou", "89.00", null, List.of(new ProductSpec("Grosime", ""))));

        assertEquals("Valoarea specificației este obligatorie", errors.get("specs[0].value"));
    }
}
