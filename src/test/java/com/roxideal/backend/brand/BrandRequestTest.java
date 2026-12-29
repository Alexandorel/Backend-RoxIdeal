package com.roxideal.backend.brand;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BrandRequestTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    // field → message
    private Map<String, String> errors(BrandRequest request) {
        return validator.validate(request).stream()
                .collect(Collectors.toMap(v -> v.getPropertyPath().toString(), ConstraintViolation::getMessage,
                        (a, b) -> a));
    }

    @Test
    void validRequestHasNoErrors() {
        assertEquals(Map.of(), errors(new BrandRequest("San Marco", "san-marco")));
    }

    @Test
    void blankFieldsHaveRomanianMessages() {
        Map<String, String> errors = errors(new BrandRequest(" ", null));

        assertEquals("Numele este obligatoriu", errors.get("name"));
        assertEquals("Slug-ul este obligatoriu", errors.get("slug"));
    }

    @Test
    void slugWithUppercaseAndSpacesIsRejected() {
        assertTrue(errors(new BrandRequest("San Marco", "San Marco")).containsKey("slug"));
    }

    @Test
    void slugWithDiacriticsIsRejected() {
        assertTrue(errors(new BrandRequest("Țiglă", "țiglă")).containsKey("slug"));
    }

    @Test
    void tooLongNameIsRejected() {
        assertTrue(errors(new BrandRequest("x".repeat(256), "x")).containsKey("name"));
    }
}
