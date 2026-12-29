package com.roxideal.backend.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

// real BCrypt and LoginAttempts, mocked repository
@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    static final String EMAIL = "ana@mail.com";
    static final String PASSWORD = "parola123";

    @Mock
    UserRepository repository;

    PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    AccountService service;
    User user;

    @BeforeEach
    void setUp() {
        service = new AccountService(repository, passwordEncoder, new LoginAttempts());
        user = new User("Ana", "Pop", EMAIL, "0700000000", passwordEncoder.encode(PASSWORD), Role.CUSTOMER);
        when(repository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
    }

    @Test
    void changeEmail_correctPassword_changesEmail() {
        when(repository.existsByEmail("nou@mail.com")).thenReturn(false);

        service.changeEmail(EMAIL, new ChangeEmailRequest(PASSWORD, "nou@mail.com"));

        assertEquals("nou@mail.com", user.getEmail());
    }

    @Test
    void changeEmail_wrongPassword_rejected() {
        InvalidFieldException ex = assertThrows(InvalidFieldException.class,
                () -> service.changeEmail(EMAIL, new ChangeEmailRequest("gresit123", "nou@mail.com")));

        assertEquals("currentPassword", ex.getField());
        assertEquals(EMAIL, user.getEmail());
    }

    @Test
    void changeEmail_sameEmail_rejected() {
        InvalidFieldException ex = assertThrows(InvalidFieldException.class,
                () -> service.changeEmail(EMAIL, new ChangeEmailRequest(PASSWORD, EMAIL)));

        assertEquals("email", ex.getField());
    }

    @Test
    void changeEmail_takenEmail_conflict() {
        when(repository.existsByEmail("luat@mail.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class,
                () -> service.changeEmail(EMAIL, new ChangeEmailRequest(PASSWORD, "luat@mail.com")));
        assertEquals(EMAIL, user.getEmail());
    }

    @Test
    void changePassword_storesHash() {
        service.changePassword(EMAIL, new ChangePasswordRequest(PASSWORD, "parolaNoua1"));

        assertNotEquals("parolaNoua1", user.getPassword());
        assertTrue(passwordEncoder.matches("parolaNoua1", user.getPassword()));
    }

    @Test
    void changePassword_wrongPassword_rejected() {
        String before = user.getPassword();

        assertThrows(InvalidFieldException.class,
                () -> service.changePassword(EMAIL, new ChangePasswordRequest("gresit123", "parolaNoua1")));
        assertEquals(before, user.getPassword());
    }

    @Test
    void changePhone_returnsUpdatedUser() {
        UserDto dto = service.changePhone(EMAIL, new ChangePhoneRequest("0722 123 456"));

        assertEquals("0722123456", dto.phone());
        assertEquals("0722123456", user.getPhone());
    }

    @Test
    void sixthWrongPassword_tooManyAttempts() {
        ChangePasswordRequest wrong = new ChangePasswordRequest("gresit123", "parolaNoua1");
        for (int i = 0; i < 5; i++) {
            assertThrows(InvalidFieldException.class, () -> service.changePassword(EMAIL, wrong));
        }

        assertThrows(TooManyLoginAttemptsException.class,
                () -> service.changePassword(EMAIL, new ChangePasswordRequest(PASSWORD, "parolaNoua1")));
    }
}
