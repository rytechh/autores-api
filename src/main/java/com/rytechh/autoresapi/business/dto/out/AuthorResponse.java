package com.rytechh.autoresapi.business.dto.out;

import java.time.LocalDate;

public record AuthorResponse(Long id, Details details) {
    public record Details(String name, String sex, String email, LocalDate birthDate, String country, String cpf) {}
}
