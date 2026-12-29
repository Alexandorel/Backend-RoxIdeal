package com.roxideal.backend.user;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final AccountService service;
    private final AuthCookie authCookie;

    public AccountController(AccountService service, AuthCookie authCookie) {
        this.service = service;
        this.authCookie = authCookie;
    }

    // the token's subject is the old email: 
    // log in again with the new one
    @PutMapping("/email")
    public ResponseEntity<Void> changeEmail(@AuthenticationPrincipal Jwt jwt,
                                            @Valid @RequestBody ChangeEmailRequest request) {
        service.changeEmail(jwt.getSubject(), request);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, authCookie.clear().toString())
                .build();
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ChangePasswordRequest request) {
        service.changePassword(jwt.getSubject(), request);
    }

    @PutMapping("/phone")
    public UserDto changePhone(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ChangePhoneRequest request) {
        return service.changePhone(jwt.getSubject(), request);
    }
}
