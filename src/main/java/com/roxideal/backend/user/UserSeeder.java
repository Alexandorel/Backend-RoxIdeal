package com.roxideal.backend.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

// Test accounts, created only with the "dev" profile — never on the real server
@Component
@Profile("dev")
public class    UserSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(UserSeeder.class);

    static final String PASSWORD = "Parola123";

    private record Seed(String firstName, String lastName, String email, String phone, Role role) {
    }

    private static final List<Seed> USERS = List.of(
            new Seed("Admin", "Test", "admin@roxideal.test", "0722000001", Role.ADMIN),
            new Seed("Ana", "Pop", "ana@roxideal.test", "0722000002", Role.CUSTOMER),
            new Seed("Ion", "Ionescu", "ion@roxideal.test", "0212000003", Role.CUSTOMER));

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserSeeder(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        for (Seed seed : USERS) {
            if (repository.existsByEmail(seed.email())) {
                continue;
            }
            repository.save(new User(seed.firstName(), seed.lastName(), seed.email(), seed.phone(),
                    passwordEncoder.encode(PASSWORD), seed.role()));
            log.info("Dev seed: created {} ({})", seed.email(), seed.role());
        }
    }
}
