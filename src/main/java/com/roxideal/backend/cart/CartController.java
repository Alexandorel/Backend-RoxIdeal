package com.roxideal.backend.cart;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService service;

    public CartController(CartService service) {
        this.service = service;
    }

    @GetMapping
    public CartDto get(@AuthenticationPrincipal Jwt jwt) {
        return service.get(jwt.getSubject());
    }

    @PutMapping("/items/{productId}")
    public CartDto setQuantity(@AuthenticationPrincipal Jwt jwt, @PathVariable Long productId,
                               @Valid @RequestBody CartItemRequest request) {
        return service.setQuantity(jwt.getSubject(), productId, request.quantity());
    }

    @DeleteMapping("/items/{productId}")
    public CartDto remove(@AuthenticationPrincipal Jwt jwt, @PathVariable Long productId) {
        return service.remove(jwt.getSubject(), productId);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clear(@AuthenticationPrincipal Jwt jwt) {
        service.clear(jwt.getSubject());
    }
}
