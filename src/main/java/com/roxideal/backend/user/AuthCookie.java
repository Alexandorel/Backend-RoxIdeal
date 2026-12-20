package com.roxideal.backend.user;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class AuthCookie {

    public static final String NAME = "access_token";

    private final boolean secure;

    // false only in application-dev.properties: Safari doesn t seend secure cookies to localhost
    public AuthCookie(@Value("${app.cookie.secure:true}") boolean secure) {
        this.secure = secure;
    }

    public ResponseCookie create(String token, Duration maxAge) {
        return ResponseCookie.from(NAME, token)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Strict")
                .path("/api")
                .maxAge(maxAge)
                .build();
    }

    public ResponseCookie clear() {
        return create("", Duration.ZERO);
    }
}
