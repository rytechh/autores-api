package com.rytechh.autoresapi.business.dto.in;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.*;
import org.hibernate.validator.constraints.br.CPF;

public record AuthorRequest(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 255) String sex,
        @Email @Size(max = 255) String email,
        @Past LocalDate birthDate,
        @NotBlank @Size(max = 255) String country,
        @CPF String cpf) {
    public AuthorRequest {
        country = country == null ? null : country.strip();
        email = email == null || email.isBlank() ? null : email.strip().toLowerCase(Locale.ROOT);
        cpf = cpf == null || cpf.isBlank() ? null : cpf.strip();
        if (cpf != null && cpf.matches("\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}")) {
            cpf = cpf.replace(".", "").replace("-", "");
        }
    }

    @AssertTrue(message = "CPF is required for Brazilian authors")
    public boolean isCpfProvidedWhenRequired() {
        return cpf != null || country == null ||
                !Set.of("BR", "BRA", "BRASIL", "BRAZIL").contains(country.toUpperCase(Locale.ROOT));
    }
}
