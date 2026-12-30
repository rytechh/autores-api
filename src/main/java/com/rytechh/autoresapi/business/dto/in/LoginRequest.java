package com.rytechh.autoresapi.business.dto.in;

import jakarta.validation.constraints.*;
import java.util.Locale;

public record LoginRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(min = 8, max = 128) String password) {
    public LoginRequest {
        if (email != null) email = email.strip().toLowerCase(Locale.ROOT);
    }
}
