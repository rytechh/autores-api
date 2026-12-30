package com.rytechh.autoresapi.business;

import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TokenService {
    private final Pbkdf2PasswordEncoder passwords = Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    private final String hash;
    private final JwtEncoder encoder;

    public TokenService(JwtEncoder encoder, @Value("${api.password}") String password) {
        if (password.isBlank() || password.length() > 72) throw new IllegalArgumentException("Set API_PASSWORD");
        this.hash = passwords.encode(password);
        this.encoder = encoder;
    }

    public String login(String username, String password) {
        if (!passwords.matches(password, hash) || !"admin".equals(username)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        var now = Instant.now();
        var claims = JwtClaimsSet.builder().subject(username).issuedAt(now)
                .expiresAt(now.plusSeconds(3600)).build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
