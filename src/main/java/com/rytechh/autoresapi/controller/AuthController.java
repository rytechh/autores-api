package com.rytechh.autoresapi.controller;

import com.rytechh.autoresapi.business.TokenService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuthController {
    private final TokenService tokens;

    public AuthController(TokenService tokens) {
        this.tokens = tokens;
    }

    public record Credentials(@NotBlank String username, @NotBlank @Size(max = 72) String password) {}
    public record Token(String accessToken) {}

    @PostMapping("/api/auth/login")
    public Token login(@Valid @RequestBody Credentials credentials) {
        return new Token(tokens.login(credentials.username(), credentials.password()));
    }
}
