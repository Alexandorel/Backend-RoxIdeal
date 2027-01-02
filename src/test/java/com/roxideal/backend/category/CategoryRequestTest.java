package com.roxideal.backend.category;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CategoryRequestTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    // field → message
    private Map<String, String> errors(CategoryRequest request) {
        return validator.validate(request).stream()
                .collect(Collectors.toMap(v -> v.getPropertyPath().toString(), ConstraintViolation::getMessage,
                        (a, b) -> a));
    }

    @Test
    void validRequestHasNoErrors() {
        assertEquals(Map.of(), errors(new CategoryRequest("Finisaje decorative", "finisaje-decorative",
                "Tencuieli și vopsele decorative")));
    }

    @Test
    void blankFieldsHaveRomanianMessages() {
        Map<String, String> errors = errors(new CategoryRequest(" ", null, ""));

        assertEquals("Numele este obligatoriu", errors.get("name"));
        assertEquals("Slug-ul este obligatoriu", errors.get("slug"));
        assertEquals("Titlul este obligatoriu", errors.get("title"));
    }

    @Test
    void slugWithUppercaseAndSpacesIsRejected() {
        assertTrue(errors(new CategoryRequest("Finisaje", "Finisaje Decorative", "Finisaje")).containsKey("slug"));
    }

    @Test
    void slugWithDiacriticsIsRejected() {
        assertTrue(errors(new CategoryRequest("Plăci", "plăci", "Plăci")).containsKey("slug"));
    }

    @Test
    void tooLongNameIsRejected() {
        assertTrue(errors(new CategoryRequest("x".repeat(256), "x", "x")).containsKey("name"));
    }
}
