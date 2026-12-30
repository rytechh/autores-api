package com.rytechh.autoresapi.infrastructure;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.*;
import org.hibernate.validator.constraints.br.CPF;

@Entity
@Table(name = "authors")
public class Author {
    @Id @GeneratedValue
    private Long id;
    @Embedded
    private Details details;

    public Long id() { return id; }
    public Details details() { return details; }

    public void update(Details details) {
        this.details = details;
    }

    @Embeddable
    public record Details(
            @NotBlank @Size(max = 255) String name,
            @Size(max = 255) String sex,
            @Email @Size(max = 255) @Column(unique = true) String email,
            @Past LocalDate birthDate,
            @NotBlank @Size(max = 255) String country,
            @CPF @Column(unique = true) String cpf) {
        public Details {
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
}
