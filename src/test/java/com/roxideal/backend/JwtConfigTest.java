package com.roxideal.backend;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtValidationException;

import java.security.KeyPair;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtConfigTest {

    JwtEncoder encoder;
    JwtDecoder decoder;

    @BeforeEach
    void setUp() throws Exception {
        JwtConfig config = new JwtConfig();
        KeyPair keyPair = config.rsaKeyPair();
        encoder = config.jwtEncoder(keyPair);
        decoder = config.jwtDecoder(keyPair);
    }

    String tokenWithIssuer(String issuer) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofHours(1)))
                .subject("ana@mail.com")
                .build();
        return encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    @Test
    void ourIssuer_isAccepted() {
        assertEquals("ana@mail.com", decoder.decode(tokenWithIssuer(JwtConfig.ISSUER)).getSubject());
    }

    @Test
    void foreignIssuer_withValidSignature_isRejected() {
        String token = tokenWithIssuer("altcineva");

        assertThrows(JwtValidationException.class, () -> decoder.decode(token));
    }
}
