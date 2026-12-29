package com.roxideal.backend.user;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AccountService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttempts loginAttempts;

    public AccountService(UserRepository repository, PasswordEncoder passwordEncoder, LoginAttempts loginAttempts) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.loginAttempts = loginAttempts;
    }

    public void changeEmail(String email, ChangeEmailRequest request) {
        User user = user(email);
        checkPassword(user, request.currentPassword());
        if (request.email().equals(user.getEmail())) {
            throw new InvalidFieldException("email", "Acesta este deja emailul contului");
        }
        if (repository.existsByEmail(request.email())) {
            throw new DuplicateEmailException(request.email());
        }
        user.changeEmail(request.email());
    }

    public void changePassword(String email, ChangePasswordRequest request) {
        User user = user(email);
        checkPassword(user, request.currentPassword());
        user.changePassword(passwordEncoder.encode(request.newPassword()));
    }

    public UserDto changePhone(String email, ChangePhoneRequest request) {
        User user = user(email);
        user.changePhone(request.phone());
        return UserDto.from(user);
    }

    // shares the login counter: 5 wrong passwords in total, not 5 per endpoint
    private void checkPassword(User user, String password) {
        loginAttempts.attempt(user.getEmail());
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new InvalidFieldException("currentPassword", "Parola actuală este greșită");
        }
        loginAttempts.reset(user.getEmail());
    }

    private User user(String email) {
        return repository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("User no longer exists"));
    }
}
